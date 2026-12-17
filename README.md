# Prif Guide · UIM Walkthrough

A local RuneLite plugin for the [Ultimate Ironman walkthrough to Prifddinas](https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide_To_Prifddinas#Wilderness_Agility). Follow 14 chapters from Wilderness Agility through the PvM epilogue, including the optional Sailing route. The sidebar has 751 chapter tasks and 47 Wilderness extras. Some guide checkboxes are split into smaller stops, purchases and goals.

## Ledger HUD

The default overlay pairs gold RuneScape Bold headings with sans-serif instructions and counters. It shows the next action and unfinished goals. At the Mage Training Arena, the active room's points appear above XP remaining. Open **Show details** in the sidebar for full directions and all balances.

![Ledger showing a Witch's House step with one missing item, one ready and one equipped](docs/ledger.png)

**Prif Guide → Display → Ledger HUD** switches between Ledger and the glass HUD. **Text only** takes precedence over both layouts. RuneLite saves these settings in the active profile.

## Choose a glass theme

Open **Prif Guide → Display → Glass theme** to style the sidebar, scene label and path. Ledger keeps its teal background. Turn off **Ledger HUD** to use the selected glass theme on the overlay too.

![Tide, Pearl and Prism drawn by the plugin with sample data](docs/glass.png)

| Theme | During play |
|---|---|
| **Tide** (default) | Smoked teal glass with instructions and all enabled balances together. **Show details** opens the step in the sidebar when the full HUD is visible. |
| **Pearl** | Frosted white capsules for the title, unfinished goals and destination. The sidebar keeps the exact balances, including completed goals. |
| **Prism** | Iridescent purple glass with a chapter ring and colored progress rings. A dash in an arena ring means the value is unavailable. |

Pearl and Prism move the instruction into the sidebar while the step card is in view. Closing the sidebar or scrolling past the card brings enabled HUD instructions back. The game overlay uses translucent Java2D gradients and edge highlights without sampling game frames. The screenshots use an illustrated backdrop.

[Compare Display controls](docs/glass-display.png) · [View the chapter picker and skill meters](docs/chapters.png)

## Start playing

For a fresh checkout, install JDK 17 and Maven 3.9, then run `mvn clean package`. Open [run.command](run.command) on macOS or run `./run.command` from the repository. It starts a separate RuneLite development client with the plugin loaded. The local build uses the Java runtime bundled with RuneLite on macOS when `JAVA_HOME` is unset. The installed RuneLite app and Plugin Hub remain unchanged.

1. Open the **mountain icon** in the right sidebar. Log in to load your character's checklist. If needed, search RuneLite's plugin list for **Prif Guide**.
2. Open **Route → Chapters** and pick a chapter. For the Mage Training Arena and 43 Prayer, select **MTA & Protect Melee**. Each chapter shows its checked count and opens at the first unfinished task. A completed chapter opens at its first task. **Extras** contains the Wilderness alternatives and optional grinds.
3. Select a task name for directions. Click its checkbox to finish it, then click again to reopen it. Use the arrows to move between steps and chapters without changing checkmarks. **Check and continue** finishes the current task and advances. **Mark unfinished** reopens it.
4. Open **Display** to control the overlay, instructions, meters, supply checks, risk reminders, paths, labels, highlights, map markers, completed tasks and links. Enable **Text only** to remove the backgrounds, icons and bars from the overlay and destination label. Numeric progress stays visible. **Font size** sets the overlay body text from 11 to 20 px and scales the headings, meters and scene label with it. The sidebar keeps its own size. **Restore all visuals** returns to Ledger with Tide at 13 px and all visibility options enabled.
5. In **Wilderness Agility**, select **Run the course** to change the lap target or correct a missed ticket. **Leave the course now** points to the exit even before the target. At the end, choose **Start another trip** or use **Died? Rebuild supplies** after a death.

![RuneLite sidebar and game overlays rendered with sample data](docs/preview.png)

## Sync completed quests

Log in with Prif Guide enabled. Over the first few game ticks, the plugin checks RuneLite's quest journal and fills in eligible walkthrough and Extras rows, even if you have never selected them. The scan keeps your current task and works with Quest Helper disabled. It never starts a helper.

- One completion can cover several steps. Each Recipe for Disaster branch has its own check. Rows with a separate purchase, diary task or other independent objective stay manual.
- Your manual checks and unchecks take priority on every login. Select a task and click **Resume automatic checks** to use its game status again.
- The scan only adds checkmarks. If you disconnect during the scan, your next login picks up any remaining eligible tasks. Each character has separate progress.

## Follow Quest Helper

Enable [Quest Helper](https://runelite.net/plugin-hub/show/quest-helper) in RuneLite. Click a **quest title** in the walkthrough to start the matching helper. The walkthrough sidebar stays open. You still start the in-game quest yourself. Clicking the checkbox only changes the checkmark.

- **Start Quest Helper** starts guidance for the selected unfinished quest. Use it after login or after you stop a helper. RuneLite’s quest journal determines whether the quest is finished, so manual checkmarks stay independent.
- The switch changes to **Stop Quest Helper** while a helper is running, including one started directly in Quest Helper. Stop closes the active helper and restores your walkthrough instructions and markers. Your selection and checkmarks stay in place.
- When Quest Helper ends on its own, the walkthrough returns automatically. Prif Guide always follows the active helper. You can still hide individual visuals in **Display**.
- The HUD and sidebar follow the active step. Selecting a different quest switches helpers. Clicking the same title resumes a stopped helper.
- When Quest Helper finds the NPC or object, the label follows that target and the ground tile disappears. Walking dots, distance and the minimap pointer follow the target’s position. The world map pin keeps the step’s fixed location when available.
- Prif Guide keeps Quest Helper’s own outline when it’s visible. With **Display → Objects and NPCs** enabled, Prif Guide supplies an outline if Quest Helper has no model highlight selected. Location-only steps and targets that haven’t loaded yet use the usual tile marker.
- When RuneLite reports that the selected quest has changed from unfinished to finished, Prif Guide checks all eligible steps for that quest and selects the next unfinished step. It skips checked steps across chapters and stays within Route or Extras. At the end of the list, it stays on the completed step.
- If the next step is another quest, click **Start Quest Helper** when ready. Stopping the helper manually, importing past completions at login or completing a previously selected quest keeps your current selection. Manual overrides and separate objectives keep their checkmarks.
- Hover over a title to see which helper it opens. **Check manually** means the row has a separate objective such as a diary task or a purchase. There are 218 linked steps across 154 quests and miniquests. Of those steps, 200 support automatic checks and 18 keep manual checks. Recipe for Disaster uses a separate check for each branch.
- Steps without a target clear the old markers. Walking dots can lead toward a destination beyond the loaded scene. In an instance, the path needs a live target or an unambiguous room on your plane. Quest Helper handles puzzles and dialogue choices.

### Required quest items

**Required now** shows the active step’s items and quantities. When a step has no item list, **Section items** shows the matching Quest Helper section if available. **Quest items** lists other supplies for the whole quest. You may have used some of them earlier. Recommendations and optional teleports are excluded.

- Ledger counts satisfied requirements across the whole step or section. **Equip** changes to **Equipped** when Quest Helper confirms the equipment check. RuneLite supplies item icons when a requirement has a single known item ID. Grouped alternatives stay together as text.
- Turn off **Display → Quest-wide items on Ledger** for just the current step or section. The sidebar keeps the full requirements and advice.
- **✓** means Quest Helper considers the requirement met. **○** means it is missing. **•** marks a note or an item without a reliable check. Equipment, alternatives and special storage rules use Quest Helper’s own checks.
- The HUD shows up to four items, with the current step first and missing supplies first within each group. The sidebar shows the full list. Use **Display → Required quest items** to hide or show items on both surfaces.
- Prif Guide can only list requirements that Quest Helper publishes. Some custom steps give directions in text alone.

## Reading the guide

- **Colored dots** show the shortest walk across the loaded terrain on your plane. For distant pins, Prif Guide asks [Shortest Path](https://github.com/Skretzo/shortest-path/blob/master/docs/Cross-plugin-communication.md) for a route without changing its displayed path. If that plugin is unavailable or has no walking route yet, the dots lead to the closest reachable tile to the pin and update as you move. This local fallback can miss detours around distant obstacles.
- **Destination markers** appear when the target comes into view. Gold outlines identify matching objects and NPCs on walkthrough steps. A minimap arrow gives the bearing to a distant pin. It becomes a dot nearby. Distance is measured in map tiles, independent of obstacles.
- **XP** uses the current base skill XP and RuneLite's level table. In Wilderness Agility, the first milestone needs 52 Agility and 160,000 carried GP. The main goal needs 70 Agility and 10 million GP across inventory and the LMS coffer. Under **Store spare coins** or **Check both goals**, select 15m or 20m to track a stretch target.
- **Arena points** use the visible training room or lobby balances. A dash means the value is unavailable. After Bones to Peaches unlocks, its cost comes off the remaining targets. The route defers the rune pouch and mud rune to Smithing and the optional Master wand to Slayer.
- **Item and combat goals** use the active step’s inventory stacks or combat level. Loose inventory counts exclude supplies in the rune pouch, ship cargo and other storage. XP and inventory meters do not mark quests or purchases complete.
- **Claimed laps** count observed increases of one Wilderness agility ticket inside the course. The counter survives ticket redemption and world hops. The server's reward streak is separate. The guide suggests about 50 laps on trip one and 100–150+ later, depending on risk.
- **Checkmarks** and trip settings are saved per character through RuneLite. All 798 tasks are editable. Eligible quest tasks, the Pyramid, course entry, lap target and final goals can check themselves. A manual check or uncheck takes priority through game updates and restarts. Select that task and click **Resume automatic checks** to use its live requirements again. Manual edits leave the underlying meters unchanged. If a task is hidden, enable **Display → Completed tasks**.
- **New trips** reset the gear, food, travel, laps, exit, bag, sale and coffer tasks and their manual choices. **Died? Rebuild supplies** resets the Pyramid task if you still need Agility or cash for entry. With 52 Agility and enough GP saved, the guide points to the LMS coffer when you need to withdraw the fee. Other completed tasks carry over. Spending GP after reaching a milestone leaves its checkmark intact.
- **Display choices** belong to the RuneLite configuration profile. The plugin observes game state and draws guidance. All movement, combat, payments, item handling and world changes are yours.

**Wilderness risk** — Other players can attack at the course. The plugin cannot establish whether an area is safe. Verify the PvP indicator yourself before considering bag destruction. The first two tiles past the ditch, Ferox Enclave and non-Wilderness areas on ordinary worlds can delete the contents. Eligible drops are immediately public. Unnoted food and potions can disappear. See the [UIM looting bag rules](https://oldschool.runescape.wiki/w/Looting_bag#Ultimate_Ironmen).

## How the plugin fits together

| Layer | Responsibility |
|---|---|
| [Map data](src/main/java/com/prifguide/data) | Each activity has a catalogue of named tiles. A [waypoint](src/main/java/com/prifguide/data/Waypoint.java) has a plane and optional object or NPC IDs. |
| [Route rules](src/main/java/com/prifguide/route) | [Step](src/main/java/com/prifguide/route/Step.java) defines notes, visits and skill targets with optional [counters](src/main/java/com/prifguide/route/Counter.java). [Route](src/main/java/com/prifguide/route/Route.java) selects the current instruction. [Journey](src/main/java/com/prifguide/route/Journey.java) tracks checks and trip progress. |
| [RuneLite integration](src/main/java/com/prifguide/PrifGuidePlugin.java) | [RuneLiteReader](src/main/java/com/prifguide/RuneLiteReader.java) reads game values once per tick. [CharacterProgress](src/main/java/com/prifguide/CharacterProgress.java) saves changes under the character key. |
| [Quest Helper integration](src/main/java/com/prifguide/quest) | Resolves the helper by its published name and uses [QuestManager](https://github.com/Zoinkwiz/quest-helper/blob/master/src/main/java/com/questhelper/managers/QuestManager.java) to start and stop helpers. [RuneLite quest state](https://github.com/runelite/runelite/blob/master/runelite-api/src/main/java/net/runelite/api/Quest.java) supplies completion independently. The Hub plugin stays optional and in its own class loader. |
| [Guide display](src/main/java/com/prifguide/render) | `View` calculates progress and visibility. [LedgerCard](src/main/java/com/prifguide/render/LedgerCard.java) arranges the compact HUD. [GuideCard](src/main/java/com/prifguide/render/GuideCard.java) arranges the glass HUD, text-only overlay and sidebar. |
| [Reusable UI](src/main/java/com/prifguide/render/ui) | `CardRenderer` measures, draws and caches immutable rows. `Controls` builds Swing controls. `Theme` supplies fonts, colors and highlights. This package depends only on the JDK. |

To add a task, choose a permanent ID, put its destination in the relevant sites file, then add a `Step.note`, `Step.visit` or `Step.train` entry to the main route or [optional tasks](src/main/java/com/prifguide/route/Detours.java). A training step can also specify a destination. Add `tracking` for item, arena or combat targets. For quests, append `.quest(Quest.COOKS_ASSISTANT)` or the corresponding RuneLite quest. Use `.partOf(quest)` when the task also requires a separate manual check. Register new chapters in [Section](src/main/java/com/prifguide/route/Section.java) and `Route.mainRoute()`. Keep the ID when editing the wording or moving a pin. Add [route tests](src/test/java/com/prifguide/route) for the location, required level and any change of direction.

Each surface caches its last rendered image. `LedgerIcons` looks up and scales sprites on the client thread. A pending sprite can load on the next tick without delaying the item text. `LedgerLayout` draws the compact rows. The HUD and scene label share an immutable `OverlayStyle`. The sidebar keeps a fixed font size and full directions when HUD instructions are hidden.

## Build and verification

The project targets Java 11 bytecode and pins RuneLite 1.13.10. Run `mvn clean package` after source changes. The build puts the plugin JAR, launcher classes and runtime dependencies in `target/`. Use `mvn -Dprif.preview=true test` to regenerate `target/glass.png`, `target/glass-display.png`, `target/preview.png` and `target/chapters.png` with sample data and the Swing and overlay renderers.

A clean build with the installed Quest Helper JAR passed 168 tests, including Witch’s House item and equipment checks, pending sprites, font changes, theme switching, overlay transparency, image reuse and checking and reopening every sidebar item. An isolated RuneLite launch verified plugin activation and the magnet, cheese and leather glove sprites at the login screen. Five isolated runs with RuneLite’s profile manager verified all three themes, text-only mode, font size, path visibility, quest following and restored defaults. Three isolated RuneLite launches on macOS verified that a synthetic character could save all 798 checks, reopen one after restart and retain the remaining 797 on the next launch. Separate profiles retained independent lap targets and manual overrides. The recovery copy of an unreadable record also survived. No game account was used.

The [advance tests](src/test/java/com/prifguide/route/QuestAdvanceTest.java) check all 218 quest-linked steps, including the 18 with independent objectives. They also cover skipped chapters, manual overrides, login and the end of a list.

The [login tests](src/test/java/com/prifguide/route/QuestLoginTest.java) cover 200 eligible tasks across 151 distinct quest records. The scan reads up to 32 additional quest states per tick, then stops. Isolated runs with simulated game responses verified profile changes, logout, restart, manual overrides and sidebar updates.

### Repeat the Quest Helper check

Quest Helper 4.19.0 keeps live targets in internal lists. If a later version makes them unavailable, Prif Guide falls back to the step’s map point. The Hub scenario simulates the moving citizen in Twilight’s Promise and an object that appears and disappears without a fixed waypoint. The [rendering tests](src/test/java/com/prifguide/quest/QuestEntityTest.java) check that the label moves with the model and leaves room for Quest Helper’s arrow.

By default Maven skips one test that needs a local Hub JAR. To run it with the rest of the suite, supply the path to your installed Quest Helper JAR. When exactly one version is installed, use the following commands.

```sh
set -- "$HOME"/.runelite/plugins/quest-helper_*.jar
test "$#" -eq 1 && test -f "$1" && mvn "-Dquest.helper.jar=$1" clean package
```

The [Hub test](src/test/java/com/prifguide/quest/QuestHelperHubTest.java) loads the JAR in a separate class loader. The [scenario](tools/QuestHelperScenario.java) simulates selection and compares instructions and tiles with all 11 Cook’s Assistant steps in 4.19.0. It also checks changing targets, dialogue without a tile, deselection, step and section supplies, alternate item IDs, quantity thresholds and grouped choices. It tests every linked task against the installed catalogue, checking the requested helper by quest ID or exact Recipe for Disaster branch. A recording manager checks start, stop and restart, including delayed clicks after the active quest changes. Custom steps that expose only text can still require the native Quest Helper overlay.

### Repeat the map checks

Run these commands from the repository with JDK 17, Maven, Python 3.9+ and curl. The first map check downloads the reference files to `target/map-check`. Use `--cache` with another directory to keep them across clean builds.

```sh
mvn clean package
python3 tools/check_map.py
python3 tools/check_map.py --offline MtaSites
```

The [map checker](tools/check_map.py) reads the [compiled waypoints](tools/MapSites.java) and compares them with [OpenRS2 cache 2796](https://archive.openrs2.org/caches/runescape/2796) and the [Shortest Path v1.23.2 collision map](https://github.com/Skretzo/shortest-path/tree/v1.23.2/src/main/resources). All 459 named waypoints passed.

| Marker | Count | Check |
|---|---:|---|
| Fixed object | 114 | At least one matching object ID on the player plane within two tiles, accounting for bridges, plus a nearby walking connection |
| NPC area | 219 | Nearby walking connection. RuneLite checks the NPC ID within 12 tiles at runtime |
| Other land tile | 117 | Walking connection within two tiles on the specified plane |
| Offshore | 9 | Nonzero sea-map entry at the destination. No walking line across water |

These checks cover the walkthrough’s static waypoints. They cannot establish a complete route, the current position of a moving NPC, a quest-dependent spawn or a navigable sailing course. Walking dots stop at the limits of the live collision map on the current plane. Instances suppress static walkthrough paths and scene markers. The built-in quest steps cover starts and key checkpoints. Live MTA widget timing and the full route still need in-game testing.

### Chapter notes and sources

- [Wilderness Agility](docs/verification.md) · [Pyramid](docs/pyramid.md) · [Course and return route](docs/course.md) · [Extras](docs/detours.md)
- [Mage Training Arena and Protect from Melee](docs/mta.md)
- [Tempoross, Wintertodt, Smithing, Farming and Construction](docs/skilling.md)
- [Combat quests, Herblore, Barrows gloves and Guardians of the Rift](docs/combats.md)
- [Slayer, level 70 skills, Song of the Elves, Sailing and the PvM epilogue](docs/finale.md)

The source guide is by the [Old School RuneScape Wiki contributors](https://oldschool.runescape.wiki/w/Guide:Ultimate_Ironman_Walkthrough_Guide_To_Prifddinas?action=history). The adapted checklist text is available under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/). The overlay uses original graphics.
