# Oopgeki — How the Game Works

A short tour of the engine's inner workings: how a JSON chart becomes falling
notes and bullets, how everything stays in sync with the music, and how the
pieces fit together. For the chart file format itself, see
[chart-format.md](chart-format.md).

## What the game is

Oopgeki is a 2D rhythm game built on libGDX. A JSON chart file describes notes
and bullets on a musical grid. Notes fall down four lanes and must be hit with
`D F J K` when they cross the hit line, while bullets rain from above and must
be dodged by moving the player with `S`/`L` (or the arrow keys). The song, the
notes, and the bullets all run off one shared clock, so they stay in sync.

Everything is driven by data: adding a song means dropping a JSON file in
`assets/charts/` and an audio file in `assets/audio/` — no Java changes.

```
chart JSON ──► ChartLibrary ──► Chart ──► ChartRuntime ──► Notes / Obstacles ──► render
   audio ───────────────────────────────────▲
                                            └────────── shared song clock ──────────┘
```

## Project layout

| Path | Purpose |
|---|---|
| `core/` | All game logic. No platform-specific code, so it runs headless in tests. |
| `core/src/main/java/.../chart/` | Chart loading, validation, and the spawn scheduler. |
| `core/src/main/java/.../commands/` | Command-pattern input handling. |
| `core/src/main/java/.../systems/` | `SoundManager` (music + SFX singleton). |
| `core/src/test/` | 49 JUnit tests covering the chart pipeline. |
| `lwjgl3/` | Thin desktop launcher; starts `core`'s `Main`. |
| `assets/` | `charts/*.json`, `audio/*.wav`, `assets.txt` manifest, SFX. |
| `docs/` | This file, chart format docs, and the JSON schema for editors. |

## The main loop

`Main` (in `core/.../frontend/Main.java`) extends libGDX's
`ApplicationAdapter`. `create()` runs once at launch; `render()` then runs
every frame. The game is a small state machine with three flags:
`waitingToStart`, `chartFinished`, and `gameOver`.

**Lifecycle:**

1. `create()` → init graphics/input, load sound effects, `loadChartLibrary()`,
   `prepareChart()`.
2. `prepareChart()` → clears entities, creates a fresh player and score,
   builds the `ChartRuntime`, resets the clock, and shows the
   *"Press ENTER to start"* prompt. No music plays yet.
3. `beginCountdown()` → fired by `ENTER`/`SPACE`. Starts a two-second silent
   **pre-roll**: the song clock starts two seconds before the chart start and
   gameplay runs normally, so notes fall into view before any audio.
4. `startPlayback()` → fired when the pre-roll ends. Starts the song at the
   chart's first beat, and from then on the audio position is the clock.

**Each `render()` frame, while playing (including the pre-roll):**

1. Poll input → produce movement `Command`s → execute them on the player.
2. Compute the current song time (see [Audio sync](#audio-sync)).
3. If not yet finished/game over:
   - `spawnChartEvents(songTime)` — release everything whose spawn time arrived.
   - `updateEntities(delta)` — move every entity by the frame delta.
   - `processNoteInput(songTime)` — judge lane key presses against falling notes.
   - `processBulletCollisions()` — damage the player on bullet contact.
   - `cleanupEntities(songTime)` — remove faded, missed, off-screen, and
     already-hit entities.
   - Check win/lose: HP at 0 → `finishGame()`; chart done → `finishChart()`.
4. Render: clear, draw lane guides, draw entities, draw the HUD.

`R` restarts at any point after a clear or game over: it calls `prepareChart()`
and immediately begins a fresh two-second pre-roll.

## The chart system

The pipeline has four stages:

**1. Discovery — `ChartLibrary.discover()`.**
Reads `assets.txt` and loads every `charts/*.json` entry (falling back to
scanning the `charts/` directory). Broken charts are not fatal: each one is
loaded inside a try/catch and its error is collected in `chartLibrary.errors`
for the HUD. Valid charts are sorted by title; the game currently auto-plays
`charts.first()`.

**2. Validation — `ChartLoader.load()`.**
Parses the JSON and enforces the schema: positive BPM, non-negative offset,
known lane names, non-negative beats and speeds, per-event `x` in range.
Failures throw `ChartException` with a list of human-readable problems.

**3. Model — `Chart`.**
Plain data: title, `audio` path, `bpm`, `offset`, default speeds/damage, plus
`notes` and `bullets` arrays. Its one piece of logic is the musical grid:

```
secondsOf(beat) = offset + beat × (60 / bpm)
```

`offset` is the audio time of beat 0 (the first downbeat). An offset of `0`
means the song starts exactly on beat 0; the silent pre-roll ensures the
notes for that beat are already falling when the audio begins.

**4. Scheduling — `ChartRuntime`.**
The chart stores when each event must *reach* its target (the hit line for
notes, the player row for bullets). Gameplay must spawn each event earlier, by
exactly the time it takes to travel there:

```
spawnTime = hitTime − (spawnY − targetY) / speed
```

`ChartRuntime` precomputes both times for every event, sorts them by **spawn
time** (not beat — a slow bullet may need to leave before a later-beat fast
one), then releases each event exactly once via `advance(songTime)`.
`isFinished(songTime)` becomes true after the last hit time plus a
0.75 s tail (`END_TAIL_SECONDS`).

Back in `Main`, each released `NoteEvent`/`BulletEvent` becomes a live entity.
Positions are derived from "how far away is the hit moment": a note's starting
`y` is `hitLineY + (hitTime − songTime) × noteSpeed`, clamped to the spawn
edge, so it arrives at the hit line precisely on beat regardless of frame
timing. Events whose hit moment already passed are skipped.

## Audio sync

`SoundManager` is a singleton owning all `Sound` and `Music` instances.

- After `ENTER`/`SPACE`, a two-second silent pre-roll runs on the fallback
  clock. The chart's `audio` file is loaded and started non-looping when the
  pre-roll reaches the chart start, so the first beat of the song coincides
  with beat 0.
- **The song is the clock.** While music plays, song time is
  `music.getPosition() - chart.offset` — a hardware-driven timeline that never
  drifts, no matter what the framerate does.
- If audio is missing, or the stream stalls/ends early, `Main` falls back to a
  delta-summed clock (`fallbackSongTime`) and shows a status warning, so the
  game stays playable silently.
- Chart completion, note misses, and bullet judgments all read this same clock.

## Entities

All on-screen objects extend `GameObject` (position, size, `update(delta)`,
`render(batch)`, `isOutOfBounds()`). Each entity class lazily creates one
shared 1×1 white pixel texture and tints it per entity at draw time, so there
are no image assets to manage.

- **`Notes`** — knows its `Lane` (and thus its column) and its exact
  `hitTimeSeconds`. Falls at `noteSpeed`; once judged it stops moving, recolors
  (yellow = Perfect, green = Good, cyan = OK) and fades out over 0.35 s. A note
  not hit within 0.18 s past its hit time is *missed* and removed — there is no
  penalty beyond losing the points.
- **`Obstacle`** (bullet) — falls at its own speed and carries `damage`
  (per-event override, else the chart default). `hitPlayer` is latched so a
  bullet can only damage once; it is removed right after contact.
- **`Player`** — a small white square at the bottom. `move(amount, delta)`
  applies direction × speed × delta, clamped to the screen. Holds HP; dead at
  0. Movement runs through commands, not `update()`.

## Input & the Command pattern

`InputHandler` splits input into two styles:

- **Movement → Command objects.** `handleInput()` polls `S`/`L` (plus arrows)
  every frame and returns a `MoveCommand` carrying the direction, which `Main`
  executes against the player. This is the classic Command pattern: input
  translation is decoupled from the action, and other commands can be added
  without touching gameplay code.
- **Lane keys → direct polling.** `isLaneKeyJustPressed(lane)` maps lane
  columns 0–3 to `D F J K`; `Main` calls it during judging.

Meta keys (`ENTER`/`SPACE` to start, `R` to restart) are handled directly in
`Main.render()` since they control game state, not the player.

## Scoring & win/lose

`ScoreService` owns the score and notifies `GameObserver` subscribers on
change (an Observer pattern hook, currently used for potential UI updates).

| Event | Effect |
|---|---|
| Note hit ≤ 60 ms early/late (Perfect) | +3 points |
| Note hit ≤ 120 ms (Good) | +2 points |
| Note hit ≤ 180 ms (OK) | +1 point |
| Note missed (> 180 ms) | 0 points, note is removed |
| Bullet contacts player | −1 point, HP −bullet damage |

Notes are judged by picking the closest un-scored note in the pressed lane
whose timing difference fits the 180 ms window. A bullet can hit only once.

- **GAME OVER** — HP reaches 0 (music stops, "Press R to restart").
- **CLEAR** — the chart runs past its last hit time plus the tail while the
  player survives.

## Rendering

Deliberately simple, in three layers each frame:

1. `ScreenUtils.clear` — dark background.
2. `ShapeRenderer` (line mode) — lane divider lines, the yellow hit line, and
   the hit-zone band around it.
3. `SpriteBatch` — every entity (tinted pixel quads), then `BitmapFont` text:
   the HUD (title/difficulty/BPM, score, HP, controls) and status messages
   (start prompt, audio warnings, CLEAR/GAME OVER).

## Testing

`core/src/test` holds 49 JUnit tests over the chart package: loading and
validation, the beat→seconds grid, timeline merging, and five
`ChartRuntimeTest` cases for the scheduler (spawn-time conversion, emit-once
behavior, spawn-order vs beat order, and the completion tail). Because `core`
has no platform code, chart logic is testable headless — no OpenGL needed.

Run everything with:

```bash
cd frontend_oopgeki
./gradlew core:test lwjgl3:classes   # tests + desktop build check
./gradlew lwjgl3:run                 # play the game
```
