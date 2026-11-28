# Offline NBA schedule snapshot

The supplied `nba-schedule.pdf` is the primary source: 23 pages, **AS OF AUGUST 13, 2026**, subject to change. `team-schedule.pdf` is the 30-team crosscheck; `2026-27-NBA-Regular-Season-Schedule-Team-Calendar.pdf` is the month-grid design reference. No claim is made that the PDF snapshot contains later NBA reschedules/results or that a remote URL was verified.

The importer reads **TEAM 1 at TEAM 2** as away/home. Three neutral-site `vs` rows were verified against the home/away markers in the team PDF. All 2,400 published team rows (80 per team, including ATL/BOS/LAL) agree on opponents, home/away, date and ET tip-off. There are **1,200 unique games**, **6 special-site games**, and two unassigned team slots per team (60 team slots, not 60 invented games). SHA-256 values and the explicit mapping of all 30 names to repo IDs are in `app/src/main/assets/schedules/nba-2026-27.json`.

Re-import from the three original PDFs:

```powershell
python -m pip install -r tools/requirements-schedule.txt
python tools/import-nba-schedule.py --source-dir "$env:USERPROFILE/Downloads"
```

Output is the Android JSON asset `app/src/main/assets/schedules/nba-2026-27.json`. The HTML preview and its JavaScript export were removed during submission cleanup on 2026-11-28. The importer fails on unparsed rows, unknown teams, duplicate IDs/matchups or disagreement with any team page. It is intentionally validated against this release's 1,200 known games; a later release with new Cup pairings needs importer/count review. IDs are `nba-2026-27-<source GAME number>`, independent of date/time, locale and import time. Re-importing these PDFs retains every ID. The import timestamp may change.

ET is interpreted using **America/New_York**, with DST, converted to UTC ISO timestamps, then displayed/grouped/filtered using **Asia/Ho_Chi_Minh** regardless of device/browser zone. Example: Philadelphia @ New York, October 20 at 7:00 PM ET → `2026-10-20T23:00:00Z` → **06:00 October 21 in Vietnam**. Atlanta @ Boston, November 27 at 8:00 PM ET → **08:00 November 28 in Vietnam** (standard time).

The source has no TBD tip-off among its 1,200 published rows; importer/model support null tip-off without inventing a UTC timestamp. NBA Cup unassigned slots are separate metadata with no made-up opponent/date/time. Source notes list knockout rounds December 4/5/8/9/11 ET and regular-season assignments December 6/7/10 ET. Without times they cannot be assigned to exact Vietnam dates; UI shows a notice rather than misleading dated game cards.

Source venue markers: A = Moody Center, Austin (three games); B = Arena CDMX, Mexico City; D = Accor Arena, Paris; E = Co-op Live, Manchester. These games remain visible with **Chưa có sơ đồ ghế** and disabled booking. The app does not substitute a home arena's geometry for a special venue. Ordinary arenas use the existing simulated seat maps, court decor/logo/seat palette, perspective and home-team scene. **Lịch NBA · Vé mô phỏng** distinguishes the schedule snapshot from simulated prices/availability/booking.

The `rubric-demo-200` assessment map remains a separate, date-independent authored fixture, accessible from Account after signing in or choosing Continue offline. Local booking storage and existing `sample-*` order snapshots are retained. Real games use a new ID namespace, so seat inventory cannot collide with old samples or the assessment demo. Existing orders keep their saved time/venue/price snapshot; importing a schedule never rewrites them.

Month view is Sunday-first, seven columns, with previous/next month and selected-day cards below. With a team filter, a single-game day shows opponent code, Vietnam time and `@` for away. Other multi-game days show counts. Empty days remain selectable; past games can be inspected from a selected date but cannot be booked. All 7d, team and Home only filters remain available.

Validation:

```powershell
./gradlew.bat assembleDebug testDebugUnitTest lintDebug --no-configuration-cache
# Only with a test device/emulator:
./gradlew.bat connectedDebugAndroidTest --no-configuration-cache
```

Old interaction/inventory instrumentation tests retain authored deterministic scenarios using `LegacyScheduleRule`; their behavioral assertions are preserved. `RealScheduleInstrumentedTest` runs without that fixture override and checks the actual schedule/calendar/venue routing. JVM schedule tests also read the actual shipped JSON. Host checks are not substitutes for Android runtime or browser visual inspection. See PROGRESS for the final executed results and limitations.
