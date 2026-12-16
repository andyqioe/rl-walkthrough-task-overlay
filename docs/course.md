# Wilderness Agility checks

The [walkthrough](https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide_To_Prifddinas#Wilderness_Agility) sets the goals and suggested trip lengths. The [course rules](https://oldschool.runescape.wiki/w/Wilderness_Agility_Course#Obstacles) determine which obstacle comes next. Entry requires 52 Agility and the pipe requires 49. The guide aims for an unboosted 52 before entry.

## Locations

Coordinates are world tiles on player plane 0. The player stands on the marker tile and interacts with the nearby object. The marker sometimes differs from the object's spawn because blocked tiles cannot be walking destinations.

| Action | Object ID | Object tile | Marker tile | Agility XP |
|---|---|---|---|---|
| Enter from the south | 23555 | 2998, 3917 | 2998, 3916 | |
| Pay, tag or redeem | 53224 | 3005, 3936 | 3005, 3935 | Depends on tickets |
| Use the pipe heading north | 23137 | 3004, 3938 | 3004, 3937 | 12.5 |
| Swing north | 23132 | 3005, 3952 | 3005, 3952 | 20 |
| Cross the stones west | 23556 | 3001, 3960 | 3002, 3960 | 20 |
| Balance west on the log | 23542 | 3001, 3945 | 3002, 3945 | 20 |
| Climb south down the rocks | 23640 | 2993–2995, 3936 | 2994, 3937 | 498.9 after all four previous obstacles |
| Recover underground | 17385 | 3005, 10363 | 3005, 10362 | |
| Leave by the south gate | 23552, 23554 | 2998 and 2997, 3931 | 2998, 3931 | |

I checked the object positions in archive 5 of [OpenRS2 cache 2796](https://archive.openrs2.org/caches/runescape/2796) from Jagex, build 243, 9 December 2026. The [surface](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/11837.dat) and [pit](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/11937.dat) regions contain terrain in file 0 and object placements in file 1. The stones and log use bridge tiles with setting 3 on cache plane 1. Both are approached on player plane 0. The other end of the pipe at 3004, 3948 has the same ID as the entrance.

The IDs match [RuneLite's Agility plugin](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/plugins/agility/Obstacles.java) and the 1.13.10 API. Its [course definitions](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/plugins/agility/Courses.java) place the finish at x 2993–2995, y 3933. I checked each walking segment between the landing side of one obstacle and the next marker against the [Shortest Path](https://github.com/Skretzo/shortest-path) 1.23.2 collision map, including both ladder recovery routes. The southwest rocks platform is isolated from the gate. A player there must climb down even when leaving.

## Walking from the lever

The Edgeville lever (26761) at 3090, 3475 leads to the Deserted Keep. Walk north to 3158, 3950 and cut the web (733) at 3158, 3951. The [Edgeville](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/12342.dat) and [Keep](https://archive.openrs2.org/caches/runescape/2796/archives/5/groups/12605.dat) map regions confirm these objects and the return lever (1815) at 3153, 3923.

From the north side of the web, follow the markers west along the outside of Mage Arena, then southwest and around the course fence. The return trip uses the reverse order.

| Web | East of arena | North of arena | West of arena | West of lava | East of course | South fence | Gate |
|---|---|---|---|---|---|---|---|
| 3158, 3952 | 3123, 3954 | 3103, 3960 | 3083, 3960 | 3053, 3930 | 3023, 3928 | 3003, 3911 | 2998, 3916 |

I replayed both directions through `WalkPath.find` at one and two tiles per update, using the collision map's open cardinal edges. The next marker advances when the player reaches its east-west coordinate within two tiles. All four replays took 166 tile moves and visited the six intermediate markers in order. These checks cover terrain only. Other players can attack along this route.

## Lap and reward checks

- The five obstacles total 571.4 XP. RuneLite exposes whole XP, so the tracker accepts either rounding result for the pipe and rocks. An observed fall keeps the failed obstacle selected. Rope and log failures lead to the same ladder. A failed stone crossing stays above ground.
- The [dispenser](https://oldschool.runescape.wiki/w/Agility_dispenser) awards a ticket per completed lap. Paid loot requires an open looting bag. Starting the next lap without tagging resets the paid streak. Leaving forfeits the 150,000 gp deposit. Hopping or logging out inside costs ten streak laps.
- The [ticket rate](https://oldschool.runescape.wiki/w/Wilderness_agility_ticket) applies to the entire batch. It rises from 200 to 210, 220 and 230 XP per ticket at 11, 51 and 101 tickets respectively. The exit prompt assumes redemption of all held tickets. Players under threat can go straight to the gate.

## Limits

The tests replay positions, XP, ticket changes and dispenser availability. Live server timing remains untested. The plugin cannot tell whether you are safe from other players. Enabling it halfway through a lap relies on position until it observes XP or availability. In particular, enabling it next to the ladder after a fall can obscure which obstacle failed. Retry the failed obstacle if the suggested one differs.
