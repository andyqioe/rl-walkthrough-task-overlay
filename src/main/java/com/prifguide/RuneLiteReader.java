package com.prifguide;

import com.prifguide.data.RouteSites;
import com.prifguide.route.Counter;
import com.prifguide.route.Facts;
import com.prifguide.route.Step;
import java.util.regex.Pattern;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.util.Text;

/** Read live client objects once on the client thread and copy only the values the guide needs. */
final class RuneLiteReader {
    private static final Pattern POINTS = Pattern.compile("[0-9]{1,5}");

    private RuneLiteReader() {}

    static void readCounters(Client client, ItemContainer inv, Step selected, Facts f) {
        boolean arena = false;
        for (Counter counter : selected.counters) {
            switch (counter.kind) {
                case ITEM:
                    f.readings.put(counter, inv.count(counter.item));
                    break;
                case COMBAT:
                    f.readings.put(counter, client.getLocalPlayer().getCombatLevel());
                    break;
                case POINTS:
                    arena = true;
                    Widget room = client.getWidget(counter.room.roomWidget);
                    boolean inside = room != null && !room.isHidden();
                    f.insideRoom |= inside;
                    Widget points = inside ? room : client.getWidget(counter.room.lobbyWidget);
                    if (points != null && !points.isHidden()) {
                        Integer value = pointValue(points.getText());
                        if (value != null) f.readings.put(counter, value);
                    }
                    break;
            }
        }
        if (arena) f.peaches = client.getVarbitValue(VarbitID.MAGICTRAINING_BONESPEACHES) != 0;
    }

    static Integer pointValue(String text) {
        if (text == null) return null;
        String number = Text.removeTags(text).replace(",", "").trim();
        return POINTS.matcher(number).matches() ? Integer.valueOf(number) : null;
    }

    @SuppressWarnings("deprecation") // Exclude the OVERALL sentinel on clients that still expose it.
    static Facts read(Client client, WorldPoint point, ItemContainer inv) {
        Facts f = new Facts();
        f.point = point;
        if (point.getRegionID() == RouteSites.BRIMHAVEN_ARENA) f.arenaHint = client.getHintArrowPoint();
        for (Skill skill : Skill.values()) {
            if (skill == Skill.OVERALL) continue;
            f.xp.put(skill, Math.max(0, client.getSkillExperience(skill)));
        }
        f.coins = inv.count(ItemID.COINS);
        f.tops = inv.count(ItemID.AGILITY_PYRAMID_GOLD_PYRAMID);
        f.food = inv.count(ItemID.TBWT_COOKED_KARAMBWAN);
        f.blighted = inv.count(ItemID.BLIGHTED_KARAMBWAN) + inv.count(ItemID.BLIGHTED_ANGLERFISH)
            + inv.count(ItemID.BLIGHTED_MANTARAY);
        f.restores = inv.count(ItemID.BLIGHTED_4DOSE2RESTORE) * 4 + inv.count(ItemID.BLIGHTED_3DOSE2RESTORE) * 3
            + inv.count(ItemID.BLIGHTED_2DOSE2RESTORE) * 2 + inv.count(ItemID.BLIGHTED_1DOSE2RESTORE);
        f.open = inv.contains(ItemID.LOOTING_BAG_OPEN);
        f.bag = f.open || inv.contains(ItemID.LOOTING_BAG);
        f.tickets = inv.count(ItemID.WILDY_AGILITY_TOKEN);
        f.wild = client.getVarbitValue(VarbitID.INSIDE_WILDERNESS) != 0;
        f.paid = client.getVarbitValue(VarbitID.WILDY_AGILITY_DEPOSIT) != 0;
        f.available = client.getVarbitValue(VarbitID.WILDY_AGILITY_REWARD_AVAILABLE) != 0
            || client.getVarbitValue(VarbitID.WILDY_AGILITY_TOKEN_AVAILABLE) != 0;
        f.streak = client.getVarbitValue(VarbitID.WILDY_AGILITY_REWARD_LAP_NEW);
        f.stored = client.getVarbitValue(VarbitID.BR_COFFER) * 1000;

        ItemContainer gear = client.getItemContainer(InventoryID.WORN);
        f.kit.put("Ardougne cloak 1+", has(gear, ItemID.ARDY_CAPE_EASY, ItemID.ARDY_CAPE_MEDIUM,
            ItemID.ARDY_CAPE_HARD, ItemID.ARDY_CAPE_ELITE));
        f.kit.put("Holy symbol", has(gear, ItemID.BLESSEDSTAR));
        f.kit.put("Monk's robe top", has(gear, ItemID.MONKROBETOP, ItemID.MONK_ROBETOP_GOLD, ItemID.MONK_ROBETOP_T));
        f.kit.put("Monk's robe", has(gear, ItemID.MONKROBEBOTTOM, ItemID.MONK_ROBEBOTTOM_GOLD, ItemID.MONK_ROBEBOTTOM_T));
        f.kit.put("Anti-dragon shield", has(gear, ItemID.ANTIDRAGONBREATHSHIELD));
        f.knife = has(inv, ItemID.KNIFE, ItemID.FLETCHING_KNIFE, ItemID.NARWHAL_HORN_KNIFE);
        f.noted = has(inv, ItemID.Cert.BLIGHTED_MANTARAY, ItemID.Cert.BLIGHTED_ANGLERFISH,
            ItemID.Cert.BLIGHTED_KARAMBWAN, ItemID.Cert.BLIGHTED_4DOSE2RESTORE);
        f.kit.put("Knife in inventory", f.knife);
        return f;
    }

    private static boolean has(ItemContainer c, int... ids) {
        if (c != null) {
            for (int id : ids) {
                if (c.contains(id)) return true;
            }
        }
        return false;
    }
}
