package com.prifguide.data;

import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Lobby approaches, quest starts and individual Barcrawl stops. See docs/mta.md. */
public final class MtaSites {
    private MtaSites() {}

    public static final Waypoint EXCHANGE = Waypoint.npc("Exchange clerk", 3164, 3487, 0,
        NpcID.GE_CLERK_1, NpcID.GE_CLERK_2, NpcID.GE_CLERK_3, NpcID.GE_CLERK_4);
    public static final Waypoint DAGGER = Waypoint.at("Graveyard of Shadows", 3156, 3685, 0);
    public static final Waypoint EAST_WEB = Waypoint.object("First bank web", 3096, 3957, 0, ObjectID.BIGWEB_SLASHABLE);
    public static final Waypoint WEST_WEB = Waypoint.object("Second bank web", 3093, 3957, 0, ObjectID.BIGWEB_SLASHABLE);
    public static final Waypoint BANK_LEVER = Waypoint.object("Bank lever", 3090, 3957, 0, ObjectID.MAGEARENA_LEVER_TO_CELLAR);
    // The surface lever lands in region 10057. The old wiki pin is on the dungeon map.
    public static final Waypoint BANKER = Waypoint.npc("Mage Arena banker", 2534, 4714, 0, NpcID.MAGEARENA_BANKER);
    public static final Waypoint LUNDAIL = Waypoint.npc("Lundail", 2536, 4715, 0, NpcID.MAGEARENA_RUNESHOP);
    public static final Waypoint ZAFF = Waypoint.npc("Zaff", 3203, 3434, 0, NpcID.ZAFF, NpcID.SUROK_ZAFF);
    public static final Waypoint EDGE_DUNGEON = Waypoint.object("Edgeville trapdoor", 3098, 3469, 0, ObjectID.TRAPDOOR);
    public static final Waypoint THUGS = Waypoint.npc("Wilderness thugs", 3128, 9930, 0, NpcID.THUG);
    public static final Waypoint LOBBY = Waypoint.npc("Entrance Guardian", 3363, 3305, 0, NpcID.MAGICTRAINING_GUARD_ENTRANCE);
    public static final Waypoint GRAVE_PORTAL = Waypoint.object("Graveyard portal", 3365, 3318, 0, ObjectID.MAGICTRAINING_GRAVEDOOR);
    public static final Waypoint TELE_PORTAL = Waypoint.object("Telekinetic portal", 3363, 3316, 0, ObjectID.MAGICTRAINING_TELEDOOR);
    public static final Waypoint ENCHANT_PORTAL = Waypoint.object("Enchanting portal", 3361, 3318, 0, ObjectID.MAGICTRAINING_ENCHANTDOOR);
    public static final Waypoint ALCH_PORTAL = Waypoint.object("Alchemy portal", 3363, 3320, 0, ObjectID.MAGICTRAINING_ALCHEMDOOR);
    public static final Waypoint STAIRS = Waypoint.object("East stairs", 3366, 3306, 0, ObjectID.MAGICTRAINING_STAIRS_BASE);
    public static final Waypoint REWARDS = Waypoint.npc("Rewards Guardian", 3364, 3318, 1, NpcID.MAGICTRAINING_GUARD_REWARDS);
    public static final Waypoint SAWMILL = Waypoint.at("Lumber Yard", 3302, 3494, 0);
    public static final Waypoint PERDU = Waypoint.npc("Perdu in Lumbridge", 3230, 3215, 0, NpcID.LOST_PROPERTY_MERCHANT_MODEL);
    public static final Waypoint IKOV = Waypoint.object("Temple ladder", 2676, 3405, 0, ObjectID.LADDER_CELLAR);
    public static final Waypoint CELLAR = Waypoint.object("Dark stairs", 2651, 9803, 0, ObjectID.IKOV_DARKSTAIRSDOWN);
    public static final Waypoint BOOTS = Waypoint.at("Boots of lightness", 2654, 9769, 0);
    public static final Waypoint MARKET = Waypoint.at("Ardougne market", 2660, 3300, 0);
    public static final Waypoint ASSAULT = Waypoint.at("Barbarian Assault", 2533, 3571, 0);
    public static final Waypoint GUARD = Waypoint.npc("Barbarian guard", 2543, 3569, 0, NpcID.BARBGUARD1, NpcID.BARBGUARD1_PRECRAWL, NpcID.BARBGUARD1_POSTCRAWL);
    public static final Waypoint ALMERA = Waypoint.npc("Almera", 2521, 3499, 0, NpcID.ALMERA_WATERFALL_QUEST);
    public static final Waypoint GOLRIE = Waypoint.object("Maze ladder", 2533, 3156, 0, ObjectID.ROVING_GOLRIE_LADDER_TO_CELLAR);
    public static final Waypoint BOLREN = Waypoint.npc("King Bolren", 2542, 3171, 0, NpcID.KING_BOLREN);
    public static final Waypoint SERVIL = Waypoint.npc("Lady Servil", 2566, 3201, 0, NpcID.LADY_SERVIL, NpcID.LADY_SERVIL_VIS);
    public static final Waypoint FEROX = Waypoint.at("Ferox Enclave", 3138, 3623, 0);
    public static final Waypoint CRATE = Waypoint.object("Bounty supply crate", 3418, 4060, 0, 37548);
    public static final Waypoint TOMB = Waypoint.at("Glarial’s tomb", 2556, 3445, 0);
    public static final Waypoint FALLS = Waypoint.object("Waterfall raft", 2510, 3494, 0, ObjectID.LOGRAFT_WATERFALL_QUEST);
    public static final Waypoint MUSEUM = Waypoint.at("Varrock Museum", 3260, 3449, 0);
    public static final Waypoint ORLANDO = Waypoint.npc("Orlando Smith", 1759, 4956, 0, NpcID.VM_NATHIS_APPRENTICE);
    public static final Waypoint BEA = Waypoint.npc("Farmer Bea", 3313, 3378, 0, NpcID.BAW_BEA_MULTI, NpcID.BAW_BEA, NpcID.BAW_BEA_3OPS);
    public static final Waypoint HARLAN = Waypoint.npc("Captain Harlan", 3219, 3241, 0, NpcID.CAPTAIN_HARLAN);
    public static final Waypoint ALECK = Waypoint.at("Yanille Hunter shop", 2567, 3083, 0);
    public static final Waypoint WEASELS = Waypoint.at("Feldip hunting area", 2539, 2887, 0);
    public static final Waypoint CLOTHES = Waypoint.at("Fancy Clothes Store", 3281, 3397, 0);
    public static final Waypoint ROALD = Waypoint.npc("King Roald", 3221, 3475, 0, NpcID.KING_ROALD);
    public static final Waypoint SWORDS = Waypoint.at("Varrock Swordshop", 3206, 3399, 0);
    public static final Waypoint TEMPLE = Waypoint.at("Paterdomus", 3410, 3494, 0);
    public static final Waypoint SNAIL = Waypoint.at("Juvenile Snail", 3564, 3495, 0);
    public static final Waypoint BLUE_MOON = Waypoint.at("Blue Moon Inn", 3226, 3399, 0);
    public static final Waypoint BLURBERRY = Waypoint.at("Blurberry Bar", 2482, 3489, 1);
    public static final Waypoint PARROT = Waypoint.at("Dead Man’s Chest", 2795, 3162, 0);
    public static final Waypoint DRAGON = Waypoint.at("Dragon Inn", 2553, 3080, 0);
    public static final Waypoint HORSE = Waypoint.at("Flying Horse Inn", 2575, 3322, 0);
    public static final Waypoint FORESTER = Waypoint.at("Forester’s Arms", 2695, 3493, 0);
    public static final Waypoint BOAR = Waypoint.at("Jolly Boar Inn", 3280, 3498, 0);
    public static final Waypoint SPIRITS = Waypoint.at("Karamja Spirits Bar", 2924, 3146, 0);
    public static final Waypoint SUN = Waypoint.at("Rising Sun Inn", 2957, 3372, 0);
    public static final Waypoint ANCHOR = Waypoint.at("Rusty Anchor", 3050, 3257, 0);
    public static final Waypoint TOWER = Waypoint.at("Sorcerer’s Tower", 2702, 3405, 0);
    public static final Waypoint THORMAC = Waypoint.npc("Thormac", 2701, 3407, 3, NpcID.THORMAC);
    public static final Waypoint SCORPION = Waypoint.at("Taverley scorpion", 2877, 9796, 0);
    public static final Waypoint MONASTERY = Waypoint.at("Monastery upstairs", 3058, 3488, 1);
    public static final Waypoint OUTPOST = Waypoint.at("Outpost scorpion", 2553, 3570, 0);
    public static final Waypoint MORGAN = Waypoint.npc("Morgan", 3098, 3270, 0, NpcID.MORGAN, NpcID.MORGAN_PRE, NpcID.MORGAN_POST);
    public static final Waypoint DOCKS = Waypoint.at("Will and Anne", 3026, 3211, 0);
    public static final Waypoint VERONICA = Waypoint.npc("Veronica", 3110, 3332, 0, NpcID.VERONICA);
    public static final Waypoint ARTHUR = Waypoint.npc("King Arthur", 2764, 3515, 0, NpcID.KING_ARTHUR, NpcID.KR_MULTI_KING_ARTHUR);
    public static final Waypoint ENTRANA = Waypoint.at("Entrana monks", 3048, 3234, 0);
    public static final Waypoint ALI = Waypoint.npc("Ali Morrisane", 3304, 3211, 0, NpcID.FEUD_ALI_M);
    public static final Waypoint CRABS = Waypoint.at("Hosidius sand crabs", 1767, 3427, 0);
}
