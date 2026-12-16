package com.prifguide.route;

import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import static com.prifguide.data.RouteSites.*;
import static com.prifguide.route.Section.RETURN;

final class CashOut {
    private CashOut() {}

    static Step unpack(Facts f, Step selected) {
        WorldPoint p = f.point;
        if (!f.bag) return Step.note("bag", RETURN, "Check the ground",
            "No bag detected. If you just destroyed it, pick up the loot immediately. Everyone can see it. Leave the Wilderness before travelling to Burthorpe.");
        // This check is deliberately narrower than the Wilderness flag. See docs/verification.md.
        if (f.wild && p.getPlane() == 0 && p.getX() >= 3087 && p.getX() <= 3093 && p.getY() >= 3527 && p.getY() <= 3531)
            return Step.note("bag", RETURN, "Verify PvP before Destroy",
                "Clear space. Verify active Wilderness PvP away from the ditch before choosing Destroy. Pick up loot now. It is public instantly. Unnoted food and potions can vanish.");
        if (p.getY() >= DITCH_NORTH.tile.getY() && p.distanceTo(DITCH_SOUTH.tile) < 16)
            return Step.visit("bag", RETURN, "Move beyond the ditch",
                "Move well north of the first two tiles. Those tiles can delete the loot. Choose a quiet world. Check for other players first.", BEYOND_DITCH);
        return selected;
    }

    static Step sell(Facts f, Step selected) {
        if (f.wild) return Step.visit("sell", RETURN, "Leave the Wilderness",
            "Pick up the loot first, then cross the ditch south to Edgeville before travelling to Burthorpe.", DITCH_NORTH);
        if (!f.canSell()) return Step.train("sell", RETURN, "Check shop access",
            "Martin requires unboosted 50 Agility and 50 Thieving, or 99 Thieving. Train the missing skill before visiting.",
            f.level(Skill.THIEVING) < 50 ? Skill.THIEVING : Skill.AGILITY, 50);
        if (!inDen(f.point)) return selected;
        return Step.visit("sell", RETURN, "Trade Martin Thwait",
            "Sell 2–3 of each sale item per world, then hop as needed. Keep blighted supplies for future trips.",
            MARTIN.onPlane(f.point.getPlane()));
    }

    static Step store(Facts f, Step selected) {
        if (!inDen(f.point)) return selected;
        return Step.visit("store", RETURN, "Leave the den",
            "Use the northeast passage back to the pub. Teleport to Ferox Enclave via Clan Wars or a ring of dueling. Avoid walking cash through the Wilderness.",
            PASSAGE.onPlane(f.point.getPlane()));
    }

    private static boolean inDen(WorldPoint p) {
        return p.getX() >= 3030 && p.getX() <= 3070 && p.getY() >= 4950 && p.getY() <= 4995;
    }
}
