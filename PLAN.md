# Vivian's Comprehensive Woodcutting – Plan

A RuneLite plugin for Old School RuneScape that tracks woodcutting sessions, highlights trees, times respawns, helps with Forestry events, and sends useful alerts. The goal is a public release on the **RuneLite Plugin Hub**.

Repo: `snider967/comprehensive-woodcutting-runelite-plugin`

---

## 1. Constraints we design around

### Plugin Hub rules
- **No automation.** We never send input, click, or move the camera. Everything we add is information: overlays, panels and notifications.
- **Menu changes.** Hub review is strict here. We do not swap or remove menu entries. At most we might deprioritize a misclick-prone option later, and only after checking the current rules.
- **No duplication of core.** RuneLite already ships a **Woodcutting** plugin. It has a basic session overlay, redwood/tree respawn timers, and some Forestry highlights. Reviewers push back on plugins that only copy core features, so this plugin needs a clear angle (see §2).
- **External network calls.** Avoid them. For prices, use RuneLite's built-in `ItemManager` (GE prices, no extra HTTP). Any other HTTP call shows a warning on the Hub, so skip it unless there is a strong reason.
- **Java 11 target**, built with Gradle from the official `runelite/example-plugin` template.

### Local toolchain (none installed yet)
`git`, a JDK and `gh` are not on this machine. Phase 0 sets them up.

---

## 2. What makes this plugin different from core

| Area | Core Woodcutting plugin | This plugin |
|---|---|---|
| Session stats | Small overlay: logs cut, XP/hr | **Sidebar panel**: per-tree breakdown, logs/hr, XP/hr, GP/hr, time to level/goal, nests, Forestry rewards. Session history is saved between logins |
| Tree highlighting | Limited | Highlight by tree type, **colored by whether your level can cut it**, optional tile/hull/outline styles, minimap dots |
| Respawn timers | Some trees | Every tree type, with configurable display (pie, text, both) and a "respawning soon" color shift |
| Forestry | Partial highlights | One event helper: start/end notification, short on-screen instructions per event, event timer, and per-event reward tracking |
| Alerts | Mostly via the separate Idle Notifier | Woodcutting-specific alerts: stopped chopping, inventory full, tree depleted, nest dropped, Forestry event started, level/goal reached |

The **panel and saved stats** are the headline feature. They are the most clearly new, so they come first.

---

## 3. Architecture

```
com.comprehensivewoodcutting
├── ComprehensiveWoodcuttingPlugin.java  // entry point; subscribes to events, wires the pieces together
├── ComprehensiveWoodcuttingConfig.java  // @ConfigGroup settings (sections: Panel, Overlays, Timers, Forestry, Alerts)
├── data/
│   ├── TreeType.java              // enum: object IDs, stump IDs, level, XP, log item ID, respawn range
│   ├── ForestryEvent.java         // enum: NPC/object IDs, short instructions, rewards
│   └── AxeType.java               // optional: axe animation IDs, used for "is chopping" detection
├── tracking/
│   ├── ChopStateTracker.java      // chopping / idle state from animation + interaction target
│   ├── SessionTracker.java        // counts, rates, GP, goals; ends the session on logout (not on world hop)
│   ├── TreeTracker.java           // trees and stumps in the scene; depletion time; respawn estimates
│   └── ForestryTracker.java       // active event, start time, participation
├── persistence/
│   ├── SessionHistoryStore.java   // appends sessions to a JSON-lines file per account, through RuneLite's Filepath utility
│   └── CsvExporter.java           // writes the history to a CSV file chosen with Filepath.Chooser
├── ui/
│   ├── WoodcuttingPanel.java      // PluginPanel shown from a NavigationButton in the sidebar
│   ├── TreeHighlightOverlay.java  // scene overlay: hull/outline/tile
│   ├── RespawnTimerOverlay.java   // scene overlay on stumps
│   ├── ForestryOverlay.java       // event highlights and instruction box
│   └── MinimapOverlay.java
└── notify/
    └── AlertManager.java          // wraps RuneLite's Notifier; one config toggle per alert
```

### Key RuneLite hooks
| Need | API / event |
|---|---|
| Logs gained | `ItemContainerChanged` (inventory diff) and the `ChatMessage` "You get some …" |
| XP gained | `StatChanged` (Skill.WOODCUTTING) |
| Chopping / idle | `GameTick` + `client.getLocalPlayer().getAnimation()` (woodcutting `AnimationID`s) |
| Trees and stumps | `GameObjectSpawned` / `GameObjectDespawned` (a tree changing to a stump at the same tile = depleted) |
| Bird nests | `ItemSpawned` (ground items) and the chat message |
| Forestry events | `NpcSpawned`/`NpcDespawned`, `GameObjectSpawned`, chat messages, varbits |
| Prices | `ItemManager.getItemPrice()` |
| Settings and saved data | `ConfigManager` (RSProfile-scoped, so data is kept per account) |
| Drawing | `OverlayManager`, `ModelOutlineRenderer`, `OverlayUtil` |
| Sidebar | `ClientToolbar` + `NavigationButton` |

### Respawn timer approach
OSRS tree respawns are partly random and some depend on the world's player count, so a timer can only be an estimate. For each tree we store a min–max range from the OSRS Wiki and draw progress from the moment of depletion. The plugin can only time depletions it has seen. A stump that was already there when you arrived shows "unknown" instead of a guess.

---

## 4. Phased roadmap

Each phase ends with something you can run in the dev client.

**Phase 0 – Environment**
- Install Git, JDK 11 (Eclipse Temurin), IntelliJ IDEA Community, and optionally GitHub CLI.
- Clone the repo and copy in the `runelite/example-plugin` template (Gradle wrapper, `runelite-plugin.properties`, test launcher).
- Rename the package and classes, set up `.gitignore`, and confirm the dev client launches with the plugin enabled.

**Phase 1 – Core tracking (no UI yet)**
- `TreeType` data, `ChopStateTracker`, `SessionTracker`.
- Debug output to chat or the log to confirm logs, XP and nests are counted correctly at several tree types.
- Unit tests for the rate and time-to-level math.

**Phase 2 – Sidebar panel** *(headline feature)*
- Live session view: totals, rates, GP/hr, per-tree rows, progress bar to the next level or a custom goal.
- Session ends on logout or manual reset; saved session history per account with paging and CSV export.
- A goals editor covering every goal type, with progress bars and ETAs.

**Phase 3 – Alerts**
- `AlertManager` with toggles: idle (configurable delay), inventory full, nest dropped, level/goal reached.

**Phase 4 – Tree overlays and respawn timers**
- Highlighting by type and level, style options, minimap dots.
- `TreeTracker` and respawn timer overlay on stumps.

**Phase 5 – Forestry helper**
- Event detection for each event type, notification on start, instruction box, event timer.
- Track Forestry rewards (anima-infused bark, leaves, etc.) in the panel.
- This is the highest-effort phase: each event has its own IDs and mechanics, which need testing in game.

**Phase 6 – Polish and Hub submission**
- Config cleanup, icon, README with screenshots, and a performance check (no per-frame allocations in overlays).
- Open a PR to `runelite/plugin-hub` adding `plugins/<name>` with the repo URL and commit hash.

---

## 5. Testing strategy
- **Unit tests** (JUnit, included in the template) for the pure logic: rate calculation, session timeouts, the tree→stump depletion state machine, history serialization.
- **Manual testing in game** through the dev client, with a checklist per phase covering common trees (normal, oak, willow, teak, maple, yew, magic, redwood) and each Forestry event.
- Use the RuneLite **Developer Tools** plugin (`--developer-mode`) to look up object, NPC and animation IDs.

---

## 6. Decisions
1. **Name:** Vivian's Comprehensive Woodcutting. This is the display name shown in RuneLite and on the Plugin Hub. Code identifiers stay short and free of apostrophes: package `com.comprehensivewoodcutting`, main class `ComprehensiveWoodcuttingPlugin`, config group `comprehensivewoodcutting`.
2. **Session boundary:** a session ends **on logout**. World hops (`GameState.HOPPING`) and loading screens do not end it. A manual "Reset session" button in the panel also ends it.
3. **GP/hr basis:** a setting with three options: GE price, high-alch value, or "don't show".
4. **Goals:** all of them, each configurable and combinable: target level, target XP, log count (total or per log type), time spent, GP earned, and nest count. Each active goal gets a progress bar and an ETA in the panel. Goals can be session-scoped or lifetime.
5. **History:** no fixed cap. Sessions are saved to a JSON-lines file per account in the plugin's data folder, through RuneLite's `Filepath` utility (a Hub requirement; it uses `internalName = "comprehensivewoodcutting"`), which holds far more than `ConfigManager` can. The panel pages through history, and an **Export CSV** button uses `Filepath.Chooser` for the save dialog. Lifetime totals are added up from the history file when you log in, so the file is the only source of truth.
6. **Forestry:** v1 covers **every Forestry event**. Phase 5 is split into one sub-step per event so each can be tested on its own.

---

## 7. Status and handoff (updated 2026-11-28)

### Where things stand
- **Git:** the last commit is `8c3c41a` (Phase 2), pushed to `origin/main`. Everything from Phases 3–5 and the extras is **uncommitted** in the working tree: 15 modified files and about 20 new ones. Don't run `git checkout`/`reset`/`stash` before committing, or the work is lost.
- **Build:** `./gradlew build` passes with 58 unit tests (checked 2026-11-28).
- **Next step:** Vivian runs the in-game checklist below. Then: fix what's reported, commit and push (only when asked), then Phase 6.

### Resuming in a new session
1. Read this section and the checklist results Vivian reports, by checklist number.
2. For each failure, find the code in the file map below. Turn on "Debug messages" (Debug settings) for chat output about logs, XP and nests.
3. Re-run `./gradlew build` after fixes. Vivian re-tests with `./gradlew run`.
4. When Vivian says so, commit (for example "Add alerts, tree overlays, respawn timers and Forestry helper") and push.

### File map (`src/main/java/com/comprehensivewoodcutting/`)
| Area | Files |
|---|---|
| Wiring, events, alerts, history I/O | `ComprehensiveWoodcuttingPlugin`, `ComprehensiveWoodcuttingConfig`, `PriceMode`, `RateBasis` |
| Game data | `data/TreeType`, `WoodcuttingAnimations`, `StumpIds`, `ForestryEvent`, `ForestryHelpers`, `NestType` |
| Session logic | `tracking/ChopStateTracker`, `InventoryLogDiff`, `LogAttribution`, `SessionTracker`, `WoodcuttingSession`, `Totals`, `Rates`, `AlertTracker` |
| Trees and Forestry state | `tracking/TreeTracker`, `TreeRespawn`, `ForestryTracker` |
| Goals | `goals/Goal`, `GoalType`, `GoalScope`, `GoalProgress`, `GoalEvaluator` |
| History | `persistence/SessionRecord`, `SessionHistoryStore`, `CsvExporter` |
| Sidebar | `ui/WoodcuttingPanel`, `PanelSnapshot`, `PanelListener`, `GoalDialog`, `PanelIcon` |
| Overlays | `ui/TreeOverlay`, `TreeMinimapOverlay`, `ForestryOverlay`, `ForestryInfoOverlay`, `SessionStatsOverlay` |

### Phase 6 to-do (after testing)
- Decide on the overlap with the core Woodcutting plugin (see Known limitations). Likely: keep the overlapping features but turn them off by default.
- Remove or hide the debug setting and the `::cwstats`/`::cwreset` commands, or document them.
- README with screenshots of the panel, overlays and the Forestry box; a check of the icon size.
- Performance check: no allocation-heavy work in the overlays each frame.
- Open the Plugin Hub PR (`plugins/comprehensive-woodcutting` with the repo URL and commit hash), with the `Generated-by: Claude Code` footer from `AGENTS.md`.

| Phase | State |
|---|---|
| 0: Environment | Done |
| 1: Core tracking | Done, tested in game |
| 2: Sidebar panel, goals, history | Done, tested in game (new goal bar colours not yet checked) |
| 3: Alerts | Written and unit tested, **not tested in game** |
| 4: Tree highlights and respawn timers | Written and unit tested, **not tested in game** |
| 5: Forestry helper | Written and unit tested, **not tested in game** |
| Extras (see below) | Written and unit tested, **not tested in game** |
| 6: Polish and Hub submission | Not started |

Phases 3–5 and the extras were written while unattended and stay uncommitted until they're tested.

### Extras added after Phase 5
- **XP filter:** only Woodcutting XP earned while chopping (within about 6 s) or during a joined Forestry event counts. XP lamps no longer inflate a session.
- **Active time:** time spent chopping, or in a Forestry event you joined, is tracked separately from total time. A "Rates based on" setting (default: active) controls per-hour rates and ETAs. "Chop for minutes" goals count active time. History lines saved before this use their full duration as active time.
- **Forestry events joined:** an event counts as joined if you chopped within about 12 s before it started, matching the game's rule for full rewards. The count shows in the session, lifetime, history CSV, and a new "Join Forestry events" goal type.
- **Nest types:** seed, ring, egg, clue and empty nests are told apart by the ground item that appears at your feet. They show as "Nests 3 (2 seed, 1 clue)", with a separate "Clue nest" alert (on by default) and CSV columns.
- **In-game stats box** (Panel settings, off by default): active time, XP/hr, logs/hr, GP/hr, time to level and the first unfinished goal.
- **CSV** gained active_minutes, forestry_events and one column per nest type, added at the end so older spreadsheets still line up.

### How Phases 3–5 work
- **Alerts** use RuneLite's `Notifier` with one `Notification` setting each (so each can have its own sound, tray or flash settings): stopped chopping (after a configurable delay, default 3 s), inventory full, tree fell, bird's nest, level up, goal complete, Forestry event started. `tracking/AlertTracker` makes each fire once per change.
- **Respawn timers** use the game's own countdown. The client runs script 5474 when a stump appears, with the stump's coordinates and exact respawn ticks; `onScriptPreFired` reads it (the same source as core). `data/StumpIds` holds the 106 stump IDs from the core plugin, written with gameval names.
- **Tree highlights** recognise trees by object name and a "Chop"/"Cut" action, so every tree variant works without an ID list. Colours depend on boosted Woodcutting level vs `TreeType.level` (OSRS Wiki). Styles: outline, hull or tile, plus optional minimap dots.
- **Forestry**: `data/ForestryEvent` lists all 9 events with their NPC/object IDs, a duration and instructions from the wiki. `tracking/ForestryTracker` starts an event on its first entity and ends it on its last, and doesn't restart it across a scene reload. The overlays show an info box (event, approximate time left, what to do) and highlights:
  - The correct ritual circle is the one whose letter and number (shape/colour) no other circle shares.
  - Flowering bushes are coloured by pair.
  - The anima-infused root is highlighted gold.
  - Fox traps, beehives, pheasant nests, rainbows, sapling ingredients and unpruned entlings are highlighted.
  - The fox and pheasants are highlighted orange.
  - Each entling shows the prune option it's asking for.

### Known limitations and risks
- **Overlap with core:** RuneLite's core Woodcutting plugin also has respawn timers, Forestry notifications and some Forestry highlights. Before Hub submission, decide what this plugin does differently, or make overlapping features off by default.
- **Forestry events seen from a distance** don't count as joined unless you were chopping when they started.
- **Struggling Sapling:** the mulch ingredient order isn't solved, only highlighted.
- **Flowering bush pairs** are coloured by NPC ID, assuming bushes with the same ID are a pair.
- **Ritual circles:** assumes the A–D letter and 1–4 number in the NPC names are shape and colour.
- **Entling hints** depend on the entling saying its request as overhead text.

### In-game test checklist for Phases 3–5 and extras
Restart the dev client (`./gradlew run`). New settings sections: Alerts, Tree highlights, Respawn timers, Forestry.

**Alerts**
1. Chop, then stand still for more than 3 seconds. You should get one "You've stopped chopping." Walking straight to the next tree shouldn't trigger it.
2. Fill your inventory while chopping (basket closed): one "Your inventory is full."
3. Turn on "Tree fell" and chop a tree until it becomes a stump: "Your tree fell."
4. Goals: add a session goal that's nearly done (e.g. 1 log). Finishing it should send "Goal complete: ...". Logging back in shouldn't repeat it.
5. Level up, nests and Forestry starts are worth checking when they happen.

**Tree highlights**
6. Trees you can cut should be outlined green. Switch "Highlight trees" to "All trees" and higher-level trees should show red.
7. Try the Hull and Tile styles, "Include normal trees", and minimap dots.
8. Hop worlds or walk to a new area: highlights should follow and nothing should be left floating.

**Respawn timers**
9. When any stump appears (yours or someone else's), a pie and seconds countdown should show, turning green for the last 10 seconds. Check whether it hits 0 as the tree grows back.
10. Try each timer style.

**Forestry** (chop near other players or in a busy spot until an event spawns)
11. A notification and an info box (top left) should show the event name, time left and instructions.
12. Check each event's highlights as you see them, especially the ritual circle (does standing on the highlighted one work?), the bush colour pairs, and the entling hints.
13. The info box should disappear when the event ends.

**Extras**
14. Chop for a bit, idle for a minute, then chop again. "Active" in the panel should stop while you idle, and total "Time" shouldn't. Switch "Rates based on" and the per-hour numbers should change.
15. Rub an XP lamp on Woodcutting (if you have one): the session XP shouldn't change.
16. When a nest drops, the Nests row should show its kind. A clue nest should alert.
17. Turn on "In-game stats box": a small box should appear top left while a session is running.
18. Export CSV again and check the new columns at the end.

### Working notes
- Build and test: `./gradlew build`. Run the dev client: `./gradlew run`.
- Logging in with a Jagex account: launch RuneLite once from the Jagex Launcher with `--insecure-write-credentials` set in "RuneLite (configure)". The dev client then uses `~/.runelite/credentials.properties`. Never commit or share that file.
- Follow `AGENTS.md` (RuneLite's plugin guidelines): gameval constants, `Filepath` for file I/O, no reflection, no blocking I/O on the client thread, and no deprecated client calls (use `client.getTopLevelWorldView()`).
- Commits use the noreply address `25707160+snider967@users.noreply.github.com`, set in this repo's git config.
