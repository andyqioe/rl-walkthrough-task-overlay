package com.prifguide.route;

import com.prifguide.data.DetourSites;
import com.prifguide.data.RouteSites;
import com.prifguide.data.Waypoint;
import java.util.List;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import static com.prifguide.data.MtaSites.*;
import static com.prifguide.route.Counter.Room.*;
import static com.prifguide.route.Counter.item;
import static com.prifguide.route.Section.MTA;

/** The two arenas are different places. Buy runes in the Wilderness, then earn points in the desert. */
final class Mta {
    private Mta() {}

    static final List<Step> ALL = List.of(
        at("Bond", "Set aside 2m GP", EXCHANGE,
            "Keep your blighted supplies. At the GE, offer 2m for one bond, cancel and leave the coins unclaimed. Check the offer first. A completed purchase cannot be cancelled."),
        at("Protect", "Secure the rest", RouteSites.COFFER,
            "Reach Ferox without using the minigame teleport. Put the rest in the LMS coffer in 1,000 GP units. Unnote food at the bank chest. Leave valuables behind."),
        at("Dagger", "Check your web cutter", DAGGER,
            "Keep your knife if you have one. Otherwise the Graveyard of Shadows north of Ferox has an iron dagger spawn. PvP starts outside the safe zone."),
        at("Lever", "Return to Edgeville", RouteSites.LEVER,
            "Return south safely. Keep your minigame teleport available. With food and a web cutter, pull the Edgeville lever into deep Wilderness."),
        at("Keep", "Leave the Keep", RouteSites.WEB_SOUTH,
            "Cut the web north of the lever. Go west along the north side of Mage Arena, beyond its entrance. The bank has two more webs. Watch for players."),
        at("EastWeb", "First bank web", EAST_WEB, "Enter the ruined building from the east. Cut the first web and walk west. The room beyond the lever is the safe area."),
        at("WestWeb", "Second bank web", WEST_WEB, "Cut the western web. If stuck between webs without a cutter, search the sack for a knife."),
        at("BankLever", "Enter the bank", BANK_LEVER, "Pull the lever inside the ruin. A teleblock prevents entry. Do not collect your cash until you are inside the bank."),
        at("Cash", "Collect the cancelled offer", BANKER, "In the underground bank, use Collect on Gundai. Take the 2m refund from the cancelled GE offer. Confirm the amount before buying runes."),
        at("Spells", "Buy your first runes", LUNDAIL, "Trade Lundail. Get 500 mind, 1,000 water and 1,000 earth runes. The counters use loose inventory stacks.")
            .tracking(item("Mind", ItemID.MINDRUNE, 500), item("Water", ItemID.WATERRUNE, 1000), item("Earth", ItemID.EARTHRUNE, 1000)),
        at("Runes", "Buy training runes", LUNDAIL, "Buy 2,000 nature, 1,000 cosmic and 800 law runes. These are starting estimates. Restock if you run short.")
            .tracking(item("Nature", ItemID.NATURERUNE, 2000), item("Cosmic", ItemID.COSMICRUNE, 1000), item("Law", ItemID.LAWRUNE, 800)),
        at("WandRunes", "Optional wand supplies", LUNDAIL, "For the Master wand route, add 2,200 nature, 1,000 cosmic and 1,000 law runes. The meters show totals including the first purchase.")
            .tracking(item("Nature", ItemID.NATURERUNE, 4200), item("Cosmic", ItemID.COSMICRUNE, 2000), item("Law", ItemID.LAWRUNE, 1800)),
        at("Ferox", "Keep 4,000 coins", RouteSites.COFFER, "Use the Clan Wars minigame teleport from the safe bank. Store excess GP in the LMS coffer. Keep at least 4,000 for supplies."),
        at("Staves", "Get both staves", ZAFF, "Use the Chronicle or go from Lumbridge to Varrock. Trade Zaff in the square. Buy an air staff and a fire staff for 1,500 GP each."),
        at("Dungeon", "Enter Edgeville Dungeon", EDGE_DUNGEON, "Enter the trapdoor in the ruined building. Head east and north toward the Wilderness gate. Carry only what you accept losing."),
        train("Thugs", "Reach 15 Magic", THUGS, Skill.MAGIC, 15,
            "Beyond the gate, cast Wind Strike on thugs with the air staff until 15 Magic and a looting bag drop. This is a PvP area."),
        at("Bag", "Bag the supplies", THUGS,
            "In the Wilderness, store the blighted supplies in your bag. Leave promptly. Retire spare mind runes only if you need the space."),
        at("Intro", "Mage Training Arena", LOBBY,
            "North of the Emir’s Arena, talk to the Entrance Guardian. Use standard spells. All rooms bar clues and caskets. Save the pouch, mud rune and wand purchases for later."),
        train("Grave", "Make bananas", GRAVE_PORTAL, Skill.MAGIC, 15,
            "Enter the east portal without bananas or peaches. Gather bones, cast Bones to Bananas and deposit fruit in the chute. Eat to heal. Get 200 points first.").tracking(GRAVE.forSpell()),
        train("Tele", "Solve the mazes", TELE_PORTAL, Skill.MAGIC, 33,
            "Use the south portal at 33 Magic. Wear the air staff and cast Telekinetic Grab to pull the guardian to the exit. Solve groups of five. Save spare laws.").tracking(TELE.forPouch()),
        train("Enchant", "Enchant shapes", ENCHANT_PORTAL, Skill.MAGIC, 49,
            "Enter the west portal. Use Lvl-3 Enchant with the fire staff at 49 Magic. Enchant dragonstones for double points. Use a lower spell until 49 if needed.").tracking(ENCHANT.forPouch()),
        train("Alchemy", "Deposit alchemy coins", ALCH_PORTAL, Skill.MAGIC, 55,
            "Store coins and coin pouches before the north portal. Alch the best cupboard item with the fire staff. Use Low from 21 or High from 55. Deposit coins. For the wand, stay to 1,031.").tracking(ALCH.forPouch()),
        train("Spell", "Unlock Bones to Peaches", REWARDS, Skill.MAGIC, 60,
            "Reach 60 Magic. Upstairs, spend 200 telekinetic, 200 graveyard, 2,000 enchantment and 300 alchemy points on the spell only.").tracking(TELE.forSpell(), GRAVE.forSpell(), ENCHANT.forSpell(), ALCH.forSpell()),
        at("Peaches", "Return with peaches", GRAVE_PORTAL,
            "Leave bananas and peaches outside the east portal. Cast Bones to Peaches inside. Each peach counts twice. Reach 151 graveyard points after buying the spell.").tracking(GRAVE.forPouch()),
        at("Reserve", "Reserve the pouch cost", LOBBY,
            "After the spell, keep enough for a rune pouch and one mud rune. Check the balances in the lobby. Leave these purchases for the Smithing chapter.").tracking(TELE.forPouch(), GRAVE.forPouch(), ENCHANT.forPouch(), ALCH.forPouch()),
        at("WandTele", "Optional wand mazes", TELE_PORTAL, "For all four wand tiers, earn 480 extra telekinetic points. Keep the base reserve.").tracking(TELE.forWand()),
        at("WandGrave", "Optional wand fruit", GRAVE_PORTAL, "Earn 480 more graveyard points with peaches. Clear excess rune rewards only when you need the room.").tracking(GRAVE.forWand()),
        at("WandEnchant", "Optional wand enchants", ENCHANT_PORTAL, "Add 4,800 enchantment points. Use your best available enchant and top up cosmics as necessary.").tracking(ENCHANT.forWand()),
        at("WandAlch", "Optional wand alchemy", ALCH_PORTAL, "If short, store coins and coin pouches before re-entry. UIM rewards go to inventory. The wand adds 530 alchemy points to the target. Buy it later for Slayer.").tracking(ALCH.forWand()),
        at("Withdraw", "Retrieve your cash", RouteSites.COFFER, "Keep the air staff. Free up the fire staff slot if needed. Use the Clan Wars teleport and withdraw your cash at the coffer."),
        at("Elements", "Restock for quests", DetourSites.AUBURY,
            "Trade Aubury in southeast Varrock. Stock 500 of each listed elemental rune plus 20 air runes for Waterfall Quest.")
            .tracking(item("Fire", ItemID.FIRERUNE, 500), item("Earth", ItemID.EARTHRUNE, 500), item("Water", ItemID.WATERRUNE, 500), item("Air", ItemID.AIRRUNE, 20)),
        train("Blast", "Prepare Wind Blast", DetourSites.AUBURY, Skill.MAGIC, 41, "Buy 500 death runes. Use the air staff for Wind Blast during quests. Top up later if needed.").tracking(item("Death", ItemID.DEATHRUNE, 500)),
        at("Marlo", "Start Daddy’s Home", DetourSites.MARLO, "If still needed, start with Marlo in Varrock. Inspect Yarlo’s home and gather the repair supplies.").quest(Quest.DADDYS_HOME),
        at("Planks", "Finish Daddy’s Home", SAWMILL, "Collect logs in the Lumber Yard and make regular planks. Bring 10 planks, 5 bolts of cloth, nails, a saw and a hammer. Finish the repairs and return to Marlo.").quest(Quest.DADDYS_HOME),
        at("Homes", "Two beginner contracts", DetourSites.AMY, "Ask Amy in Falador for beginner Mahogany Homes jobs. Complete two using the supply crate. You now have a house teleport destination."),
        at("Cloak", "Retrieve the cloak", PERDU, "Reclaim your earned Ardougne cloak from Perdu in the south tower of Lumbridge Castle. Use it to reach the monastery near the spirit tree."),
        train("Life", "Tower of Life", DetourSites.EFFIGY, Skill.CONSTRUCTION, 10, "Speak to Effigy outside the tower south of Ardougne. Repair the machines and finish the quest.").quest(Quest.TOWER_OF_LIFE),
        at("Ikov", "Enter the Temple of Ikov", IKOV, "Bring a lit light source and a knife or slash weapon. Go down the ladder south of the Ranging Guild. No quest start is needed."),
        at("Cellar", "Descend into darkness", CELLAR, "Go west from the entrance ladder. With the light lit, take the stairs down to the dark cellar."),
        at("Boots", "Boots of lightness", BOOTS, "Go east and cut the web. Pick up the boots. Retrace your path to the surface."),
        at("Market", "Gather quest supplies", MARKET, "Stock up on cakes in Ardougne. Get a rope and an iron axe if needed. Keep at least 208 coins for the Barcrawl."),
        at("Assault", "Unlock Barbarian Assault", ASSAULT, "Head to the Barbarian Outpost. Speak to Captain Cain and complete or skip the tutorial to unlock the minigame teleport."),
        at("Crawl", "Start the Barcrawl", GUARD, "Get the card from the guard at the Barbarian Outpost course gate. Keep it with you. Visit the listed pubs in any order as you pass them.").quest(Quest.ALFRED_GRIMHANDS_BARCRAWL),
        at("Waterfall", "Start Waterfall Quest", ALMERA, "Talk to Almera near Baxtorian Falls. Follow the river and investigate the book at the tourist centre before visiting the maze.").quest(Quest.WATERFALL_QUEST),
        at("Pebble", "Stop at the pebble", GOLRIE, "Descend the maze ladder. Find the key in the east room and free Golrie for Glarial’s pebble. Pause before entering the tomb.").quest(Quest.WATERFALL_QUEST),
        at("Village", "Tree Gnome Village", BOLREN, "Reach King Bolren in the maze centre. Bring six logs for the battlefield. Recover the orbs to unlock spirit tree travel.").quest(Quest.TREE_GNOME_VILLAGE),
        at("Fight", "Fight Arena", SERVIL, "Speak to Lady Servil by the northeast corner of the maze. Free her family and finish the arena sequence.").quest(Quest.FIGHT_ARENA),
        at("Unpack", "Retrieve blighted supplies", RouteSites.DITCH_SOUTH, "Use the Edgeville crossing on a quiet world. Never destroy a bag in Ferox, outside active Wilderness PvP or within two tiles of the ditch."),
        at("Hunter", "Find the Bounty portal", FEROX, "Leave the Wilderness first. On a Bounty Hunter world, use the Ferox portal to Daimon’s Crater. Check 32 combat and 12 hours played. Stay in the lobby.").tracking(Counter.combat(32)),
        at("Crates", "Fill supply crates", CRATE, "At the lobby crate, combine 8 blighted mantas or 8 blighted anglers, 2 blighted karambwans, 1 blighted super restore(4) and 1,000 GP per crate."),
        at("Pub", "Enter the Rogues’ Den", RouteSites.PUB, "Leave the Bounty Hunter world. Use the trapdoor behind the Burthorpe pub counter to find Martin."),
        at("Sell", "Sell the crates", RouteSites.MARTIN, "Trade Martin Thwait. Try two crates per world. Keep spare supplies you still need. Check the tomb restrictions before freeing more space."),
        at("Tomb", "Enter Glarial’s tomb", TOMB, "Store weapons, armour, Ardougne cloak, knife, nails, logs, runes and looting bag. Check other restrictions. Bring food. Use the pebble and collect the amulet and urn.").quest(Quest.WATERFALL_QUEST),
        at("Finish", "Finish Waterfall Quest", FALLS, "After leaving the tomb, recover six each of air, water and earth runes. Bring rope, amulet and urn. Take the raft. In the dungeon defeat a fire giant from a safespot for the optional achievement. Finish the pillars.").quest(Quest.WATERFALL_QUEST),
        at("Museum", "Varrock Museum", MUSEUM, "Go downstairs for the natural history quiz. Speak to Orlando Smith at the centre of the basement."),
        at("Quiz", "Finish the quiz", ORLANDO, "Answer three questions at each of the 14 displays. Speak to Orlando again for the Hunter and Slayer XP."),
        at("Bea", "The Birds and the Wasps", BEA, "Find Farmer Bea east of Varrock’s southeast mine. Help establish the bee farm and collect the Hunter reward.").quest(Quest.THE_BIRDS_AND_THE_WASPS),
        at("Mudfoot", "Mudfoot’s Big Adventure", HARLAN, "Speak to Captain Harlan by the Lumbridge general store. Bring Magic or Ranged for the last outlaw. Use the four combat lamps on Ranged.").quest(Quest.MUDFOOTS_BIG_ADVENTURE),
        at("Noose", "Buy a noose wand", ALECK, "Use the Fishing Trawler teleport and head south to Aleck’s Hunter Emporium in Yanille. Buy a noose wand."),
        train("Weasels", "Track four weasels", WEASELS, Skill.HUNTER, 7, "Travel south to the Feldip Hunter area. Follow tracks from burrows and use the noose wand on the final hiding spots. Keep four furs.").tracking(item("Furs", ItemID.HUNTINGBEAST_JUNGLE_FUR, 4)),
        at("Camo", "Make jungle camouflage", CLOTHES, "Take four furs and 40 coins to the Fancy Clothes Store in Varrock. Make both the top and legs. Store the set in a suitable armour case."),
        at("Priest", "Start Priest in Peril", ROALD, "Speak to King Roald at Varrock Palace. Investigate the temple east of Varrock and report back.").quest(Quest.PRIEST_IN_PERIL),
        at("Sword", "Prepare for Paterdomus", SWORDS, "Pick up an adamant sword in Varrock if needed. The temple guardian resists Magic. Bring a bucket and plan space for unnoted essence."),
        at("Essence", "Supply Drezel", TEMPLE, "Deliver 50 unnoted rune or pure essence to Drezel in batches. Three trips are fine. Finish Priest in Peril to access Morytania.").quest(Quest.PRIEST_IN_PERIL),
        train("Snail", "A Shell of a Friend", SNAIL, Skill.HERBLORE, 16, "You also need 15 Construction. Help the Juvenile Snail in the Haunted Woods. Rufus in Canifis sells raw food. Keep the pink snelm if desired. It cannot be replaced.").quest(Quest.A_SHELL_OF_A_FRIEND),
        pub("Moon", BLUE_MOON, "Varrock, south of the square"),
        pub("Blurberry", BLURBERRY, "Grand Tree, one floor up. Speak to Blurberry himself"),
        pub("Chest", PARROT, "Brimhaven, southwest of the Agility Arena"),
        pub("Dragon", DRAGON, "Southwest Yanille"),
        pub("Horse", HORSE, "North of Ardougne Castle"),
        pub("Forester", FORESTER, "Seers’ Village"),
        pub("Boar", BOAR, "Northeast of Varrock"),
        pub("Spirits", SPIRITS, "Musa Point on Karamja"),
        pub("Sun", SUN, "Falador"),
        pub("Anchor", ANCHOR, "Port Sarim"),
        at("Card", "Return the card", GUARD, "Show the completed card to the Barbarian guard to finish Alfred Grimhand’s Barcrawl. Restore drained stats before fighting.").quest(Quest.ALFRED_GRIMHANDS_BARCRAWL),
        train("Scorpions", "Start Scorpion Catcher", TOWER, Skill.PRAYER, 31, "Climb to the top floor of the Sorcerer’s Tower south of Seers’ Village. Get Thormac’s cage and consult a Seer.").quest(Quest.SCORPION_CATCHER),
        at("Hellhound", "Taverley Dungeon", SCORPION, "Bring the dusty key or use the 70 Agility pipe. Find the false wall and cage the scorpion. Safespot a hellhound for the optional combat achievement.").quest(Quest.SCORPION_CATCHER),
        at("Barb", "Outpost scorpion", OUTPOST, "Use the cage on the scorpion inside the Barbarian Outpost. Show the completed card at the gate if needed.").quest(Quest.SCORPION_CATCHER),
        at("Monks", "Monastery scorpion", MONASTERY, "Climb upstairs at Edgeville Monastery. Cage the last scorpion. Return all three to Thormac.").quest(Quest.SCORPION_CATCHER),
        at("Thormac", "Finish Scorpion Catcher", THORMAC, "Return to the top of the Sorcerer’s Tower. Hand in the cage and collect your Strength XP.").quest(Quest.SCORPION_CATCHER),
        at("Vampyre", "Vampyre Slayer", MORGAN, "Speak to Morgan in Draynor. Get garlic upstairs, see Dr Harlow at the Blue Moon Inn and take a hammer and stake to the manor cellar.").quest(Quest.VAMPYRE_SLAYER),
        at("Sail", "Pandemonium", DOCKS, "Meet Will and Anne on the Port Sarim docks. Finish the introductory voyage to unlock Sailing before using the next lamp.").quest(Quest.PANDEMONIUM),
        at("Ernest", "Ernest the Chicken", VERONICA, "Talk to Veronica at Draynor Manor. Recover the pressure gauge, rubber tube and oil can. Give them to the professor. Put the lamp on Sailing.").quest(Quest.ERNEST_THE_CHICKEN),
        at("Merlin", "Merlin’s Crystal", ARTHUR, "Start with King Arthur at Camelot. Free Merlin and keep Excalibur for the next quest.").quest(Quest.MERLINS_CRYSTAL),
        train("Grail", "Start Holy Grail", ARTHUR, Skill.ATTACK, 20, "Speak to King Arthur again. Follow Merlin’s lead to the High Priest of Entrana.").quest(Quest.HOLY_GRAIL),
        at("Entrana", "Visit Entrana", ENTRANA, "Use the monks’ boat from Port Sarim. Check all gear restrictions. Items left on public tables can be taken by other players.").quest(Quest.HOLY_GRAIL),
        train("Prayer", "Protect from Melee", ARTHUR, Skill.PRAYER, 43, "Recover Excalibur. Flinch the Black Knight Titan and finish with Excalibur. Return the Grail to Arthur for 11,000 Prayer XP. Check 43 Prayer and top up if short.").partOf(Quest.HOLY_GRAIL),
        train("Feud", "The Feud", ALI, Skill.THIEVING, 30, "Talk to Ali Morrisane in northern Al Kharid. Finish the Pollnivneach feud and return to him.").quest(Quest.THE_FEUD),
        at("Deal", "Negotiate a rune deal", DetourSites.AUBURY, "Start Rogue Trader with Ali and ask Aubury in Varrock about a rune deal. Only the rune shop branch is needed."),
        at("Trader", "Unlock the rune shop", ALI, "Return to Ali and solve a runedoku. Runedoku Helper can assist. Buy only needed teleport runes to save space."),
        at("Crabs", "Optional combat training", CRABS, "For a low-effort break, train at the Hosidius sand crabs. The guide also suggests Gemstone Crab. A rune sword and amulet of strength are optional.")
    );

    private static Step at(String id, String title, Waypoint site, String text) {
        return Step.visit("mta" + id, MTA, title, text, site);
    }

    private static Step train(String id, String title, Waypoint site, Skill skill, int level, String text) {
        return Step.train("mta" + id, MTA, title, text, site, skill, level);
    }

    private static Step pub(String id, Waypoint site, String area) {
        return at("Pub" + id, site.label, site, area + ". Show your Barcrawl card to the bartender and pay for the special drink. Watch your Hitpoints.")
            .quest(Quest.ALFRED_GRIMHANDS_BARCRAWL);
    }
}
