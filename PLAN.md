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

## 7. Status and handoff (updated 2026-11-27)

**Done**
- **Phase 0 (environment):** Git, JDK 11 (Temurin), GitHub CLI and IntelliJ are installed. The project is built from `runelite/example-plugin` and renamed. The plugin loads in the dev client.
- **Phase 1 (core tracking):** tested in game and working.
  - `data/TreeType`: 17 tree types, each with its log item ID and in-game tree names.
  - `data/WoodcuttingAnimations`: the same chopping animation set as RuneLite's core Woodcutting plugin, felling axes included.
  - `tracking/ChopStateTracker`: chopping state from the animation, with a 3-tick grace period between swings.
  - `tracking/InventoryLogDiff` and `tracking/LogAttribution`: logs are counted from inventory gains. A Woodcutting XP drop while chopping with no new inventory log counts one log of the last tree clicked "Chop down"/"Cut". This covers an open log basket (which plugins can't read) and infernal axe burns.
  - `tracking/SessionTracker`, `WoodcuttingSession`, `Rates`: session totals, per-hour rates and time to level. A session starts on the first activity and ends on logout (a login screen during a world hop is ignored) or `::cwreset`.
  - Debug chat lines prefixed `[CW]` (config "Debug chat messages", default on), plus the `::cwstats` and `::cwreset` chat commands.
  - 21 unit tests in `src/test/java/.../tracking`.

**Verified in game:** log counts per tree, log basket logs, XP, `::cwstats`, withdrawn logs not counted, logout ends the session, a World Switcher hop keeps it.

**Not verified yet:** `::cwreset`, nest counting, infernal axe burns, Forestry double logs.

**Known limitations**
- Session time includes idle time, so rates don't pause.
- Any Woodcutting XP counts toward the session, including lamps.

**Next: Phase 2 (sidebar panel)**
1. `ui/WoodcuttingPanel` with a `NavigationButton`. Live totals, rates, GP/hr (setting: GE / high alch / hidden), and per-tree rows.
2. A goals model and editor for every goal type (level, XP, logs total or per type, time, GP, nests), session or lifetime, with progress bars and ETAs.
3. `persistence/SessionHistoryStore`: JSON lines per account through RuneLite's `Filepath` utility (`internalName = "comprehensivewoodcutting"`), using the injected `Gson`. Save on logout and reset, keep a running lifetime summary, page through history, and export CSV with `Filepath.Chooser`.
4. Once the panel shows the same information, remove or tone down the `[CW]` debug chat lines.

**Working notes**
- Build and test: `./gradlew build`. Run the dev client: `./gradlew run`.
- Logging in with a Jagex account: launch RuneLite once from the Jagex Launcher with `--insecure-write-credentials` set in "RuneLite (configure)". That writes `~/.runelite/credentials.properties`, which the dev client then uses. Never commit or share that file.
- Follow `AGENTS.md` (RuneLite's plugin guidelines). In particular: use gameval constants, use `Filepath` for file I/O, no reflection, and no blocking I/O on the client thread.
- Commits use the noreply address `25707160+snider967@users.noreply.github.com`, set in this repo's git config.
