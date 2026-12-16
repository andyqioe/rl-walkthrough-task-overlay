# Prif Guide · Wilderness Agility

A local RuneLite plugin for the [Wilderness Agility chapter of the UIM walkthrough to Prifddinas](https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide_To_Prifddinas#Wilderness_Agility). It covers 12 main tasks and 47 optional tasks, including the Brimhaven alternative, other grinds, mass worlds and the optional Hitpoints build.

## Start playing

For a fresh checkout, install JDK 17 and Maven 3.9, then run `mvn clean package`. Open [run.command](run.command) on macOS or run `./run.command` from the repository. It starts a separate RuneLite development client with the plugin loaded. The local build uses the Java runtime bundled with RuneLite on macOS when `JAVA_HOME` is unset. The installed RuneLite app and Plugin Hub remain unchanged.

1. Open the **mountain icon** in the right sidebar. Log in to load your character's checklist. If needed, search RuneLite's plugin list for **Prif Guide**.
2. Choose **Route** or **Extras**. Click any task's checkbox to mark it finished or click again to reopen it. Click the task name to see its instructions. The arrows change steps without changing checkmarks. **Check and continue** finishes the current task and advances. **Mark unfinished** reopens the selected task.
3. Select **Run the course** to change the lap target or correct a missed ticket. **Leave the course now** points to the exit even before the target. At the end, choose **Start another trip** or use **Died? Rebuild supplies** after a death.
4. Open **Extras** for optional routes. Use **Display** to switch the overlay, instructions, meters, supply checks, risk reminders, paths, labels, highlights, map markers, completed tasks and links independently. The sidebar retains the active instruction when the HUD is hidden.

![RuneLite sidebar and game overlays rendered with sample data](docs/preview.png)

## Reading the guide

- **Mint dots** show a walking path on the loaded collision map. The mint tile and label mark the destination. Gold outlines identify matching objects and NPCs. A minimap arrow gives the bearing to a distant pin. It becomes a dot nearby. Distance is measured in map tiles, independent of obstacles.
- **XP** uses the current base skill XP and RuneLite's level table. The first milestone needs 52 Agility and 160,000 carried GP. The main goal needs 70 Agility and 10 million GP across inventory and the LMS coffer. Under **Store spare coins** or **Check both goals**, select 15m or 20m to track a stretch target.
- **Claimed laps** count observed increases of one Wilderness agility ticket inside the course. The counter survives ticket redemption and world hops. The server's reward streak is separate. The guide suggests about 50 laps on trip one and 100–150+ later, depending on risk.
- **Checkmarks** and trip settings are saved per character through RuneLite. All 59 tasks are editable. The Pyramid, course entry, lap target and final goals can check themselves. A manual check or uncheck takes priority through game updates and restarts. Select that task and click **Resume automatic checks** to use its live requirements again. Meters always show real progress. If a task is hidden, enable **Display → Completed tasks**.
- **New trips** reset the gear, food, travel, laps, exit, bag, sale and coffer tasks and their manual choices. **Died? Rebuild supplies** resets the Pyramid task if you still need Agility or cash for entry. With 52 Agility and enough GP saved, the guide points to the LMS coffer when you need to withdraw the fee. Other completed tasks carry over. Spending GP after reaching a milestone leaves its checkmark intact.
- **Display choices** belong to the RuneLite configuration profile. The plugin observes game state and draws guidance. All movement, combat, payments, item handling and world changes are yours.

**Wilderness risk** — Other players can attack at the course. The plugin cannot establish whether an area is safe. Verify the PvP indicator yourself before considering bag destruction. The first two tiles past the ditch, Ferox Enclave and non-Wilderness areas on ordinary worlds can delete the contents. Eligible drops are immediately public. Unnoted food and potions can disappear. See the [UIM looting bag rules](https://oldschool.runescape.wiki/w/Looting_bag#Ultimate_Ironmen).

## How the plugin fits together

| Layer | Responsibility |
|---|---|
| [Map data](src/main/java/com/prifguide/data) | Each activity has a catalogue of named tiles. A [waypoint](src/main/java/com/prifguide/data/Waypoint.java) has a plane and optional object or NPC IDs. |
| [Route rules](src/main/java/com/prifguide/route) | [Step](src/main/java/com/prifguide/route/Step.java) defines notes, visits and skill targets. [Route](src/main/java/com/prifguide/route/Route.java) selects the current instruction. [Journey](src/main/java/com/prifguide/route/Journey.java) tracks checks and trip progress. |
| [RuneLite integration](src/main/java/com/prifguide/PrifGuidePlugin.java) | [RuneLiteReader](src/main/java/com/prifguide/RuneLiteReader.java) reads game values once per tick. [CharacterProgress](src/main/java/com/prifguide/CharacterProgress.java) saves changes under the character key. |
| [Rendering](src/main/java/com/prifguide/render) | A shared view supplies the sidebar, HUD, scene markers and both maps. Swing sends edits to the client thread with the displayed character key. |

To add a task, choose a permanent ID, put its destination in the relevant sites file, then add a `Step.note`, `Step.visit` or `Step.train` entry to the main route or [optional tasks](src/main/java/com/prifguide/route/Detours.java). A training step can also specify a destination. Keep the ID when editing the wording or moving a pin. Add [route tests](src/test/java/com/prifguide/route) for the location, required level and any change of direction.

## Build and verification

The project targets Java 11 bytecode and pins RuneLite 1.13.10. Run `mvn clean package` after source changes. The build puts the plugin JAR, launcher classes and runtime dependencies in `target/`. Run `mvn -Dprif.preview=true test` to regenerate `target/preview.png` from the Swing and overlay renderers.

A clean build passed 74 automated tests, including checking and reopening every sidebar item. Three isolated RuneLite launches on macOS verified plugin activation, separate lap targets and manual overrides for two synthetic characters across two restarts. The same check verified that a recovery copy of an unreadable record survived the restart. No game account was used. Live timing, game updates, individual quest state and PvP conditions still require player judgment.

Navigation uses authored waypoints for travel and local pathfinding on the current plane. Distant pins give direction until their map area loads. Instances suppress scene markers and paths. Optional quest and diary tasks cover the key actions in the linked chapter. Use the in-game journal for additional requirements. For a route check, see the [main checklist](docs/verification.md), [Pyramid](docs/pyramid.md), [course and return route](docs/course.md) and [optional tasks](docs/detours.md).

The source guide is by the [Old School RuneScape Wiki contributors](https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide_To_Prifddinas?action=history). The adapted checklist text is available under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/). The overlay uses original graphics.
