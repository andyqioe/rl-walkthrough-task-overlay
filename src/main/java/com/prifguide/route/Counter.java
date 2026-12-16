package com.prifguide.route;

import net.runelite.api.gameval.InterfaceID;

/** A numeric target in addition to a step's skill goal. A missing reading is distinct from zero. */
public final class Counter {
    public enum Kind { ITEM, POINTS, COMBAT }

    public enum Room {
        GRAVE("Graveyard", 200, 351, 480, InterfaceID.MagictrainingMain.MAGICTRAIN_GRAVE_POINTS,
            InterfaceID.MagictrainingGrave.MAGICTRAIN_GRAVE_PTS),
        TELE("Telekinetic", 200, 351, 480, InterfaceID.MagictrainingMain.MAGICTRAIN_TELE_POINTS,
            InterfaceID.MagictrainingTele.MAGICTRAIN_TELE_PTS),
        ENCHANT("Enchanting", 2000, 3515, 4800, InterfaceID.MagictrainingMain.MAGICTRAIN_ENCH_POINTS,
            InterfaceID.MagictrainingEncha.MAGICTRAIN_ENCHA_PTS),
        ALCH("Alchemy", 300, 501, 530, InterfaceID.MagictrainingMain.MAGICTRAIN_ALCH_POINTS,
            InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_PTS);

        final String label;
        final int spell, base, wand;
        public final int lobbyWidget, roomWidget;

        Room(String label, int spell, int base, int wand, int lobbyWidget, int roomWidget) {
            this.label = label;
            this.spell = spell;
            this.base = base;
            this.wand = wand;
            this.lobbyWidget = lobbyWidget;
            this.roomWidget = roomWidget;
        }

        Counter forSpell() { return points(spell); }
        Counter forPouch() { return points(base); }
        Counter forWand() { return points(base + wand); }
        private Counter points(int amount) { return new Counter(Kind.POINTS, label, amount, 0, this); }
    }

    public final Kind kind;
    public final String label;
    public final int item;
    public final Room room;
    private final int amount;

    private Counter(Kind kind, String label, int amount, int item, Room room) {
        if (amount <= 0) throw new IllegalArgumentException(label);
        this.kind = kind;
        this.label = label;
        this.amount = amount;
        this.item = item;
        this.room = room;
    }

    static Counter item(String label, int id, int count) {
        return new Counter(Kind.ITEM, label, count, id, null);
    }

    static Counter combat(int level) {
        return new Counter(Kind.COMBAT, "Combat", level, 0, null);
    }

    public int target(Facts f) {
        return room != null && f.peaches ? amount - room.spell : amount;
    }
}
