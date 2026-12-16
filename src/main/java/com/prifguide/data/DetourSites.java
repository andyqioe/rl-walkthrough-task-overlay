package com.prifguide.data;

import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Optional destinations and their quest-dependent NPC forms. See docs/detours.md. */
public final class DetourSites {
    private DetourSites() {}

    public static final Waypoint RIVER_LUM = Waypoint.at("River Lum fishing", 3109, 3433, 0);
    public static final Waypoint SWAMP_COAST = Waypoint.at("Swamp coast", 3243, 3152, 0);
    public static final Waypoint RIVERSIDE_FIRE = Waypoint.object("Riverside fire", 3106, 3433, 0,
        ObjectID.FIRE_COOK);
    public static final Waypoint VARROCK_IRON = Waypoint.object("Varrock mine", 3286, 3368, 0,
        ObjectID.IRONROCK1, ObjectID.IRONROCK2);
    // The general grind starts with copper and tin, so only the essence detour highlights iron.
    public static final Waypoint VARROCK_MINE = Waypoint.at(VARROCK_IRON.label, VARROCK_IRON.tile);
    public static final Waypoint MARLO = Waypoint.npc("Marlo", 3240, 3474, 0,
        NpcID.CON_CONTRACTOR_VARROCK,
        NpcID.CON_CONTRACTOR_VARROCK_1OP,
        NpcID.CON_CONTRACTOR_VARROCK_2OP);
    public static final Waypoint AMY = Waypoint.npc("Amy in Falador", 2991, 3365, 0,
        NpcID.CON_CONTRACTOR,
        NpcID.CON_CONTRACTOR_1OP,
        NpcID.CON_CONTRACTOR_3OP);
    public static final Waypoint EFFIGY = Waypoint.npc("Effigy", 2639, 3218, 0,
        NpcID.TOL_NPC_EFERGY01_MULTI, NpcID.TOL_NPC_EFERGY01);
    public static final Waypoint FRIENDLY_FORESTER = forester("Friendly Forester");
    public static final Waypoint FORESTRY_SHOP = forester("Forestry Shop");
    public static final Waypoint DOORS_OF_DINH = Waypoint.object("Doors of Dinh", 1629, 3963, 0,
        ObjectID.WINT_DOOR);
    public static final Waypoint RANULPH = Waypoint.npc("Ranulph", 1366, 3367, 0,
        NpcID.ENT_TOTEMS_INTRO_RANULPH,
        NpcID.ENT_TOTEMS_INTRO_RANULPH_1OP,
        NpcID.ENT_TOTEMS_INTRO_RANULPH_2OP);
    public static final Waypoint KOVAC = Waypoint.npc("Kovac", 3362, 3148, 0,
        NpcID.GIANTS_FOUNDRY_KOVAC_MULTI_OUTSIDE,
        NpcID.GIANTS_FOUNDRY_KOVAC_QUEST);
    public static final Waypoint GIANTS_FOUNDRY = Waypoint.object("Giants' Foundry", 3360, 3149, 0,
        ObjectID.GIANTS_FOUNDRY_ENTRANCE);
    public static final Waypoint BONE_YARD = Waypoint.at("Bone Yard (PvP)", 3236, 3746, 0);
    public static final Waypoint WILDERNESS_MAGE = mage("Mage (PvP)", 3104, 3561);
    public static final Waypoint CHAOS_TEMPLE = mage("Chaos temple", 3258, 3385);
    public static final Waypoint TOWER_LADDER = Waypoint.object("Tower ladder", 3105, 3162, 0,
        ObjectID.WIZARDS_TOWER_LADDERTOP);
    public static final Waypoint CROMPERTY = Waypoint.npc("Wizard Cromperty", 2684, 3326, 0,
        NpcID.CROMPERTY_PRE_DIARY, NpcID.CROMPERTY_POST_DIARY);
    public static final Waypoint AUBURY = Waypoint.npc("Aubury", 3253, 3402, 0,
        NpcID.AUBURY, NpcID.AUBURY_2OP, NpcID.AUBURY_3OP);
    public static final Waypoint OURANIA_CAVE = Waypoint.object("Ourania Cave", 2453, 3231, 0,
        ObjectID.RC_ZMI_DUNGEON_ENTRANCE);
    public static final Waypoint PERSTEN = Waypoint.npc("Wizard Persten", 3284, 3231, 0,
        NpcID.TOTE_PERSTEN_ALKHARID_PARENT,
        NpcID.TOTE_PERSTEN_ALKHARID_CHILD);
    public static final Waypoint EARTH_RIFT = Waypoint.object("Earth rift", 3031, 4825, 0,
        ObjectID.ABYSS_EXIT_TO_EARTH);
    public static final Waypoint EARTH_ALTAR = Waypoint.object("Earth Altar", 2656, 4840, 0,
        ObjectID.EARTH_ALTAR);
    public static final Waypoint TOBY = Waypoint.npc("Toby", 3224, 3415, 0,
        NpcID.TOBY_VARROCK_DIARY);
    public static final Waypoint APPRENTICE_FELIX = Waypoint.npc("Apprentice Felix", 3618, 9475, 0,
        NpcID.TOTE_FELIX_TEMPLE);
    public static final Waypoint MIND_RUINS = Waypoint.object("Mind ruins", 2980, 3513, 0,
        ObjectID.MINDTEMPLE_RUINED);
    public static final Waypoint FALADOR_POND = Waypoint.at("Falador Park pond", 2990, 3385, 0);
    public static final Waypoint SIR_REBRAL = Waypoint.npc("Sir Rebral", 2978, 3347, 0,
        NpcID.WHITE_KNIGHT_DIARY);
    public static final Waypoint SEWER_TRAPDOOR = Waypoint.object("Sewer trapdoor", 3084, 3271, 0,
        ObjectID.VAMPIRE_TRAP1, ObjectID.VAMPIRE_TRAP2);
    public static final Waypoint SWAMP_CAVES = Waypoint.object("Swamp caves", 3169, 3173, 0,
        ObjectID.GOBLIN_CAVE_ENTRANCE);
    public static final Waypoint MIKASI = Waypoint.npc("Mikasi", 3234, 3214, 0,
        NpcID.MIKASI_LUMBRIDGE_DIARY);
    public static final Waypoint POTHOLE_ROCKS = Waypoint.object("Pothole rocks", 2824, 3117, 0,
        ObjectID.POTHOLE_CAVE_ENTRANCE);
    public static final Waypoint PIRATE_JACKIE = Waypoint.npc("Pirate Jackie", 2809, 3193, 0,
        NpcID.AGILITYARENA_TICKETTRADER,
        NpcID.AGILITYARENA_TICKETTRADER_2OPS,
        NpcID.AGILITYARENA_TICKETTRADER_3OPS);
    public static final Waypoint SPECIMEN_TABLES = Waypoint.object("Specimen tables", 3260, 3444, 0,
        ObjectID.VM_SPECIMEN_TABLE2);

    private static Waypoint forester(String label) {
        return Waypoint.npc(label, 3096, 3238, 0, NpcID.FORESTRY_FORESTER,
            NpcID.FORESTRY_FORESTER_STORAGE, NpcID.FORESTRY_FORESTER_NOSTORAGE);
    }

    private static Waypoint mage(String label, int x, int y) {
        return Waypoint.npc(label, x, y, 0, NpcID.RCU_ZAMMY_MAGE1, NpcID.RCU_ZAMMY_MAGE1_EDGE,
            NpcID.RCU_ZAMMY_MAGE1A, NpcID.RCU_ZAMMY_MAGE1B, NpcID.RCU_ZAMMY_MAGE1_EDGEB);
    }
}
