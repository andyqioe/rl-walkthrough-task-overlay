package com.prifguide.route;

import com.prifguide.data.PyramidSites;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import static com.prifguide.data.RouteSites.*;
import static com.prifguide.route.Section.*;

/** Directions to and from the course, including the paid route's prerequisites. */
final class Wilderness {
    private Wilderness() {}

    static final Step WITHDRAW = Step.train("travel", PREP, "Withdraw the fee",
        "Teleport to Ferox via Clan Wars. Withdraw enough at the LMS coffer to carry 150,000 GP after buying supplies.",
        COFFER, Skill.AGILITY, 52);

    static Step outbound(Facts f, Step obstacle) {
        if (obstacle != null) return lootSetup(f, obstacle);
        WorldPoint p = f.point;
        if (inKeep(p)) return Step.visit("travel", WILD, "Cut the web",
            "Go north from the Deserted Keep lever. Cut the web with a knife. Retry if needed. Head west towards the course. Watch for players.", WEB_SOUTH);
        if (p.getX() >= 2940 && p.getX() <= 3170 && p.getY() >= 3890 && p.getY() <= 3990) {
            Step via = Approach.via(p, false);
            if (via != null) return via;
            return Step.train("travel", WILD, "Cross the ridge",
                "Approach the course from the south. Open the door and cross the ridge north. Use a normal members’ world. Bounty Hunter worlds require payment first.",
                ENTRANCE, Skill.AGILITY, 52);
        }

        // Finish the 160k rebuild and show both exits even after the first 150k is in hand.
        if (!f.canFundTrip() || PyramidSites.inCamp(p) || PyramidSites.inBasin(p))
            return Pyramid.guide(p, f.tops, f.coins, f.agility());
        if (f.needsWithdrawal()) return WITHDRAW;
        if (!f.knife) return Step.note("travel", PREP, "Bring a knife first",
            "No knife detected. Bring a knife or verify you can cut the web before pulling the Edgeville lever.");
        if (f.food + f.blighted == 0) return Step.note("travel", PREP, "Check your food",
            "No cooked karambwans or blighted food detected. Pack supplies before pulling the Edgeville lever into deep Wilderness.");
        return Route.lookup("travel");
    }

    private static Step lootSetup(Facts f, Step obstacle) {
        if (!Course.needsLootSetup(obstacle)) return obstacle;
        if (!f.paid) return Course.dispenser("Pay for loot",
            "Pay 150,000 carried coins at the dispenser for loot. You get a bag if you lack one. Death or leaving forfeits the fee. Free laps give XP and tickets only.");
        if (!f.open) return Course.dispenser("Open your looting bag",
            f.bag ? "Open the bag before tagging for loot. Keep a slot free for tickets. Hop or log out here and you lose 10 streak laps."
                : "Check for a looting bag. You need an open one to receive loot. Leaving forfeits the fee.");
        return obstacle;
    }

    static Step inbound(Facts f, Step obstacle, Step selected) {
        if (obstacle != null) return Course.exitFrom(obstacle);
        WorldPoint p = f.point;
        if (inKeep(p) && p.getY() <= WEB_SOUTH.tile.getY())
            return Step.visit("return", WILD, "Pull the return lever",
                "Pull the Deserted Keep lever for Ardougne. Edgeville is also available with the easy Wilderness Diary.", RETURN_LEVER);
        if (!f.wild) return Step.note("return", RETURN, "Prepare to unload",
            "You’re outside the Wilderness. Keep the bag intact. Make inventory space and leave the mass world before recovering items.");
        if (p.getY() < 3890 || p.getY() >= 4000) return selected;
        Step via = Approach.via(p, true);
        if (via != null) return via;
        return Step.visit("return", WILD, "Cut the web",
            "Go east to the north end of the Deserted Keep. Cut the web with your knife. Retry if needed. Go south to the return lever.", WEB_NORTH);
    }

    private static boolean inKeep(WorldPoint p) {
        return p.getX() >= 3148 && p.getX() <= 3166 && p.getY() >= 3918 && p.getY() < WEB_NORTH.tile.getY();
    }
}
