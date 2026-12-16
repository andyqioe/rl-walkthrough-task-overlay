# MTA and Protect from Melee

The 92 tasks follow the [16 December 2026 walkthrough, revision 15435358](https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide_To_Prifddinas?oldid=15435358#MTA_and_Protect_Melee). The shopping route goes to the Mage Arena bank in the Wilderness. The training rooms and the rewards shop are at the Mage Training Arena in the desert. [MtaSites](../src/main/java/com/prifguide/data/MtaSites.java) keeps the two sets of pins separate.

## Getting to the rune shop

- The walkthrough suggests placing a 2m bond order and cancelling it immediately. A filled [Grand Exchange](https://oldschool.runescape.wiki/w/Grand_Exchange) order is a purchase. Check the outcome. Leave the refund unclaimed until you are inside the bank. The plugin cannot tell whether an offer filled or a route is safe from other players.
- The [surface map](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/12349.dat) puts webs 733 at (3095, 3957) and (3092, 3957), followed by lever 5959 at (3090, 3956). The markers are one tile away. The [lever table](https://github.com/Skretzo/shortest-path/blob/v1.23.2/src/main/resources/transports/teleportation_levers.tsv) leads to (2539, 4712). The [bank map](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/10057.dat) places return lever 5960 there and the bank icon at (2535, 4713).
- [Gundai](https://oldschool.runescape.wiki/w/Gundai) uses NPC 1600. The [Lundail](https://oldschool.runescape.wiki/w/Lundail) pin at (3109, 10357) had no walking connections in the checked map. The plugin uses (2536, 4715) as an **area marker** inside the verified room. A nearby NPC must match 1601 for Lundail's outline to appear.
- The base shopping list is 500 mind, 1,000 water, 1,000 earth, 2,000 nature, 1,000 cosmic and 800 law runes. The wand option brings the last three totals to 4,200, 2,000 and 1,800. The counters read loose inventory stacks. Actual usage depends on the spells cast and the runes earned.

## Training and rewards

The [desert map](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/13363.dat) confirms all four portal IDs and the east stairs, 10771 at (3367, 3306). A reward step first points to those stairs, then to the Rewards Guardian on plane 1. The training steps hide their entrance marker when the corresponding room counter is visible.

| Room and entrance | Magic milestone | Spell cost | Spell + pouch + mud rune | Balance after spell | Total including all wand tiers |
|---|---|---:|---:|---:|---:|
| [Graveyard](https://oldschool.runescape.wiki/w/Creature_Graveyard) east 23676 | 15 for bananas | 200 | 351 | 151 | 831 |
| [Telekinetic](https://oldschool.runescape.wiki/w/Telekinetic_Theatre) south 23673 | 33 for Telekinetic Grab | 200 | 351 | 151 | 831 |
| [Enchanting](https://oldschool.runescape.wiki/w/Enchanting_Chamber) west 23674 | 49 for Lvl-3 Enchant | 2,000 | 3,515 | 1,515 | 8,315 |
| [Alchemy](https://oldschool.runescape.wiki/w/Alchemist%27s_Playground) north 23675 | 21 for Low and 55 for High Alchemy | 300 | 501 | 201 | 1,031 |

The [arena entry rules](https://oldschool.runescape.wiki/w/Mage_Training_Arena) exclude clue scrolls and caskets. The graveyard also excludes bananas and peaches. Store coins and coin pouches before entering the alchemy room. UIM rewards return to inventory, so getting the optional wand points on the first visit can save another trip.

The [rewards table](https://oldschool.runescape.wiki/w/Mage_Training_Arena#Rewards) lists each wand upgrade separately. The walkthrough saves the pouch and mud rune for Smithing, and the wand for Slayer. The starting totals assume you still need all of those purchases. After unlocking [Bones to Peaches](https://oldschool.runescape.wiki/w/Bones_to_Peaches) at 60 Magic, RuneLite varbit 1505 reduces each target by the spell cost. Early purchases of other rewards need manual adjustment by the player.

[RuneLiteReader](../src/main/java/com/prifguide/RuneLiteReader.java) reads the visible numeric room widget or the lobby balance. A dash means no readable value. [Counter tests](../src/test/java/com/prifguide/CounterTest.java) use simulated RuneLite widgets. Live widget timing and NPC positions still need an in-game check.

## Quest checkpoints

- The [Temple of Ikov dungeon](https://oldschool.runescape.wiki/w/Temple_of_Ikov_(dungeon)) uses ladder 17384 at (2677, 3405) and dark stairs 98 at (2650, 9804). The boots marker is a pickup area. Bring light and a way to cut the web.
- Pause [Waterfall Quest](https://oldschool.runescape.wiki/w/Waterfall_Quest) after the pebble. Ladder 5250 is at (2533, 3155). Check [Glarial’s Tomb restrictions](https://oldschool.runescape.wiki/w/Glarial%27s_Tomb) before entering. Collect the runes for the pillars after leaving. The route reuses the Wilderness bag checks before the [Bounty supply crate](https://oldschool.runescape.wiki/w/Bounty_supply_crate_(manta_ray)) at (3417, 4059), object 37548. The combat counter cannot determine played time or world eligibility.
- [A Shell of a Friend](https://oldschool.runescape.wiki/w/A_Shell_of_a_Friend) requires 16 Herblore and 15 Construction. The ten pubs in [Alfred Grimhand’s Barcrawl](https://oldschool.runescape.wiki/w/Alfred_Grimhand%27s_Barcrawl) have individual checks. Budget 208 GP and carry the card.
- [Holy Grail](https://oldschool.runescape.wiki/w/Holy_Grail) gives 11,000 Prayer XP. The Prayer meter uses the character’s actual XP toward 50,339 for level 43. Complete the quest and confirm the unlock before marking it done.
