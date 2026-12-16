# Agility Pyramid checks

The [walkthrough, Wilderness Agility](https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide_To_Prifddinas?oldid=15435358#Wilderness_Agility) calls for 160,000 gp total and expects level 52 by then. The plugin checks carried coins and base Agility independently. A player starting with zero needs 16 sales at 10,000 gp each on a normal world. Expenses can add laps. A held top only counts once sold. Actual Agility XP determines progress because falls and the level-dependent lap bonus change the XP earned. See [Agility Pyramid](https://oldschool.runescape.wiki/w/Agility_Pyramid?oldid=15419120) and [Pyramid top](https://oldschool.runescape.wiki/w/Pyramid_top).

## Approach

- Below level 30 the plugin suggests [Draynor Village rooftops](https://oldschool.runescape.wiki/w/Draynor_Village_Rooftop_Course), available at level 1. The rough wall at 3103, 3279 starts the course. The two tightropes, narrow wall, wall, gap and crate are on plane 3. The object IDs match the [south](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/12338.dat) and [north](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/12339.dat) map regions.
- The suggested desert approach uses [Shantay Pass](https://oldschool.runescape.wiki/w/Shantay_Pass) at 3302, 3116, checked against [region 13104](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/13104.dat). A pass costs 5 gp unless exempt. Two [magic carpets](https://oldschool.runescape.wiki/w/Magic_carpet) cost up to 400 gp. Change at Pollnivneach by walking from the northern arrival to the southern [Rug Merchant](https://oldschool.runescape.wiki/w/Rug_Merchant) at 3348, 2942. Walk southwest from Nardah. Carry filled waterskins and food. Falls can deal 10 damage.
- Cross the western rocks (11948) at 3335, 2828. [Simon Templeton](https://oldschool.runescape.wiki/w/Simon_Templeton?oldid=15391462) is near 3344, 2828. Cross the eastern rocks (11949) at 3349, 2828 with level 30 Agility, then climb the stairs at 3354, 2831. The return markers point to the opposite sides of both rock walls.

## Course

The lower three floors use [region 13356](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/13356.dat). The last two use [region 12105](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/12105.dat), a separate copy of the pyramid. These are archive 5 map groups from [OpenRS2 cache 2796](https://archive.openrs2.org/caches/runescape/2796), OSRS build 243, 9 December 2026. The table lists clockwise traversal order. Each of the first four circuits ends at the next southwest stairs.

| Floor | Region | Plane | Route |
|---|---|---|---|
| 1 | 13356 | 1 | Roll, wall, ledge, plank, roll, cross gap, ledge, stairs |
| 2 | 13356 | 2 | Cross gap, jump, cross gap, roll, sliding block, ledge, wall, jump, stairs |
| 3 | 13356 | 3 | Wall, ledge, jump, plank, stairs |
| 4 | 12105 | 2 | Jump, wall, sliding block, roll, jump, wall, stairs |
| 5 | 12105 | 3 | Collect top, roll, jump, doorway |

All 33 marker destinations and representative landing tiles appear in [PyramidTest](../src/test/java/com/prifguide/route/PyramidTest.java). Clickable pins use object coordinates from the map placements with [RuneLite Agility object IDs](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/plugins/agility/Obstacles.java). Walking over a [stone block](https://oldschool.runescape.wiki/w/Stone_block_(Agility_Pyramid)) triggers its roll. For rolls and [sliding blocks](https://oldschool.runescape.wiki/w/Pyramid_block_(Agility_Pyramid)), the pin marks a tile beyond the obstacle. Watch the moving block before proceeding.

At the summit, climb the [rocks](https://oldschool.runescape.wiki/w/Climbing_rocks_(Agility_Pyramid)) at 3043, 4697 (10851) before using the [doorway](https://oldschool.runescape.wiki/w/Doorway_(Agility_Pyramid)) at 3045, 4696 (10855). The doorway resets the top and returns the player to the base at [3364, 2830](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/plugins/agility/Courses.java). The plugin assumes one hand-in after each lap. Carrying a previous top up the pyramid can make the summit prompt skip collection.

## Verification limits

The [Shortest Path](https://github.com/Skretzo/shortest-path) 1.23.2 collision map independently confirmed the basin and camp boundaries. Flood fills from Simon and the course exit yielded 79 camp tiles and 402 basin tiles, with no misclassified walkable tiles in the surrounding area. From the representative landings, each marker is within two tiles of a reachable position. The tests simulate positions and inventory changes. Live server timing, NPC movement and falls during animation still need an in-game check.
