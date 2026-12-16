package com.prifguide.route;

import com.prifguide.data.MtaSites;
import com.prifguide.data.PyramidSites;
import com.prifguide.data.Waypoint;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import static com.prifguide.data.RouteSites.*;
import static com.prifguide.route.Section.*;

/** Stable checklist entries. Live directions can change without changing the saved task ID. */
public final class Route {
    private Route() {}

    private static final String WIKI = "https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide_To_Prifddinas#";
    public static final String GUIDE = WIKI + PREP.anchor;
    public static String guideFor(Step step) { return WIKI + step.group.anchor; }
    public static final String PVM = "https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide/PvM_Route";
    public static final String TANK = "https://www.youtube.com/watch?v=S94I5prLKCY";
    public static final String REGEAR = "https://www.youtube.com/watch?v=GNUDQGTSLH0";
    public static final String MONEY = "https://oldschool.runescape.wiki/w/Ultimate_Ironman_Guide/MoneyMaking";

    private static final List<Step> WILDERNESS = List.of(
        Step.note("plan", PREP, "Choose your build",
            "The guide considers 36 Hitpoints sufficient. It’s optional. Check Extras for the diary route, mass worlds or an alternative to Wilderness training."),
        Step.train("pyramid", PREP, "Agility Pyramid",
            "Reach 52 Agility and carry 160,000 coins. Sell pyramid tops to Simon for 10,000 each.", PyramidSites.SIMON, Skill.AGILITY, 52),
        Step.note("watch", PREP, "Learn to survive",
            "Watch the guide’s tanking video, especially the skeleton section. Players can attack you even during PvM. Review the regear video after a death."),
        Step.note("kit", PREP, "Check your gear",
            "Equip the five listed pieces. Bring a knife for the web. The training shortsword was removed. Leave space for a bag, tickets and a supply drop."),
        Step.visit("food", PREP, "Stock up on food",
            "In Brimhaven, trade Alfonse at The Shrimp and Parrot. Buy 24 cooked karambwans, up to 3 per world. Keep 150,000 coins for loot.", ALFONSE),
        Step.train("travel", WILD, "Reach the course",
            "On a normal members’ world, bring food, a knife and the fee. Pull the Edgeville lever for the Deserted Keep in deep Wilderness. You risk your items.",
            LEVER, Skill.AGILITY, 52),
        Step.train("laps", WILD, "Run the course",
            "Claim every lap. Aim for about 50 the first trip and 100–150+ later. Leave earlier if needed.", ENTRANCE, Skill.AGILITY, 70),
        Step.note("return", WILD, "Leave the course",
            "Exit via the south gate. Head east to the web, cut it and take the lever out."),
        Step.visit("bag", RETURN, "Recover bag contents",
            "On a quiet world, approach the ditch north of Edgeville. Do not destroy a bag in Ferox, outside the Wilderness or within two tiles of the ditch.", DITCH_SOUTH),
        Step.visit("sell", RETURN, "Sell to Martin",
            "Enter the trapdoor behind the bar at The Toad and Chicken in Burthorpe. Find Martin Thwait in the Rogues’ Den.", PUB),
        Step.visit("store", RETURN, "Store spare coins",
            "Teleport to Ferox with Clan Wars or a ring of dueling. Use the LMS coffer in 1,000 GP increments. Keep the next fee and food money. Never destroy a bag here.", COFFER),
        Step.train("goal", RETURN, "Check both goals",
            "Repeat trips to 70 Agility and 10m GP. The guide suggests 15–20m as a stretch. Keep blighted supplies for later Bounty crates (32 combat).", Skill.AGILITY, 70)
    );
    public static final List<Step> MAIN = mainRoute();
    public static final Map<Section, List<Step>> CHAPTERS = chapters();
    public static final List<Step> EXTRAS = Detours.ALL;
    private static final Map<String, Step> BY_ID = index();
    static final Map<Quest, List<String>> QUEST_TASKS = questTasks();

    private static List<Step> mainRoute() {
        List<Step> steps = new ArrayList<>(WILDERNESS);
        steps.addAll(Mta.ALL);
        steps.addAll(Skilling.ALL);
        steps.addAll(Combats.ALL);
        steps.addAll(Finale.ALL);
        return List.copyOf(steps);
    }

    private static Map<Section, List<Step>> chapters() {
        Map<Section, List<Step>> chapters = new LinkedHashMap<>();
        for (Step step : MAIN)
            chapters.computeIfAbsent(step.group.chapter(), ignored -> new ArrayList<>()).add(step);
        chapters.replaceAll((chapter, steps) -> List.copyOf(steps));
        return Collections.unmodifiableMap(chapters);
    }

    private static Map<String, Step> index() {
        Map<String, Step> byId = new HashMap<>();
        for (List<Step> steps : List.of(MAIN, EXTRAS)) {
            for (Step s : steps) {
                if (byId.put(s.id, s) != null) throw new IllegalStateException("Duplicate task " + s.id);
            }
        }
        return Map.copyOf(byId);
    }

    /** Only tasks whose full objective is verified by the game's quest status. */
    private static Map<Quest, List<String>> questTasks() {
        Map<Quest, List<String>> tasks = new EnumMap<>(Quest.class);
        for (List<Step> route : List.of(MAIN, EXTRAS)) {
            for (Step step : route) {
                if (step.checkOnQuestFinish)
                    tasks.computeIfAbsent(step.quest, ignored -> new ArrayList<>()).add(step.id);
            }
        }
        tasks.replaceAll((quest, ids) -> List.copyOf(ids));
        return Collections.unmodifiableMap(tasks);
    }

    public static Step lookup(String id) { return BY_ID.getOrDefault(id, MAIN.get(0)); }
    public static List<Step> stepsFor(Step task) { return task.group.optional ? EXTRAS : MAIN; }

    static Step resolve(Step selected, Facts f, Step obstacle, boolean later) {
        if (f.insideRoom && selected.group == MTA && !selected.counters.isEmpty()
            && selected.counters.get(0).kind == Counter.Kind.POINTS) return selected.withoutWaypoint();
        if (selected.waypoint == MtaSites.REWARDS && f.point.getPlane() != MtaSites.REWARDS.tile.getPlane())
            return selected.redirect("Climb the east stairs",
                "Go to the Mage Training Arena north of the Emir’s Arena. Take the east stairs to the Rewards Guardian.",
                MtaSites.STAIRS);
        switch (selected.id) {
            case "mtaUnpack": return CashOut.unpack(f, selected);
            case "alternative": return brimhaven(selected, f);
            case "pyramid": return Pyramid.guide(f.point, f.tops, f.coins, f.agility());
            case "kit": return !f.wild && f.needsWithdrawal() ? Wilderness.WITHDRAW : selected;
            case "food": return later ? resupply(f) : selected;
            case "travel":
            case "laps": return Wilderness.outbound(f, obstacle);
            case "return": return Wilderness.inbound(f, obstacle, selected);
            case "bag": return CashOut.unpack(f, selected);
            case "sell": return CashOut.sell(f, selected);
            case "store": return CashOut.store(f, selected);
            case "goal":
                if (f.goalMet()) return Step.train("goal", RETURN, "Both goals reached",
                    "70 Agility and 10m GP secured. Keep blighted supplies for later Bounty crates. The optional stretch is 15–20m.",
                    Skill.AGILITY, 70);
                return selected;
            default: return selected;
        }
    }

    private static Step brimhaven(Step selected, Facts f) {
        if (f.point.getRegionID() != BRIMHAVEN_ARENA) return selected;
        WorldPoint hint = f.arenaHint;
        if (hint == null || hint.getRegionID() != BRIMHAVEN_ARENA)
            return Step.train("alternative", GRINDS, "Wait for the next arrow",
                "Watch for the next active dispenser. Practise nearby obstacles between tags. Return to Pirate Jackie outside to exchange tickets.",
                Skill.AGILITY, 70);
        return Step.train("alternative", GRINDS, "Tag the active dispenser",
            "Cross obstacles to the arrow and tag the dispenser. It changes every minute. Exchange tickets with Pirate Jackie the Fruit outside.",
            Waypoint.at("Active dispenser", hint), Skill.AGILITY, 70);
    }

    private static Step resupply(Facts f) {
        if (f.noted) return Step.visit("food", PREP, "Unnote supplies",
            "Use noted blighted food and restores on a bank booth in Edgeville. Unnote what you need. Keep slots for the bag and tickets. Use blighted supplies in the Wilderness.",
            BANK);
        if (f.blighted > 0) return Step.note("food", PREP, "Check supplies",
            "Use blighted food and restores in the Wilderness. Keep a knife and 150,000 GP. Leave room for your bag, tickets and unnoted rewards.");
        return Step.visit("food", PREP, "Resupply for the trip",
            "Use your blighted food and restores in the Wilderness. Top up at Alfonse if needed. Leave room for a bag, tickets and supplies.", ALFONSE);
    }
}
