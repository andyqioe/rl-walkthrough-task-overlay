package com.prifguide.data;

import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Quest starts, training areas and sea destinations. See docs/finale.md for source and plane notes. */
public final class FinaleSites {
    private FinaleSites() {}

    // Slayer
    public static final Waypoint VELORINA = Waypoint.npc("Velorina", 3677, 3512, 0, NpcID.AHOY_VELORINA);
    public static final Waypoint LOKAR = Waypoint.npc("Lokar Searunner", 2621, 3694, 0, NpcID.LUNAR_FREMENNIK_PIRATE,
        NpcID.LUNAR_FREMENNIK_PIRATE_BY_PIRATESHIP, NpcID.LUNAR_FREMENNIK_PIRATE_1OP);
    public static final Waypoint FALLEN_MAN = Waypoint.npc("Fallen man", 2343, 10361, 2,
        NpcID.DREAM_CYRISUS_UNCONSCIOUS);
    public static final Waypoint TURAEL = Waypoint.npc("Turael or Aya", 2931, 3536, 0, NpcID.SLAYER_MASTER_1,
        NpcID.SLAYER_MASTER_1_TUREAL, NpcID.SLAYER_MASTER_1_AYA);
    public static final Waypoint MAZCHNA = Waypoint.npc("Mazchna", 3511, 3509, 0, NpcID.SLAYER_MASTER_2,
        NpcID.SLAYER_MASTER_2_MAZCHNA);
    public static final Waypoint KONAR = Waypoint.npc("Konar", 1309, 3785, 0, NpcID.SLAYER_MASTER_8);
    public static final Waypoint BOWL = Waypoint.object("Libation bowl", 1457, 3188, 0,
        ObjectID.VARLAMORE_LIBATION_BOWL, ObjectID.VARLAMORE_LIBATION_BOWL_EMPTY,
        ObjectID.VARLAMORE_LIBATION_BOWL_FULL);
    public static final Waypoint COLOSSEUM = Waypoint.at("Fortis Colosseum", 1824, 3107, 0);
    public static final Waypoint ZEALOT = Waypoint.npc("Zealot", 3444, 3259, 0, NpcID.SARADOMINIST_ZEALOT);
    public static final Waypoint TARN = Waypoint.at("Tarn’s Lair", 3424, 9660, 0);
    public static final Waypoint VARGAS = Waypoint.npc("King Vargas", 2501, 3861, 1, NpcID.MISC_KING_VARGAS);
    public static final Waypoint GHRIM = Waypoint.npc("Advisor Ghrim", 2501, 3861, 1, NpcID.MISC_ADVISOR_GHRIM,
        NpcID.MISC_ADVISOR_GHRIM_1OP, NpcID.MISC_ADVISOR_GHRIM_2OPS);
    public static final Waypoint PETE = Waypoint.npc("Pirate Pete", 3678, 3539, 0, NpcID.DEAL_PETE);
    public static final Waypoint ITZLA = Waypoint.npc("Prince Itzla", 1453, 3175, 0, NpcID.VMQ2_ITZLA_TEOMAT,
        NpcID.VMQ2_ITZLA_TEOMAT_ALT, NpcID.VMQ2_ITZLA_VIS);
    public static final Waypoint MOONS = Waypoint.npc("Cam Torum gate", 1436, 3124, 0, NpcID.PMOON_ZUMA_GATES,
        NpcID.PMOON_ATTALA_GATES, NpcID.PMOON_ZUMA_VIS, NpcID.PMOON_ATTALA_VIS);
    public static final Waypoint AUBURN = Waypoint.at("Auburn Pub", 1396, 3357, 0);
    public static final Waypoint BOLREN = Waypoint.npc("King Bolren", 2539, 3173, 0, NpcID.KING_BOLREN);
    public static final Waypoint TEACH = Waypoint.npc("Bill Teach", 3675, 3497, 0, NpcID.FEVER_TEACH);
    public static final Waypoint HORRORS = Waypoint.at("Mos Le’Harmless Cave", 3748, 2976, 0);
    // The master crate has a wiki pin but no static placement in region 11319.
    public static final Waypoint STASH = Waypoint.at("Guild bank crate", 2843, 3540, 0);
    public static final Waypoint BONES = Waypoint.npc("Odd Old Man", 3362, 3509, 0, NpcID.RAG_ODD_OLD_MAN);

    // Skills and quest starts
    public static final Waypoint SEERS = Waypoint.at("Seers’ rooftops", 2729, 3489, 0);
    public static final Waypoint KNIGHTS = Waypoint.at("Camelot training", 2758, 3507, 2);
    public static final Waypoint APATURA = Waypoint.npc("Hunters’ Guild", 1555, 3035, 0, NpcID.HG_APATURA);
    public static final Waypoint CALCIFIED = Waypoint.at("Cam Torum mine", 1508, 9541, 1);
    public static final Waypoint MUSHROOMS = Waypoint.at("Tar Swamp", 3673, 3779, 0);
    public static final Waypoint CABBAGE = Waypoint.at("Hosidius cabbage", 1747, 3553, 0);
    public static final Waypoint SYLAS = Waypoint.npc("Sylas", 2891, 3456, 0, NpcID.GRIM_SYLAS);
    public static final Waypoint UNFERTH = Waypoint.npc("Unferth", 2919, 3560, 0, NpcID.TWOCATS_UNFERTH,
        NpcID.TWOCATS_UNFERTH_BALD);
    public static final Waypoint URTAG = Waypoint.npc("Ur-tag", 2733, 5368, 1, NpcID.DORGESH_URTAQ);
    public static final Waypoint GRUBFOOT = Waypoint.npc("Grubfoot", 3318, 9618, 0, NpcID.LOTG_GRUBFOOT_AT_ENTRANCE,
        NpcID.LOTG_GRUBFOOT);
    public static final Waypoint HOPESPEAR = Waypoint.npc("Hopespear", 3742, 4389, 0, NpcID.LOTG_HOPESPEAR,
        NpcID.LOTG_HOPESPEAR_THERE);
    public static final Waypoint TRANQUILITY = Waypoint.npc("Brother Tranquility", 3682, 2966, 0,
        NpcID.BRAIN_MULTI_TRANQUILITY, NpcID.BRAIN_BROTHER_TRANQUILITY_ZOMBIE);
    public static final Waypoint GOSSIP = Waypoint.npc("Gossip", 2742, 3556, 0, NpcID.GOSSIPY_MAN);
    public static final Waypoint VANSTROM = Waypoint.npc("Vanstrom Klause", 3503, 3479, 0,
        NpcID.ROUTE_VANSTROM_KLAUSE_SITTING, NpcID.MULTI_VANSTROM_STRANGER_ENTITY);
    public static final Waypoint HIDEOUT = Waypoint.npc("Myreque hideout", 3506, 9841, 0,
        NpcID.ROUTE_VELIAF_HURTZ_PARENT, NpcID.ROUTE_VELIAF_HURTZ);
    public static final Waypoint BURGH = Waypoint.npc("Burgh de Rott cellar", 3494, 9630, 0,
        NpcID.BURGH_RESCUE_VELIAF_HURTZ, NpcID.BURGH_RESCUE_VELIAF_HURTZ_TALK, NpcID.MYQ5_VELIAF_BURGH_HIDEOUT);
    public static final Waypoint GARTH = Waypoint.npc("Garth", 3668, 3217, 0, NpcID.MYQ4_GARTH);
    public static final Waypoint STRANGER = Waypoint.npc("Mysterious Stranger", 3673, 3226, 0, NpcID.TOB_STRANGER,
        NpcID.TOB_STRANGER_1OP, NpcID.TOB_STRANGER_2OP);
    public static final Waypoint SLEPE = Waypoint.npc("Slepe church", 3729, 3321, 0, NpcID.MYQ5_VELIAF_SLEPE,
        NpcID.MYQ5_VELIAF_CHILD);
    public static final Waypoint IVY = Waypoint.npc("Ivy Sophista", 2907, 3451, 0, NpcID.WGS_IVY_SOPHISTA);
    public static final Waypoint MIXOLOGY = Waypoint.at("Aldarin lab", 1389, 2918, 0);
    public static final Waypoint JANE = Waypoint.npc("Guildmaster Jane", 1249, 3727, 0, NpcID.FARMING_GUILD_MASTER,
        NpcID.FARMING_GUILD_MASTER_1OP, NpcID.FARMING_GUILD_MASTER_2OP);
    public static final Waypoint SEPULCHRE = Waypoint.at("Hallowed Sepulchre", 3654, 3388, 0);
    public static final Waypoint CORAL = Waypoint.at("Coral Nurseries", 3298, 8860, 1);

    // Song of the Elves
    public static final Waypoint BELLADONNA = Waypoint.object("Belladonna patch", 3085, 3355, 0,
        ObjectID.FARMING_BELLADONNA_PATCH, ObjectID.BELLADONNA_PATCH_WEEDED, ObjectID.BELLADONNA_FULLYGROWN);
    public static final Waypoint EDMOND = Waypoint.npc("Edmond", 2569, 3335, 0, NpcID.EDMOND, NpcID.EDMOND_TOP,
        NpcID.EDMOND_BOTTOM);
    public static final Waypoint NEST = Waypoint.object("Aldarin nest", 1396, 2893, 3,
        ObjectID.ALDARIN_DONATION_NEST_MULTI, ObjectID.ALDARIN_DONATION_NEST_NOEGGS,
        ObjectID.ALDARIN_DONATION_NEST_EGGS);
    public static final Waypoint DARK_MAGE = Waypoint.npc("Dark Mage", 2457, 3311, 0, NpcID.UPASSMAGE,
        NpcID.UPASSMAGE_1OP, NpcID.UPASSMAGE_2OPS);
    public static final Waypoint DIAMONDS = Waypoint.npc("TzHaar-Hur-Rin", 2524, 5075, 0,
        NpcID.TZHAAR_MERCHANT_CITYOREANDGEM);
    public static final Waypoint SCOUT = Waypoint.npc("Rebel Scout", 2134, 4657, 1,
        NpcID.SOTE_UPASS_GRAVESTONE, NpcID.SOTE_UPASS_GRAVESTONE_VIS);

    // Sailing. Offshore markers denote areas to sail to, never walking destinations.
    public static final Waypoint WILL = Waypoint.at("Will and Anne", 3026, 3211, 0);
    public static final Waypoint CHARLES = Waypoint.npc("Chartin’ Charles", 3046, 9389, 0,
        NpcID.SAILING_CHARTING_TUTOR, NpcID.SAILING_CHARTING_TUTOR_1OP, NpcID.SAILING_CHARTING_TUTOR_2OP);
    public static final Waypoint SALVAGE_KEY = Waypoint.at("Pandemonium dig area", 3049, 2996, 0);
    public static final Waypoint SALVAGE_BOX = Waypoint.at("Chinchompa Island", 1882, 3440, 0);
    public static final Waypoint BRAZIER_KEY = Waypoint.at("Tear of the Soul", 2318, 2782, 0);
    public static final Waypoint GALE_KEY = Waypoint.at("Onyx Crest", 2979, 2256, 0);
    public static final Waypoint GALE_BOX = Waypoint.at("Anglers’ Retreat", 2472, 2714, 0);
    public static final Waypoint MERCHANT = Waypoint.sea("Merchant wrecks", 1061, 2964);
    public static final Waypoint BRAZIER_BOX = Waypoint.at("Buccaneers’ Haven", 2094, 3669, 0);
    public static final Waypoint JUNA = Waypoint.object("Juna", 3253, 9517, 2,
        ObjectID.TOG_JUNA, ObjectID.TOG_JUNA_1OP, ObjectID.TOG_JUNA_2OPS);
    public static final Waypoint VOLCANO = Waypoint.at("Volcanic Mine", 3814, 3806, 0);
    public static final Waypoint SAM = Waypoint.npc("Shipwright Sam", 3024, 3205, 0,
        NpcID.SAILING_SHIPWRIGHT_PORT_SARIM);
    public static final Waypoint JOBLESS = Waypoint.npc("Jobless Jim", 3051, 3256, 0,
        NpcID.SAILING_CREW_GENERIC_1_WORLD, NpcID.SAILING_CREW_GENERIC_1_UNRECRUITED);
    public static final Waypoint SIAD = Waypoint.npc("Ex-Captain Siad", 3290, 3032, 1,
        NpcID.SAILING_CREW_CAPTAIN_SIAD_WORLD, NpcID.CAPT_SIAD, NpcID.CAPT_SIAD_VIS);
    public static final Waypoint SEB = Waypoint.at("Seb’s supplies", 2083, 2724, 0);
    public static final Waypoint FLOOPA = Waypoint.npc("Injured tortugan", 2958, 2608, 0, NpcID.TT_FLOOPA_INJURED_VIS);
    public static final Waypoint CRAB = Waypoint.object("Strange bottle", 3054, 2641, 0, ObjectID.CRAB_BOTTLE_MULTI,
        ObjectID.CRAB_BOTTLE);
    public static final Waypoint BARRACUDA = Waypoint.sea("Storm Tempor wrecks", 3000, 2908);
    public static final Waypoint LARGE = Waypoint.sea("Large wrecks", 1563, 2657);
    public static final Waypoint JENKINS = Waypoint.npc("Jenkins on Crandor", 2853, 3236, 0,
        NpcID.SAILING_CREW_GHOST_JENKINS_WORLD, NpcID.SAILING_CREW_GHOST_JENKINS_UNRECRUITED);
    public static final Waypoint PIRATE = Waypoint.sea("Pirate wrecks", 2654, 2550);
    public static final Waypoint RALPH = Waypoint.npc("Rum-dashed Ralph", 3033, 2929, 0,
        NpcID.SAILING_BT_TRIAL_MASTER_1_PARENT, NpcID.SAILING_BT_TRIAL_MASTER_1_1OP,
        NpcID.SAILING_BT_TRIAL_MASTER_1_3OP);
    public static final Waypoint GURTOB = Waypoint.npc("Gurtob", 2437, 3029, 0,
        NpcID.SAILING_BT_TRIAL_MASTER_2_PARENT, NpcID.SAILING_BT_TRIAL_MASTER_2_1OP,
        NpcID.SAILING_BT_TRIAL_MASTER_2_3OP);
    public static final Waypoint GWYNA = Waypoint.npc("Gwyna", 2248, 3458, 0, NpcID.SAILING_BT_TRIAL_MASTER_3_PARENT,
        NpcID.SAILING_BT_TRIAL_MASTER_3_1OP, NpcID.SAILING_BT_TRIAL_MASTER_3_3OP);
    public static final Waypoint RALEY = Waypoint.npc("Elder Raley", 3188, 2407, 0, NpcID.TT_RALEY_CONCH);
    public static final Waypoint SUNBLEAK = Waypoint.at("Sunbleak Island", 2209, 2331, 0);
    public static final Waypoint FREMENNIK = Waypoint.sea("Fremennik wrecks", 1778, 4122);
    public static final Waypoint HARDWOODS = Waypoint.at("Hardwood patches", 3709, 3835, 0);
    public static final Waypoint LOCUS = Waypoint.at("Locus Oasis", 1683, 2980, 0);
    public static final Waypoint CANNONBALLS = Waypoint.npc("Iron Bill", 1866, 3296, 0,
        NpcID.PORT_ROBERTS_CANNONBALL_TRADER);
    public static final Waypoint OLGA = Waypoint.npc("Oarswoman Olga", 3491, 3189, 0,
        NpcID.SAILING_CREW_WEREWOLF_WORLD, NpcID.SAILING_CREW_WEREWOLF_UNRECRUITED);
    public static final Waypoint JITTERY = Waypoint.npc("Jittery Jim", 2653, 3165, 0,
        NpcID.SAILING_CREW_GENERIC_3_WORLD, NpcID.SAILING_CREW_GENERIC_3_UNRECRUITED);
    public static final Waypoint KRAKEN = Waypoint.sea("Vampyre krakens", 1934, 4140, NpcID.SAILING_VAMPYRE_KRAKEN);
    public static final Waypoint ALBATROSS = Waypoint.sea("Albatrosses", 2905, 2384, NpcID.SAILING_ALBATROSS);
    public static final Waypoint MANTA = Waypoint.sea("Manta rays", 1952, 2657, NpcID.SAILING_MANTA_RAY);
    public static final Waypoint NARWHAL = Waypoint.sea("Narwhals", 1831, 4086, NpcID.SAILING_NARWHAL);
    public static final Waypoint DEEPFIN = Waypoint.at("Deepfin Point", 1948, 2782, 0);

    // Epilogue
    public static final Waypoint WISE = Waypoint.npc("Wise Old Man", 3088, 3257, 0, NpcID.WISE_OLD_MAN);
    public static final Waypoint WRATH = Waypoint.at("Wrath altar", 2333, 4835, 0);
    public static final Waypoint MINING = Waypoint.at("Mining Guild", 3033, 9726, 0);
    public static final Waypoint CRYSTAL = Waypoint.at("Ithell singing bowl", 3238, 6068, 0);
    public static final Waypoint KYLIE = Waypoint.npc("Kylie Minnow", 2599, 3425, 0, NpcID.MINNOW_FISHERMAN_MULTI,
        NpcID.MINNOW_FISHERMAN_LOCKED, NpcID.MINNOW_FISHERMAN_UNLOCKED);
}
