package com.prifguide.data;

import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Quest starts, entrances, shops and training sites for the skilling chapters. */
public final class SkillingSites {
    private SkillingSites() {}

    // Tempoross and Wintertodt setup
    public static final Waypoint COOK = Waypoint.npc("Lumbridge cook", 3208, 3216, 0, NpcID.COOK);
    public static final Waypoint DAIRY = Waypoint.object("Dairy cow", 3172, 3319, 0, ObjectID.FAT_COW);
    public static final Waypoint CASSIUS = Waypoint.npc("Cassius", 3168, 3277, 0, NpcID.COWBOSS_FARMER);
    public static final Waypoint GERTRUDE = Waypoint.npc("Gertrude", 3150, 3414, 0, NpcID.GERTRUDE,
        NpcID.GERTRUDE_QUEST);
    public static final Waypoint SINCLAIR = Waypoint.npc("Mansion guard", 2741, 3564, 0, NpcID.MURDERGUARD);
    public static final Waypoint AUSTRI = Waypoint.npc("Austri", 2876, 3483, 0, NpcID.TUNNEL_DWARF);
    public static final Waypoint PALACE = Waypoint.npc("Sunrise Palace", 1686, 3143, 0,
        NpcID.VMQ2_ENNIUS_OUTER_PALACE, NpcID.VMQ2_FURIA_OUTER_PALACE);
    public static final Waypoint MARCELLUS = Waypoint.npc("Marcellus", 1684, 2975, 0, NpcID.FROG_QUEST_MARCELLUS,
        NpcID.FROG_QUEST_MARCELLUS_NORMAL);
    public static final Waypoint SQUIRE = Waypoint.npc("Squire", 2977, 3344, 0, NpcID.SQUIRE);
    public static final Waypoint RELDO = Waypoint.npc("Palace library", 3209, 3497, 0, NpcID.RELDO,
        NpcID.RELDO_NORMAL, NpcID.RELDO_WITHBOOK);
    public static final Waypoint SUNSET_IRON = Waypoint.at("Iron bar spawn", 1513, 2997, 0);
    public static final Waypoint BOATMAN = Waypoint.npc("Dwarven Boatman", 2842, 10131, 0,
        NpcID.DWARF_CITY_BOATMAN_MINES, NpcID.DWARF_CITY_BOATMAN_MINES_PREQUEST,
        NpcID.DWARF_CITY_BOATMAN_MINES_POSTQUEST);
    public static final Waypoint FACTORY = Waypoint.object("Factory stairs", 2930, 10196, 0,
        ObjectID.DWARF_KELDAGRIM_FACTORY_STAIRS);
    public static final Waypoint BLAST_FURNACE = Waypoint.object("Blast Furnace", 1940, 4963, 0,
        ObjectID.BLAST_FURNACE_DISPENSER);
    public static final Waypoint LUNAMI = Waypoint.npc("Lunami", 1402, 3342, 0, NpcID.AUBURN_AXE_STORE);
    public static final Waypoint SAWMILL = Waypoint.npc("Auburnvale sawmill", 1393, 3372, 0,
        NpcID.AUBURN_SAWMILL_OPERATOR);
    public static final Waypoint SHANTAY = Waypoint.npc("Shantay", 3304, 3124, 0, NpcID.SHANTAY);
    public static final Waypoint IRENA = Waypoint.npc("Irena", 3303, 3112, 0, NpcID.IRENA,
        NpcID.TOURTRAP_QIP_IRENA_MULTI_SAD);
    public static final Waypoint NETTLES = Waypoint.object("Draynor nettles", 3132, 3244, 0, ObjectID.NETTLES);
    public static final Waypoint HICKTON = Waypoint.npc("Hickton", 2824, 3445, 0, NpcID.HICKTON);
    public static final Waypoint SEERS_BOOK = Waypoint.at("Seers’ bookcase", 2716, 3483, 0);
    public static final Waypoint EXAM_BOOK = Waypoint.at("Exam Centre", 3366, 3337, 0);
    public static final Waypoint GOLD_BAR = Waypoint.at("Vault gold", 3192, 9824, 0);
    public static final Waypoint GEMS = Waypoint.npc("Al Kharid gems", 3287, 3211, 0, NpcID.GEM_TRADER);
    public static final Waypoint AL_KHARID_FURNACE = Waypoint.object("Al Kharid furnace", 3275, 3186, 0,
        ObjectID.FURNACE2, ObjectID.FAI_FALADOR_FURNACE);
    public static final Waypoint LARRISSA = Waypoint.at("Lighthouse", 2508, 3636, 0);
    public static final Waypoint GENERALS = Waypoint.npc("Goblin Village", 2957, 3514, 0, NpcID.GENERAL_BENTNOZE,
        NpcID.GENERAL_WARTFACE);
    public static final Waypoint DINING_ROOM = Waypoint.at("Dining room", 3212, 3219, 0);
    public static final Waypoint SIGMUND = Waypoint.npc("Sigmund", 3210, 3224, 1, NpcID.LOST_TRIBE_SIGMUND,
        NpcID.LOST_TRIBE_SIGMUND_THERE);
    public static final Waypoint MORI = Waypoint.npc("Mori", 1700, 3744, 0, NpcID.ARCQUEST_MORI,
        NpcID.ARCQUEST_MORI_VISIBLE);
    public static final Waypoint GORDON = Waypoint.npc("Gordon", 1248, 3688, 0, NpcID.GA_GORDON);
    public static final Waypoint MINAS = Waypoint.npc("Historian Minas", 3265, 3454, 1,
        NpcID.VM_TIMELINE_HISTORIAN);
    public static final Waypoint DORIC = Waypoint.npc("Doric", 2952, 3453, 0, NpcID.DORIC);
    public static final Waypoint MIZGOG = Waypoint.npc("Wizard Mizgog", 3103, 3166, 2, NpcID.WIZARD_MIZGOG,
        NpcID.WIZARD_MIZGOG_QUEST);
    public static final Waypoint ABIGALE = Waypoint.npc("Abigale", 3236, 3157, 0, NpcID.MISTMYST_ABIGALE,
        NpcID.MISTMYST_ABIGALE_LUM_VIS);
    public static final Waypoint FRANK = Waypoint.npc("Redbeard Frank", 3052, 3254, 0, NpcID.REDBEARD_FRANK);
    public static final Waypoint HASSAN = Waypoint.npc("Hassan", 3301, 3165, 0, NpcID.HASSAN);
    public static final Waypoint FRED = Waypoint.npc("Fred the Farmer", 3189, 3275, 0, NpcID.FRED_THE_FARMER);
    public static final Waypoint TOCK = Waypoint.npc("Captain Tock", 3030, 3275, 0,
        NpcID.CORSAIR_CAPTAIN_CROSSROADS, NpcID.CORSAIR_CAPTAIN_1OP);
    public static final Waypoint HETTY = Waypoint.npc("Hetty", 2967, 3207, 0, NpcID.HETTY);
    public static final Waypoint LAWGOF = Waypoint.npc("Captain Lawgof", 2567, 3463, 0, NpcID.LAWGOF2);
    public static final Waypoint NOTICEBOARD = Waypoint.object("Town notice board", 3086, 3253, 0,
        ObjectID.PORCINE_NOTICEBOARD);
    public static final Waypoint PROFESSOR = Waypoint.npc("Observatory", 2441, 3189, 0,
        NpcID.OBSERVATORY_PROFESSOR, NpcID.OBSERVATORY_PROFESSOR_MULTI);
    public static final Waypoint GERRANT = Waypoint.npc("Gerrant", 3014, 3225, 0, NpcID.GERRANT);
    public static final Waypoint SARIM_RANGE = Waypoint.object("Port Sarim range", 3017, 3237, 0, ObjectID.RANGE);
    public static final Waypoint CAMDOZAAL = Waypoint.at("Camdozaal", 2968, 5808, 0);
    public static final Waypoint SATHWOOD = Waypoint.npc("Sathwood’s ferry", 3271, 3144, 0,
        NpcID.TEMPOROSS_FERRY_TO_LOBBY_NPC);
    public static final Waypoint SEA_SPIRIT = Waypoint.object("Sea Spirit Dock", 3135, 2840, 0,
        ObjectID.TEMPOROSS_LOBBY_LADDER, ObjectID.TEMPOROSS_LOBBY_LADDER_LEFT,
        ObjectID.TEMPOROSS_LOBBY_LADDER_RIGHT);
    public static final Waypoint REWARD_POOL = Waypoint.object("Reward pool", 3150, 2834, 0,
        ObjectID.TEMPOROSS_REWARDPOOL);
    public static final Waypoint DEN_FIRE = Waypoint.object("Rogues’ Den fire", 3043, 4973, 1, ObjectID.FIRE_COOK);
    public static final Waypoint PHIALS = Waypoint.npc("Phials", 2950, 3215, 0, NpcID.UNCERTER_RIMMINGTON);
    public static final Waypoint RIMMINGTON = Waypoint.object("Rimmington portal", 2951, 3222, 0,
        ObjectID.POH_RIMMINGTON_PORTAL);

    // Wintertodt
    public static final Waypoint CLUE_GLOVES = Waypoint.at("Clue hunter dig", 2579, 3378, 0);
    public static final Waypoint DIANGO = Waypoint.npc("Diango", 3081, 3247, 0, NpcID.APRILFOOLSHORSESALESMAN);
    public static final Waypoint ISLE_TEAK = Waypoint.object("Isle of Souls teaks", 2186, 2992, 0,
        ObjectID.TEAKTREE_UPDATE);
    public static final Waypoint MISTAG = Waypoint.npc("Mistag", 3317, 9615, 0, NpcID.LOST_TRIBE_MISTAG,
        NpcID.LOST_TRIBE_MISTAG_1OP, NpcID.LOST_TRIBE_MISTAG_2OPS, NpcID.LOST_TRIBE_MISTAG_3OPS);
    public static final Waypoint MILTOG = Waypoint.npc("Miltog", 2721, 5322, 0, NpcID.DORGESH_FEMALE_LAMP_SELLER);
    public static final Waypoint PERRY = Waypoint.npc("Perry", 1652, 3498, 0, NpcID.WCGUILD_AXESELLER);
    public static final Waypoint ALAN = Waypoint.npc("Alan", 1247, 3168, 0, NpcID.SCRAMBLED_ALAN_MULTI,
        NpcID.SCRAMBLED_ALAN);

    // Smithing and renovations
    public static final Waypoint NURMOF = Waypoint.npc("Nurmof", 2998, 9845, 0, NpcID.NURMOF);
    public static final Waypoint ICE_ROCKS = Waypoint.at("Mountain rockslide", 2837, 3518, 0);
    public static final Waypoint ICE_QUEEN = Waypoint.npc("Ice Queen", 2866, 9958, 0, NpcID.ICE_QUEEN);
    public static final Waypoint FORTIS_SMITH = Waypoint.npc("Fortis Blacksmith", 1659, 3140, 0,
        NpcID.FORTIS_SHOP_BLACKSMITH);
    public static final Waypoint SIR_AMIK = Waypoint.npc("Sir Amik Varze", 2959, 3338, 2, NpcID.SIR_AMIK_VARZE);
    public static final Waypoint TWO_PINTS = Waypoint.npc("Two-pints", 2574, 3323, 0, NpcID.ARDY_TWOPINTS_DIARY);
    public static final Waypoint NARNODE = Waypoint.npc("King Narnode", 2466, 3497, 0, NpcID.GRANDTREE_NARNODE,
        NpcID.GRANDTREE_NARNODE_1OP, NpcID.GRANDTREE_NARNODE_2OPS);
    public static final Waypoint BRIMSTAIL = Waypoint.npc("Brimstail", 2406, 9819, 0, NpcID.GNOME_BRIMSTAIL,
        NpcID.GNOME_BRIMSTAIL_1OP, NpcID.GNOME_BRIMSTAIL_2OP);
    public static final Waypoint WATCHTOWER = Waypoint.npc("Watchtower Wizard", 2546, 3118, 2,
        NpcID.WATCHTOWER_WIZARD);
    public static final Waypoint TYSS = Waypoint.npc("Tyss", 1714, 3883, 0, NpcID.ARCEUUS_DARKGUARDIAN);
    public static final Waypoint CLAY = Waypoint.object("Varrock clay", 3181, 3372, 0, ObjectID.CLAYROCK1,
        ObjectID.CLAYROCK2);
    public static final Waypoint RASOLO = Waypoint.npc("Rasolo", 2535, 3431, 0, NpcID.SHADOW_WARRIOR_RASOOL);
    public static final Waypoint OASIS_TEAK = Waypoint.object("Locus Oasis teaks", 1695, 2991, 0,
        ObjectID.TEAKTREE_UPDATE);
    public static final Waypoint ESTATE_AGENT = Waypoint.npc("Estate agent", 2983, 3371, 0, NpcID.POH_ESTATE_AGENT);
    public static final Waypoint HOSIDIUS = Waypoint.object("Hosidius portal", 1740, 3515, 0,
        ObjectID.POH_KOUREND_PORTAL);
    public static final Waypoint VULCANA = Waypoint.npc("Lady Vulcana", 1483, 3750, 0, NpcID.VULCANA_LOVAKENGJ,
        NpcID.VULCANA_LOVAKENGJ_VIS);

    // Farming and more construction
    public static final Waypoint JORRAL = Waypoint.npc("Jorral", 2435, 3348, 0, NpcID.MAKINGHISTORY_JORRAL);
    public static final Waypoint DREZEL = Waypoint.at("Drezel", 3440, 9896, 0);
    public static final Waypoint WARRIOR = Waypoint.at("Swamp warrior", 3150, 3207, 0);
    public static final Waypoint GARDENER = Waypoint.npc("Martin", 3077, 3260, 0, NpcID.MARTIN_THE_MASTER_FARMER);
    public static final Waypoint CAMP_TENT = Waypoint.object("Kebos tent", 1313, 3469, 0, ObjectID.TGOD_TENT);
    public static final Waypoint VELDABAN = Waypoint.npc("Veldaban", 2826, 10216, 0,
        NpcID.DWARF_CITY_BLACK_GUARD_LEADER);
    public static final Waypoint SIGNPOST = Waypoint.object("Canifis signpost", 3488, 3487, 0,
        ObjectID.FENK_SIGNPOST);
    public static final Waypoint ELLAMARIA = Waypoint.npc("Queen Ellamaria", 3228, 3479, 0, NpcID.QUEEN_ELLAMARIA);
    public static final Waypoint GARDEN_SUPPLIER = Waypoint.npc("Garden supplier", 3017, 3373, 0,
        NpcID.POH_GARDEN_SUPPLIER);
    public static final Waypoint SHAYZIEN_STYLES = Waypoint.at("Shayzien Styles", 1509, 3592, 0);
    public static final Waypoint COOKS_GUILD = Waypoint.at("Cooks’ Guild", 3143, 3449, 0);
    public static final Waypoint TITHE = Waypoint.npc("Tithe Farm", 1818, 3499, 0, NpcID.HOSIDIUS_TITHE_FARMER);
    public static final Waypoint CART = Waypoint.object("Reward cart", 1635, 3941, 0, ObjectID.WINT_REWARD_PILE);
    public static final Waypoint CURATOR = Waypoint.npc("Museum Curator", 3260, 3451, 0, NpcID.CURATOR);
    public static final Waypoint PHASMATYS = Waypoint.at("Port furnace", 3686, 3479, 0);
    public static final Waypoint TOCI = Waypoint.npc("Toci’s Gem Store", 1430, 2975, 0, NpcID.ALDARIN_GEM_STORE);
}
