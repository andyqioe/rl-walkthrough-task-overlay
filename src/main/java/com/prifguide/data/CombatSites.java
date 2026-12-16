package com.prifguide.data;

import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Quest starts and training destinations for the combat, gloves and Rift chapters. */
public final class CombatSites {
    private CombatSites() {}

    public static final Waypoint FRANKIE = Waypoint.npc("Frankie", 1830, 3725, 0,
        NpcID.PISCARILIUS_FISH_TRADER);
    public static final Waypoint CRAB_TRAPS = Waypoint.object("Pandemonium traps", 3035, 2976, 0,
        ObjectID.CRAB_TRAP_PANDEMONIUM_1, ObjectID.CRAB_TRAP_PANDEMONIUM_2, ObjectID.CRAB_TRAP_PANDEMONIUM_3);
    public static final Waypoint CHARLIE = Waypoint.npc("Charlie", 2606, 3264, 0,
        NpcID.EAGLEPEAK_ZOOKEEPER_CHARLIE);
    public static final Waypoint JERBOAS = Waypoint.npc("Avium Savannah", 1517, 3048, 0,
        NpcID.VARLAMORE_HUNTERJERBOA01);
    public static final Waypoint MATTHIAS = Waypoint.npc("Matthias", 2374, 3604, 0,
        NpcID.HUNTING_NPC_FALCONER, NpcID.HUNTING_NPC_FALCONER_NOBIRD);
    public static final Waypoint RUMOURS = Waypoint.npc("Guild basement", 1556, 9464, 0,
        NpcID.HG_GILMAN);
    public static final Waypoint SHURA = Waypoint.npc("Shura", 3808, 9744, 0,
        NpcID.SHURA, NpcID.SHURA_1OP, NpcID.SHURA_2OP);
    public static final Waypoint KARAMBWANJI = Waypoint.npc("Karamja lake", 2799, 3017, 0,
        NpcID._0_43_47_KARAMBWANJI);
    public static final Waypoint WANDERER = Waypoint.npc("Wanderer", 3315, 2849, 0,
        NpcID.ICS_LITTLE_REDHEADLADY_NORMEYES);
    public static final Waypoint DINING_ROOM = Waypoint.at("Castle dining room", 3208, 3224, 0);
    public static final Waypoint DENULTH = Waypoint.npc("Denulth", 2896, 3528, 0,
        NpcID.DEATH_IG_COMMANDER);
    public static final Waypoint CURATOR = Waypoint.npc("Curator Haig Halen", 3260, 3451, 0,
        NpcID.CURATOR);
    public static final Waypoint CATHERBY_DOCK = Waypoint.at("Charter ship", 2798, 3417, 0);
    public static final Waypoint CATHERBY_PATCH = Waypoint.npc("Catherby patches", 2815, 3468, 0,
        NpcID.FARMING_TOOLS_LEPRECHAUN);
    public static final Waypoint ASH = Waypoint.object("Volcanic ash", 3799, 3785, 0,
        ObjectID.FOSSIL_ASHPILE);
    public static final Waypoint OTTO = Waypoint.npc("Otto Godblessed", 2503, 3489, 0,
        NpcID.BRUT_OTTO);
    public static final Waypoint CLAY_GOLEM = Waypoint.npc("Clay golem", 3488, 3091, 0,
        NpcID.GOLEM_GOLEM, NpcID.GOLEM_BROKEN_GOLEM);
    public static final Waypoint FATHER_REEN = Waypoint.npc("Father Reen", 3272, 3159, 0,
        NpcID.AGRITH_REEN);
    public static final Waypoint RANTZ = Waypoint.npc("Rantz", 2630, 2981, 0,
        NpcID.RANTZ, NpcID.RANTZ_PRE_QUEST);
    public static final Waypoint TIFFY = Waypoint.npc("Sir Tiffy", 2997, 3372, 0,
        NpcID.RD_TELEPORTER_GUY);
    public static final Waypoint AVA = Waypoint.npc("Ava", 3094, 3357, 0,
        NpcID.ANMA_ASSISTANT);
    public static final Waypoint AWUSAH = Waypoint.npc("Awusah in Nardah", 3444, 2916, 0,
        NpcID.ELID_MAYOR);
    public static final Waypoint EMELIO = Waypoint.npc("Emelio", 1754, 3074, 0,
        NpcID.MAG_EMELIO_1OP);
    public static final Waypoint TIMFRAKU = Waypoint.npc("Timfraku", 2783, 3088, 1,
        NpcID.TBWT_TIMFRAKU);
    public static final Waypoint KARAMBWANS = Waypoint.at("Tiadeche's stall", 2781, 3058, 0);
    public static final Waypoint CLEANUP = Waypoint.at("Tai Bwo Wannai", 2795, 3065, 0);
    public static final Waypoint GRISH = Waypoint.npc("Grish", 2444, 3050, 0,
        NpcID.ZOGRE_OGRE_SHAMAN);
    public static final Waypoint NARNODE = Waypoint.npc("King Narnode", 2466, 3496, 0,
        NpcID.GRANDTREE_NARNODE, NpcID.GRANDTREE_NARNODE_1OP, NpcID.GRANDTREE_NARNODE_2OPS);
    public static final Waypoint ZOOKNOCK = Waypoint.npc("Zooknock", 2805, 9145, 0,
        NpcID.MM_ZOOKNOCK, NpcID.MM_ZOOKNOCK_AA);
    public static final Waypoint DAERO = Waypoint.npc("Daero", 2484, 3487, 1,
        NpcID.MM_DAERO, NpcID.MM_DAERO_1OP, NpcID.MM_DAERO_2OPS);
    public static final Waypoint DAGA = Waypoint.npc("Daga", 2759, 2775, 0,
        NpcID.MM_DAGA);
    public static final Waypoint GUILDMASTER = Waypoint.npc("Champions' Guild", 3190, 3362, 0,
        NpcID.GUILDMASTER);
    public static final Waypoint ACHIETTIES = Waypoint.npc("Achietties", 2902, 3511, 0,
        NpcID.ACHIETTIES);
    public static final Waypoint HIGH_PRIEST = Waypoint.npc("Sophanem temple", 3281, 2770, 0,
        NpcID.ICS_LITTLE_HIPRIEST_TOWN, NpcID.ICS_LITTLE_HIPRIEST_VIS);
    public static final Waypoint BRUNDT = Waypoint.npc("Brundt", 2659, 3670, 0,
        NpcID.VIKING_BRUNDT, NpcID.VIKING_BRUNDT_CHILD);
    public static final Waypoint MORD = Waypoint.npc("Mord Gunnars", 2644, 3709, 0,
        NpcID.FRIS_R_FERRYMAN_RELLEKKA);
    public static final Waypoint CONNAD = Waypoint.npc("Commander Connad", 2534, 3574, 0,
        NpcID.BARBASSAULT_BARBARIAN_COMMANDER);
    public static final Waypoint CRABS = Waypoint.npc("Ammonite crabs", 3736, 3830, 0,
        NpcID.FOSSIL_AMMONITECRAB);
    public static final Waypoint GEMSTONE = Waypoint.npc("Gemstone Crab", 1294, 3106, 0,
        NpcID.GEMSTONE_CRAB);
    public static final Waypoint FOSSILS = Waypoint.object("Fossil storage", 3747, 3802, 0,
        ObjectID.FOSSIL_STORAGE_CRATE1, ObjectID.FOSSIL_STORAGE_CRATE2);
    public static final Waypoint SEAWEED = Waypoint.at("Underwater patches", 3734, 10271, 0);
    public static final Waypoint NARDOK = Waypoint.npc("Nardok", 3322, 9608, 0,
        NpcID.DTTD_BONE_DEALER);

    public static final Waypoint ARNO = Waypoint.npc("Hespori cave", 1230, 3729, 0,
        NpcID.FARMING_GUILD_HESPORI_FARMER);
    public static final Waypoint MORTTON = Waypoint.at("Mort'ton shelf", 3481, 3281, 0);
    public static final Waypoint MOSOL = Waypoint.npc("Mosol Rei", 2883, 2951, 0,
        NpcID.MOSOL_REI);
    public static final Waypoint YANNI = Waypoint.npc("Yanni Salika", 2836, 2984, 0,
        NpcID.SHILOANTIQUES);
    public static final Waypoint AGENT = Waypoint.npc("Falador agent", 2983, 3371, 0,
        NpcID.POH_ESTATE_AGENT);
    public static final Waypoint TAVERLEY_HOME = Waypoint.at("Taverley portal", 2893, 3467, 0);
    public static final Waypoint SNAPE_GRASS = Waypoint.at("Hosidius coast", 1839, 3643, 0);
    public static final Waypoint VINERY = Waypoint.npc("Hosidius Vinery", 1808, 3556, 0,
        NpcID.FARMING_TOOLS_LEPRECHAUN);
    public static final Waypoint EXCHANGE = Waypoint.at("Grand Exchange", 3164, 3487, 0);
    public static final Waypoint OLD_MAN = Waypoint.npc("Strange Old Man", 3565, 3292, 0,
        NpcID.BARROWS_OLDMAN);
    public static final Waypoint SANFEW = Waypoint.npc("Sanfew", 2897, 3426, 1,
        NpcID.SANFEW);
    public static final Waypoint BURNTMEAT = Waypoint.npc("Burntmeat", 2845, 10058, 1,
        NpcID.EADGAR_TROLL_CHIEF_COOK);
    public static final Waypoint KANDUR = Waypoint.npc("Lord Kandur", 1782, 3572, 0,
        NpcID.HOSIDIUSQUEST_LORD_VIS);
    public static final Waypoint TOMAS = Waypoint.npc("Tomas Lawry", 1796, 3781, 0,
        NpcID.PISCQUEST_OFFICIAL_VISIBLE);
    public static final Waypoint MORI = Waypoint.npc("Mori", 1699, 3742, 0,
        NpcID.ARCQUEST_MORI_VISIBLE);
    public static final Waypoint VULCANA = Waypoint.npc("Lady Vulcana", 1483, 3748, 0,
        NpcID.VULCANA_LOVAKENGJ_VIS);
    public static final Waypoint PHILEAS = Waypoint.npc("Phileas Rimor", 1542, 3571, 0,
        NpcID.PHILEAS_RIMOR_VISIBLE);
    public static final Waypoint DIARY = Waypoint.at("Kourend Castle", 1648, 3665, 0);
    public static final Waypoint GHOMMAL = Waypoint.npc("Ghommal", 2879, 3547, 0,
        NpcID.WARGUILD_GHOMMAL_NPC, NpcID.WARGUILD_GHOMMAL);
    public static final Waypoint BRUTUS = Waypoint.npc("Lumbridge cows", 3263, 3299, 0,
        NpcID.COWBOSS);
    public static final Waypoint DEMON = Waypoint.npc("Catacombs", 1695, 10095, 0,
        NpcID.KOUREND_GREATER_DEMON1, NpcID.KOUREND_GREATER_DEMON2, NpcID.KOUREND_GREATER_DEMON3);
    public static final Waypoint GIANTS = Waypoint.at("Giants' Den", 1419, 3590, 0);
    public static final Waypoint ARCHAEOLOGIST = Waypoint.npc("Deranged archaeologist", 3683, 3708, 0,
        NpcID.FOSSIL_CRAZY_ARCHAEOLOGIST);
    public static final Waypoint SCURRIUS = Waypoint.at("Varrock sewers", 3299, 9869, 0);
    public static final Waypoint CHAMBERS = Waypoint.at("Chambers of Xeric", 1245, 3557, 0);
    public static final Waypoint GUILD = Waypoint.at("Warriors' Guild", 2856, 3545, 0);
    public static final Waypoint LORELAI = Waypoint.npc("Lorelai", 2909, 9972, 0,
        NpcID.WARGUILD_LORELAI);
    public static final Waypoint DIMINTHEIS = Waypoint.npc("Dimintheis", 3281, 3404, 0,
        NpcID.DIMINTHEIS);
    public static final Waypoint LATHAS = Waypoint.npc("King Lathas", 2579, 3294, 1,
        NpcID.KINGLATHAS_VIS);
    public static final Waypoint LEGENDS = Waypoint.npc("Legends' Guild", 2726, 3351, 0,
        NpcID.LEGENDS_GUILD_GUARD1);
    public static final Waypoint HOLT = Waypoint.npc("Martin Holt", 1664, 3670, 0,
        NpcID.AKD_MARTIN_HOLT_VIS_PROTEST, NpcID.AKD_MARTIN_HOLT_VIS);
    public static final Waypoint FARMER = Waypoint.npc("Draynor market", 3080, 3252, 0,
        NpcID.MASTER_FARMER_1, NpcID.MASTER_FARMER_2);
    public static final Waypoint FLOWERS = Waypoint.at("Hosidius patches", 1735, 3556, 0);
    public static final Waypoint LUCIEN = Waypoint.npc("Flying Horse Inn", 2573, 3322, 0,
        NpcID.IKOV_LUCIEN1, NpcID.IKOV_LUCIEN1_VIS);
    public static final Waypoint SMITH = Waypoint.npc("Asgarnia Smith", 3178, 3043, 0,
        NpcID.FOURDIAMONDS_INDIANA, NpcID.FOURDIAMONDS_INDIANA_VIS);
    public static final Waypoint SMOKE = Waypoint.at("Smoke Dungeon", 3309, 2962, 0);
    public static final Waypoint SHADOW = Waypoint.at("Shadow Dungeon", 2546, 3421, 0);
    public static final Waypoint BLOOD = Waypoint.at("Morytania cemetery", 3569, 3404, 0);
    public static final Waypoint ICE = Waypoint.npc("Ice Path", 2835, 3741, 0,
        NpcID.FOURDIAMONDS_TROLL_CHILD, NpcID.FOURDIAMONDS_TROLL_CHILD_CRYING);
    public static final Waypoint PYRAMID = Waypoint.at("Jaldraocht Pyramid", 3232, 2897, 0);
    public static final Waypoint VALDEZ = Waypoint.at("Glarial's Tomb", 2554, 3447, 0);
    public static final Waypoint KHAZARD = Waypoint.npc("General Khazard", 2723, 3622, 0,
        NpcID.SHADOW_MAJ_KHAZARD);
    public static final Waypoint CHEST = Waypoint.object("Castle basement", 3218, 9623, 0,
        ObjectID.HUNDRED_GOODCHEST, ObjectID.HUNDRED_GOODCHEST_BASE);
    public static final Waypoint SULLIUSCEPS = Waypoint.object("Mushroom Forest", 3678, 3805, 0,
        ObjectID.FOSSIL_CEP_MULTI6, ObjectID.FOSSIL_CEP_GROWN);

    public static final Waypoint ISLWYN = Waypoint.npc("Islwyn", 2205, 3161, 0,
        NpcID.ROVING_ISLWYN_1OP, NpcID.ROVING_ISLWYN_2OPS);
    public static final Waypoint STASH = Waypoint.at("Iorwerth Camp", 2199, 3254, 0);
    public static final Waypoint ELUNED = Waypoint.npc("Eluned", 2205, 3161, 0,
        NpcID.ROVING_FEMALE_WOODELF, NpcID.ROVING_FEMALE_WOODELF_1OP, NpcID.ROVING_FEMALE_WOODELF_2OP);
    public static final Waypoint ARIANWYN = Waypoint.npc("Arianwyn", 2353, 3172, 0,
        NpcID.REGICIDE_GOOD_ELF3);
    public static final Waypoint THORGEL = Waypoint.npc("Thorgel", 1861, 4643, 0,
        NpcID.MOURNING_DEATHALTER_DWARF_VIS);
    public static final Waypoint DEATH_ALTAR = Waypoint.at("Death Altar", 2203, 4837, 0);
    public static final Waypoint TEMPLE = Waypoint.at("Great Guardian", 3616, 9492, 0);
    public static final Waypoint MIND_ALTAR = Waypoint.at("Mind Altar", 2784, 4842, 0);
    public static final Waypoint REWARDS = Waypoint.object("Rewards Guardian", 3608, 9477, 0,
        ObjectID.GOTR_REWARD_RIFT);
    public static final Waypoint CORDELIA = Waypoint.npc("Cordelia", 3617, 9491, 0,
        NpcID.TOTE_CORDELIA_TEMPLE, NpcID.GOTR_CORDELIA);
}
