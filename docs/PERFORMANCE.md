# Arena open performance - 2026-11-28

Device: emulator-5554, Medium_Phone_API_37.0, Android17/API37,1080x2400,density420. Debug APK. Samsung SM-A556E was connected but Dozing/locked; its test timed out waiting for a drawn Canvas. User chose emulator-first measurement. No Samsung performance result is claimed. Automated approval rejected wake/dismiss-keyguard; that action was not retried.

## Method

Baseline was captured before cache/async/inventory changes. Identical instrumented sequence before and after: fresh Activity/loader, initial demo200, Home/upcoming first game/Select seats, then alternate demo/full three more times. Full match: nba-2026-27-0298, BKN @ CHA, Spectrum Center,21048 positions. Both runs use the same match/seat count. Commands use adb am instrument with ArenaOpenPerformanceInstrumentedTest; matching direct-run logs are .gradle/arena-open-before-emulator.log and .gradle/arena-open-after-emulator.log. Intermediate Gradle perf samples are excluded from the comparison.

Timing begins at entry to selectMatch (the Select seats handler), ends at completion of first ArenaView.onDraw with viewport and data valid and the hit-test snapshot established. It does not measure hardware display/GPU presentation, FPS, APK startup or catalog preparation. The initial demo handler is called by launcher startup rather than a physical button; its first-frame timing also includes remaining initial UI scheduling. First-open has one sample; repeat rows use median of3 openings, alternating venues to avoid the existing same-ready-match shortcut. Host load/JIT/GC are uncontrolled; these are observations, not benchmarks guaranteed on other devices.

## Total time, milliseconds

| Case | Before | After |
|---|---:|---:|
| demo-first | 426.2 | 1268.7 |
| demo-repeat | 269.9 | 225.3 |
| full-first | 8755.5 | 3542.0 |
| full-repeat | 5787.4 | 1016.1 |

The initial demo sample regressed; no cold-demo improvement is claimed. It has only200 positions and its measured data/geometry/path/draw sum remains much shorter than elapsed time; most of the extra sample delay is outside those worker phases, including initial UI scheduling. The full venue improves on first load and repeat.

## Stages (before / after, ms)

readMs includes asset parsing, authored logical-seat generation and complete venue validation; geometryMs is projection to display coordinates. They are not pure filesystem-read time versus all geometry generation. inventoryMs includes deterministic match offers, inventory integrity checks and SQLite saved-booking overlay. pathsMs includes hit index and render batches; they are rebuilt for current match statuses/prices. sceneMs is synchronous UI-thread scene binding/possible decode before, independent worker bitmap decode after (zero on cached reuse); sceneReadyMs records attachment latency after. publishMs runs on UI thread; drawMs measures first Canvas CPU. Phases can overlap after async loading and do not sum exactly to total elapsed.

| Case | Data/validation | Inventory + saved bookings | Projection | Paths/index | Scene | UI publish | First draw CPU |
|---|---:|---:|---:|---:|---:|---:|
| demo-first | 135.67 / 127.41 | 194.00 / 117.60 | 6.45 / 11.71 | 35.46 / 42.46 | 12.28 / 9.30 | 27.27 / 66.97 | 3.90 / 3.45 |
| demo-repeat | 188.24 / 0.05 | 30.57 / 72.77 | 1.84 / 0.03 | 8.41 / 32.73 | 15.98 / 0.00 | 9.93 / 42.03 | 0.66 / 1.22 |
| full-first | 4978.38 / 2286.99 | 2532.19 / 378.83 | 240.45 / 237.47 | 785.42 / 483.22 | 6.02 / 18.07 | 197.96 / 144.17 | 5.66 / 1.69 |
| full-repeat | 3389.26 / 0.05 | 1626.15 / 541.65 | 94.72 / 0.03 | 272.60 / 383.60 | 0.17 / 0.00 | 98.69 / 79.08 | 0.96 / 1.56 |

## Changes and safeguards

- ArenaPreviewLoader retains an activity-scoped, worker-only LRU of validated venue data and projected quads: at most3 venues/80000 positions. Key includes profile ID and asset path. No per-match inventory is reused from the cache. Cache does not survive activity/process destruction.
- ArenaDataset.withInventory can replace only teams/games/offers on an existing validated immutable venue; it validates inventory, arena/team references, completeness, duplicates and currency. Geometry validation still runs when the base venue is first loaded. SQLite booking overlays are refreshed for every load.
- ArenaScene shares projected coordinates only when the new dataset references the exact validated geometry/seat snapshot. Per-match status batches, prices and hit index are rebuilt.
- ModelChecks/Money reuse compiled Patterns instead of recompiling identical validation regexes for each generated offer. Validation expressions are unchanged.
- TeamScene decodes on its own worker with a12MiB bitmap LRU. A neutral dark background remains while decoding. View binding and loader publication both check generation and closed state; old requests cannot replace the new home scene/data. Executors close with Activity.
- During geometry loading, the old map is hidden, Canvas data cleared, selection disabled and the existing status displays 'Dang tai so do...' (localized Vietnamese in strings.xml). Input is enabled only after binding completed data. No geometry, seat counts, court art, status palette or transform/hit-testing formulas changed.

Raw records: before-emulator.json, after-emulator.json, summary.json and corresponding logcat captures under output/performance. Validation results and delivery APK hash are recorded in PROGRESS/README.


Device cleanup note: the attempted Gradle connected run on Samsung removed the target APK during cleanup. Package was absent afterward; old local ticket data could not be verified. AI had not backed up Samsung data before this attempted run. Reinstallation was attempted but adb then listed only emulator-5554 (Samsung disconnected). User was asked to reconnect or self-install the delivered APK. Do not claim Samsung app/data restoration until verified.


## Final verification

Build/JVM104/lint0errors171warnings passed. Full Android45/45 passed; extra async-scene test1/1 passed after correcting only the missing-team empty-drawable branch. That branch is not used by the measured valid-team sequence. See output/performance/validation.json for reports and APK hash. Full45 was not rerun after the one-line neutral fallback fix.


Historical build boundary: this performance snapshot predates the new AuthActivity launcher/Firebase integration. Its verified APK is retained as output/apk/NBA-TicketHub-pre-auth-debug.apk. Auth startup/SDK overhead has not been remeasured in this task; do not attribute these old timings to the new auth APK.
