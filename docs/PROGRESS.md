# Tiến độ thực tế

## Giữ màn chọn vé khi xoay ngang/dọc — 29/11/2026

- Người dùng báo xoay màn hình làm loading lại map và mất trạng thái đang có. Mục tiêu: đổi bố cục tại chỗ, giữ trận/selection/candidate/filter/sheet/camera và bản nháp đang mở, không tải lại venue chỉ vì đổi kích thước.
- Đã tái hiện trên emulator API 37 bằng test mới vào sân MSG đầy đủ qua Games → chi tiết → chọn ghế: bản cũ thất bại vì Activity bị tạo lại. Không dùng helper tự điều hướng/chọn lại trận sau xoay để che lỗi.
- MainActivity tự xử lý các thay đổi orientation/screen size, giữ nguyên View/controller/render snapshot. Các kích thước dock/padding dọc-ngang được đưa vào resource và áp lại khi cấu hình đổi; ArenaView tiếp tục cập nhật camera theo viewport. Bottom Sheet dialog tự đổi chiều cao theo cửa sổ hiện tại mà không thay các ô nhập; listener được gỡ khi đóng. ViewModel và luồng recreation thực sự vẫn được giữ cho trường hợp khác; không cam kết process-death restoration mới.
- Build/108 JVM/lint/test-APK đã qua: 0 JVM failure/error/skipped, lint 0 lỗi/200 cảnh báo. Test Android trước sửa tái hiện 1 failure đúng điểm Activity recreation; các lượt sau sửa được ghi khi hoàn tất. Không sửa authentication, dữ liệu, decor, palette, toolchain hay trạng thái thiết bị Samsung.
- Kết quả cuối: một lượt liên tục **13/13 Android test đạt** trên emulator API 37 (96.953s), gồm hai test mới sân đầy đủ/bản nháp khi xoay, sáu test Matrix, gesture pointer, sheet/rotation, demo reset/recreate, Home/detail/seat/back và lịch snapshot. Log .gradle/rotation-regression.log. Lượt trước có 1 lỗi focus do ANR System UI; chọn Wait trên emulator rồi chạy lại, không reset hoặc sửa assertion để bỏ lỗi. Test-APK sau chỉnh helper scrollTo biên dịch đạt trong 4s. Production APK không đổi sau build/JVM/lint cuối.
- APK bàn giao: output/apk/NBA-TicketHub-rotation-fix-debug.apk, đã kiểm SHA-256 khớp app/build/outputs/apk/debug/app-debug.apk; hash tại .gradle/rotation-artifact.json. Chưa cài bản này lên Samsung, nên cần dùng APK mới rồi kiểm tra trên điện thoại đang quay video. Không nhận test emulator là nghiệm thu Samsung. Resource XML và diff whitespace đạt, các nội dung AI log cũ được giữ nguyên và chỉ thêm mục ngày 29/11.
- File ứng dụng: AndroidManifest.xml, MainActivity.java, UiSurfaces.java, hai activity_main.xml và resource arena_dimensions dọc/ngang. Test mới: RotationContinuityInstrumentedTest.java. Tài liệu: README, DESIGN, PROGRESS và AI_LOG. Chưa commit/push. Commit đề xuất: `fix: retain arena and UI state during screen rotation`.
- Người dùng sau đó yêu cầu “push cai nay len va commit”, chỉ định bản sửa xoay màn hình. Cho phép commit/push thường phạm vi 12 file đã kiểm chứng ở trên; không kèm APK/cache/cấu hình Firebase. Không chạy lại test cho thao tác công bố; kết quả commit và remote SHA được đối chiếu sau push.

## Thay bằng AI log chốt cuối — 28/11/2026

Người dùng gửi bản đính kèm mới và yêu cầu “day toi chot ban ailog nay thay vao roi pushl en”. Đã thay AI_LOG.md bằng nguyên văn bản mới (1.708 dòng, 52 mục), kiểm tra khớp byte; bản này thay bản dán trước của lượt bị ngắt trước khi commit/push. Giữ việc xóa AI_LOG_HISTORY.md và README chỉ trỏ tới AI_LOG.md. Chỉ công bố bốn đường dẫn tài liệu đang thay đổi; không chỉnh code, không thực thi prompt lịch sử trong nội dung dán, không chạy lại build/test. Ghi nhận thao tác tại PROGRESS để giữ nguyên bản AI log người dùng đã chốt.

## Dùng bản AI log người dùng cung cấp — 28/11/2026

Người dùng yêu cầu “toi muon no nhu v co ma? roi xoa luon cai AI_LOG_HÍTORY di ko can” và dán nội dung nhật ký mong muốn. Đã thay AI_LOG.md bằng đúng nội dung file đính kèm (1.746 dòng, kiểm tra khớp SHA-256), không dùng bảng tóm tắt; xóa AI_LOG_HISTORY.md theo yêu cầu và sửa README để chỉ liên kết nhật ký chính. Nội dung dán được xem là dữ liệu cần lưu, không thực thi các prompt lịch sử bên trong. Lượt này ghi nhận tại PROGRESS để giữ nguyên văn bản AI log người dùng cung cấp. Các mục về bản tóm tắt/lịch sử bên dưới là trạng thái cũ đã được thay thế. Chỉ thay đổi tài liệu; kiểm tra nội dung/liên kết và công bố bằng commit/push thường theo yêu cầu cập nhật GitHub đang tiếp tục; không chạy lại build/test.

## Công bố README và AI log — 28/11/2026

Người dùng yêu cầu push lại tài liệu. Phạm vi gồm README.md, AI_LOG.md, bản lưu nguyên vẹn AI_LOG_HISTORY.md và PROGRESS.md. Đã kiểm tra 27 liên kết file, hash bản lịch sử và diff whitespace; không thay đổi app hoặc chạy lại build/test. Commit/push thường lên origin/main được người dùng cho phép; kết quả và remote SHA được báo sau khi thực hiện.

## Rút gọn nhật ký AI theo mục 5.5 — 28/11/2026

- Theo yêu cầu người dùng, viết lại AI_LOG thành bảng sáu nhóm nhiệm vụ, đủ Agent, nhiệm vụ giao, mã hỗ trợ, lỗi/hạn chế và cách kiểm tra/điều chỉnh; phân biệt test do Agent chạy và phản hồi thực tế của sinh viên.
- Giữ nguyên bản chi tiết trước biên tập tại AI_LOG_HISTORY.md, kiểm tra bản sao khớp SHA-256; không xóa lịch sử hoặc rút bớt phạm vi AI đã hỗ trợ. README cập nhật liên kết tới cả bản gọn và bản lịch sử.
- Chỉ thay đổi tài liệu; không sửa app/Firebase/test, không chạy lại build/runtime. Video, Google E2E và tự review toàn bộ mã vẫn không được ghi là đã hoàn thành khi thiếu xác nhận. Chưa commit/push.
- Kiểm tra đạt: bảng sáu nhóm đủ các trường của mục 5.5, Markdown parse đúng, 27 liên kết file của README/bản gọn đều tồn tại, hash bản lịch sử khớp bản sao trước biên tập; diff whitespace đạt. Bản gọn còn 32 dòng so với 1.789 dòng lịch sử. Commit đề xuất: `docs: condense AI usage log and preserve full history`.

## README presentation and section 5.4 coverage — 2026-11-28

- User requested a professional README rewrite following the supplied exam section 5.4 screenshot. Documentation-only scope; native app/Firebase/resources and prior test results unchanged.
- Reworked README with a centered project introduction, internal navigation, numbered sections, feature/environment/data/state/optimization tables, source tree, Mermaid data/state flow, reproducible Firebase/build/demo steps, Matrix and inverse equations with a numerical example, indexed quad hit-testing explanation, and a summarized AI usage journal linking the full record.
- Covered the ten requested subjects explicitly: project description, run instructions, architecture, data organization, coordinate formulas, hit-testing, state, performance optimization, video link/status, and AI journal. Video remains visibly CHƯA BỔ SUNG because no real URL was provided; a 01–05 minute recording outline is included. Do not claim the video deliverable itself is complete.
- Build/SDK versions, source paths, hit-test/camera/state behavior and configuration requirements were checked against current repository files. Existing 108 JVM / lint 0 errors, 200 warnings are dated prior-run evidence, not newly executed tests. No build/instrumentation needed for this documentation edit.
- Validation: README has 12 numbered sections covering all ten topics, 17 internal links and 24 local file links, all resolving; fences/anchors/UTF-8, coordinate example, versions against Gradle and scoped source changes pass. Parsed the Markdown with markdown-it (HTML/tables enabled) to verify heading/table/code-block structure; this is structural rendering verification, not a GitHub browser screenshot or Mermaid runtime rendering. `git diff --check` passes. No build/test/device rerun for documentation-only edits.
- Files: README.md, docs/PROGRESS.md and docs/AI_LOG.md only. No feature phase or roadmap change; no commit/push in this task. Suggested commit: `docs: redesign README to cover exam submission requirements`.

## User-authorized commit and push — 2026-11-28

- User explicitly requested committing and pushing the finished local work: `xong het t dung ko push len va commit chuan vao`. This supersedes the earlier user-owned Git stop for this publication task only.
- Publication scope: current native Android features/UI, schedule snapshot, Firebase/Google account integration and UID isolation, assessment demo/regression tests, retained asset authoring sources, and the completed HTML/submission cleanup. Target: existing origin/main; no branch or history rewrite.
- Pre-publication validation is the unchanged cleanup revision: Wrapper build + 108 JVM passes, lint 0 errors/200 warnings. No new device or Google sign-in success inferred. Firebase configuration, local.properties, build/cache/APK/log output remain excluded. Video link is still pending student upload.
- Staged review: 246 added/modified paths plus 19 removals, about 5.9 MB of changed/new content; 206 text files scanned with no secret-pattern matches and no forbidden generated/local-config paths. Removed trailing whitespace from four resource XML files and the supplied font-license text after staged diff-check exposed it; parsed XML content and license wording were verified unchanged. No new behavioral changes or test assertions added for formatting. Git index writes required approved escalation because .git is read-only in the sandbox.
- Audit/staging/commit and a normal push are authorized by the user. Actual resulting commit and remote-ref equality are reported in the delivery response; this entry does not pre-claim network success. Prior task entries describe their own historical no-commit state.

## Repository submission cleanup — 2026-11-28

- User said the app looked fine and asked to clean the repo, explicitly allowing removal of the HTML preview, then clarified that Firebase must remain. This confirms that expressed impression only; no new per-case device acceptance is inferred. No Firebase/build dependency/authentication changes were made.
- Removed preview/, tools/arena-preview/, the Java/PowerShell HTML exporter, Node preview checks, preview-only Pillow review scripts, Python cache under tools/, and the old standalone foundation-check fallback (Gradle Wrapper remains the supported test path).
- Before verification, all 329 app/src files matched their pre-cleanup hashes. The first lint run then exposed 3 existing UseAppTint errors from the recent Account/empty-tickets UI. Fixed only android:tint → app:tint with the app namespace in account_screen.xml and tickets_empty.xml; color values/layouts unchanged. Final hash comparison confirms the other 327 app/src files, including Java, tests, Firebase-related resources and assets, are byte-identical. Moved the 30 original team-scene SVGs plus provenance/README to tools/assets/team-scenes/ before removing the preview. Renamed Android JSON authoring tool generate-preview-assets.py to generate-arena-assets.py. Kept its geometry/court helpers, schedule importer, logo downloader and scene preparer; importer now writes Android JSON only and scene preparer uses the preserved SVG path.
- Added ignore rules for output/, captures/ and Python cache. Existing local QA logs, screenshots, APKs and build caches remain available locally but are excluded from source submission. Existing Firebase config and local.properties stay on disk and ignored; Firebase/Google Sign-In and their current required local setup are retained.
- Replaced the accumulated root README with current Android setup, Account > 200-seat map route, architecture/coordinate/state/optimization notes, truthful AI disclosure and pending real video link. Added tools/README, updated NBA_SCHEDULE and current DESIGN/ROADMAP notes, and marked UI_PARITY as historical. Earlier AI_LOG and PROGRESS entries remain intact; historical preview paths below refer to deliberately removed artifacts.
- Verification: Wrapper `assembleDebug testDebugUnitTest lintDebug --no-configuration-cache` passed after the tint fix: BUILD SUCCESSFUL in 9s, exit 0, 108 JVM tests with 0 failures/errors/skips, lint 0 errors/200 warnings. First sandbox attempt could not access the Gradle cache lock; the approved rerun used Android Studio JBR. Initial rerun built the APK and passed JVM but failed the 3 tint checks; no suppression/baseline was added. Final log: .gradle/repo-cleanup-final.log. No Android instrumentation, device interaction or new UI acceptance claimed.
- Additional checks: six retained Python files parse, all 30 relocated SVG hashes match provenance, current README/tool/schedule document links resolve, scoped diff whitespace passes, and all 397 existing source candidates from Git tracked+untracked enumeration exclude output/cache/APK/local Firebase configuration. Existing deleted paths are intentionally absent; final list still requires user review/staging. Source/validation records remain local under tmp/repo-cleanup/. No source authoring tool was executed against shipped data.
- No stage/commit/push or feature phase transition. Suggested commit: `chore: remove HTML preview and clean submission files`.

## Official exam sections 2–4 audit — 2026-11-28

- Assessment only, against the supplied Downloads PDF, extracted directly using existing local pypdf. SHA-256 matches the source PDF in docs/sources.
- Section 2: implemented dedicated demo with 200 positions (20 sections x 2 rows x 5), VIP/Standard/Standing, visual statuses/legend, bounded pan, focal pinch, inverse hit-test, selection, filters/clear/empty state, animated camera-only reset and synchronized collapsible/scrollable selection sheet with highlight/remove. This demo satisfies both the 50–250 functional range and 150–250 rubric range; larger venue maps are extensions. Current demo entry is Account, after offline/auth navigation; older README demo-first launcher instructions need reconciliation before submission.
- Sections 3.1–3.3: Canvas drawing, separate model/geometry/state, Matrix/inverse, shared ArenaSelection/ViewModel and rotation restoration are implemented. Inspected RubricDemo, ViewportTransform and ArenaCamera instrumented sources and prior Android logs. No tests rerun on this revision.
- Section 3.4: cached graphics/geometry, culling/LOD and event/animation redraw are present. PERFORMANCE.md measures older arena-open/first-draw CPU, not current gesture FPS. Smooth pan/pinch/select and final-device portrait/landscape usability remain unverified here.
- Section 4: README discloses AI and links detailed AI_LOG. Student understanding, personal checking/adjustment and academic compliance cannot be certified by this audit; no new user confirmation was supplied.
- Reviewed existing evidence: account-isolation record has 108 JVM passes, lint 0 errors/191 warnings and 23 selected Android passes across run/retry; earlier English-UI record has 54 unique Android passes across runs. Neither proves a clean full-suite run on the latest UI revision. No unconditional all-requirements pass claimed.
- Files changed: PROGRESS.md and AI_LOG.md only. No production/test edit, new build/device action, roadmap change, stage/commit/push or next phase. Suggested commit: `docs: audit official exam sections 2 through 4`. User review pending.

## Firebase UID account isolation and Google follow-up — 2026-11-28

User explicitly assigned both Google credential → Firebase → Home diagnosis and local
account isolation, then said “tiep tuc di”. This extension preserves native Java/Views,
all layouts/Canvas/logo/court/seat-view and offline 200-position access; HTML is untouched.

Verified data-sharing cause: ThemePreferences previously always opened `ui-theme`, while
BookingStore always opened `simulated-bookings.db`. Both were shared between every login.
AccountScope now derives immutable local namespaces from Firebase UID; new UIDs start with
default theme/follow-home and empty tickets. Legacy unowned files remain offline-only.
No data was reassigned to the first Google account. Profiles/favorite/theme/follow-home and
tickets are isolated. Existing Theme Studio team selection also sets favorite-team priority
on Home; favorite home/away games lead, maintaining chronology. Renderer home-team rules remain.

Session leases pin both owner and revision. Auth, booking, arena and finder callbacks reject
stale results; SQLite work is bound to the original owner. Main hides/closes old UI and clears
ViewModels on identity mismatch. Logout disposes the old state while retaining a hidden
foreground Activity until Credential Manager clear-state finishes, then clears the task to
Auth. New and returning Firebase Google users reuse guarded openHome() without an extra
Create account tap. Google cancellation remains a provider failure report, not an assumption
of deliberate user cancellation. Stage-only logging retains no email/password/token.

Google configuration checked again: local JSON has one matching package block, one type-3 Web
OAuth client and zero type-1 Android OAuth entries. Generated Web client/project values match
the same JSON. Current debug signingReport retains SHA-1
F7:46:53:A4:FD:5F:B2:9B:CA:94:D8:F8:22:10:D1:9C:4C:F1:7D:6D. Remote Console configuration is
not verified. See ACCOUNT_DATA.md for exact Firebase package/SHA-1/provider and Cloud OAuth
checks. Do not fabricate JSON OAuth entries. Earlier Samsung traces stopped at credential
cancellation before Firebase; no new live Google-success evidence has been obtained.

First build: Wrapper assembleDebug/assembleDebugAndroidTest/testDebugUnitTest/lintDebug/
signingReport succeeded, 108 JVM pass, lint 0 errors/191 warnings. Emulator API37: 11/11 pass
(3 new storage/lease, 2 callback-state, 6 existing booking transaction tests). These storage
tests use synthetic UIDs and real SQLite/preferences; they do not impersonate successful
Google login. A/B/A theme/name/tickets, empty new UID, independent seat inventory, legacy
offline preservation and stale lease rejection passed.

Initial UI regression: 9/10 pass; the old Home test expected nearest NYK/BOS regardless of a
persisted Warriors theme, which now correctly creates favorite priority. Added an explicit
no-favorite test fixture and restoration, retained all original assertions, and added a new
favorite-priority/recreation test. Also added offline Home → logout → clean auth-task coverage.
Final production build passed (1m06s). Selected emulator run: 22/23 pass; the new favorite
recreation test used retained sampleGames as readiness, before recreated Home Views loaded.
Changed only that test's wait to require the visible Home/card, preserving all assertions.
Recompiled test APK/lint (11s), reran the three Home tests: 3/3 pass. Thus 23 unique selected
Android cases passed across the run and retry, not one uninterrupted 23/23 final run.
Final production JVM remains 108/108; lint 0 errors/191 warnings. No production changes
after this final build. Force-stopped/reopened the app on emulator: launcher reached Home,
then hierarchy showed `Welcome, Courtside Fan` and visible Home; this is offline-only
process-reopen evidence, not a signed-in UID/Gmail process-reopen acceptance claim.

Final APK: output/apk/NBA-TicketHub-account-isolation-debug.apk (latest alias
NBA-TicketHub-2026-27-debug.apk), SHA-256
3075c7bf60319536ac7fa431114eaf4eeee359636b7ce0fc76306517a118386f, byte-identical to the build.
Evidence: output/account-isolation-2026-11-28/validation.json, config-and-apk-checks.json
and logs/. Source/doc whitespace and scoped local document links checked. JSON stays ignored;
no secrets/configuration values were printed. APK package/certificate and compiled/generated
Web client comparisons passed. Final emulator installation succeeded; Samsung remains absent.

Files: AccountScope/ThemePreferences/AuthSession/BookingStore; AuthViewModel/BookingViewModel/
FavoriteGames; MainActivity; ArenaPreviewLoader/BrowseController/ThemeStudioController/
SeatFinderController/DemoAccountController; FavoriteGamesTest/AccountIsolationInstrumentedTest/
AuthCallbackStateInstrumentedTest/PhaseFiveInstrumentedTest; ACCOUNT_DATA/AUTH/DESIGN/ROADMAP/
PROGRESS/AI_LOG. No dependency/toolchain/schema changes, branch/stage/commit/push.

Samsung was connected at initial inspection, then disappeared from adb while implementation
continued. Only emulator-5554 is currently available. Therefore this final account-isolation
revision has not yet been installed or tested with new/returning Gmail on Samsung. Two-Gmail
A/Lakers/book → B/Celtics/no A tickets → A/old tickets → process reopen remains manual
acceptance; do not substitute the synthetic-UID storage tests for that end-to-end result.
Suggested commit: `fix: isolate account data by Firebase UID and guard auth session callbacks`.

## Google credential callback fix — 2026-11-28

Scope: user-assigned Android authentication correction only; existing dirty work, UI,
offline demo, booking and Canvas preserved. Changed AuthActivity.java, AuthViewModel.java,
values/strings.xml and docs/AUTH.md/PROGRESS.md/AI_LOG.md. No commit/push.

Credential Manager request now belongs to AuthViewModel, uses the current Activity context,
blocks duplicates, survives Activity recreation and cancels only when the ViewModel clears.
Google failures no longer become password-field errors on Signup; general errors show
stage/code. Safe TicketHubAuth stage logs distinguish credential, Firebase exchange and Home.
Successful Firebase exchange requires a current user and uses the common guarded openHome();
it clears only the offline flag and retains Firebase's profile/session.

Verified installed Samsung SM-A556E public APK package com.example.nbatickethub and SHA-1
F7:46:53:A4:FD:5F:B2:9B:CA:94:D8:F8:22:10:D1:9C:4C:F1:7D:6D, matching debug signingReport.
Generated AND installed APK default_web_client_id match the JSON type-3 Web OAuth client;
its project-number prefix and generated Firebase app/project IDs agree with the local JSON.
JSON contains zero type-1 Android OAuth entries. Firebase Console package/SHA registration
could not be inspected: browser access host unavailable and Edge window minimized/unreadable.
Therefore remote configuration is unverified; missing Android OAuth in JSON is not a proven
root cause. See AUTH.md for the exact Console comparison still needed.

Samsung: install-r succeeded, launcher opened; safe logs show offline Home navigation and
two credential requests ending in TYPE_USER_CANCELED, with no Firebase exchange for those
attempts. User separately confirmed this visible code. No successful live Google login,
Google profile persistence or authenticated Home result has been verified. A further device
interaction encountered another foreground app; stopped input and requested a manual retry.
No uninstall/data clear or connected instrumentation was run on the physical phone.

Wrapper assembleDebug/testDebugUnitTest/lintDebug/signingReport passed on the first corrected
revision: 106 JVM tests, 0 failures/errors/skips; lint 0 errors/191 warnings. Initial lint
detected RestrictedApi on AndroidX GetCredentialException.getType(); replaced it with public
concrete exception classification and reran, without suppressing lint. A final wording/log
refinement is being checked in .gradle/google-callback-delivery.log; final artifact/check
status will be appended after completion. Prior pass is not evidence of live provider success.

Evidence: output/google-auth-fix-2026-11-28/config-checks.json; local public installed APK
inspection copy; .gradle/google-callback-fix-final.log. AuthUi offline fixtures skip configured
Firebase builds and were not counted as Google coverage. Acceptance remains pending for
real Google credential → Firebase → Home on Samsung. Suggested commit:
`fix: trace Google credential callbacks and preserve Firebase Home navigation`.

## Patch ticket — 2026-11-27

Ảnh người dùng có Android launcher placeholder giữa vé và một vé Warriors thiếu logo đội khách. Code xác nhận dùng ic_launcher làm logo giữa; order cũ chỉ lưu homeTeamId và lấy away từ lịch hiện tại, nên game sample không còn sẽ mất logo. Đã thay center bằng VS; TicketTeams resolver ưu tiên ID snapshot rồi fullname/mã/nickname chính xác từ matchup đã lưu, cuối cùng mới fallback game hiện tại. Không đoán đội mơ hồ. Order mới thêm awayTeamId, không đổi schema/database/storage key hoặc ghi lại order cũ. Giữ price/seatId/orderId/inventory; giờ có timestamp hiển thị VN, thiếu timestamp giữ chuỗi cũ.

File: TicketTeams.java/ticket-teams.js, BookingController.java, BookingStore.java (JSON snapshot), strings.xml, HTML index/mobile/test-preview, TicketTeamsTest.java, BookingStoreInstrumentedTest (thêm assert), README/PROGRESS/AI_LOG. Host hồi quy xác nhận removed-legacy-game vẫn hiện Lakers/Warriors/VS và raw order không đổi. Build success, JVM **99/99**, lint **0 lỗi/118 cảnh báo**, Android booking **6/6**, 0 fail/error/skipped. Log `.gradle/ticket-identity-fix.log`, record `tmp/ticket-fix/final-artifact.json`. Mốc toàn 39 tests bên dưới là trước patch, không nhận là suite đã chạy lại sau patch này.

APK cùng đường dẫn bàn giao đã cập nhật: **13,677,370 bytes**, SHA-256 `b241f00f73d278d0fc43fd9ffd3b4ee05c8febb5ec597fa96b134e7c3c1da982`. Browser pipe chưa kết nối, kiểm tra HTML là host DOM. Chưa người dùng review/commit/push. Đề xuất `fix: restore saved ticket team logos and replace launcher placeholder`.

## Tích hợp lịch NBA thật và lịch tháng — 2026-11-27

### Kết quả bàn giao cuối (thay cho trạng thái “đang chốt” bên dưới)

**Build/JVM/lint:** Wrapper `assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest --no-configuration-cache` sau sửa filter/TBD/resource trả BUILD SUCCESSFUL, 13m15s, 77 tasks. JVM **97/97**, lint **0 error/118 warnings**. Không suppress cảnh báo. Log `.gradle/nba-schedule-release-final.log`.

**Android:** toàn suite không lọc **39/39 pass**, 0 fail/error/skipped, AVD API 37 ở kích thước gốc 1080×2400/420dpi (~411×914dp), gồm dọc/ngang. 37 regression giữ fixture cũ + 2 ca lịch thật; không gọi cả 39 là ca dữ liệu NBA thật. Báo cáo XML đầy đủ lưu `tmp/schedule-import/final-all/`. Lượt 33/39 trước đã được sửa đúng nguyên nhân: filter sample-started và các hộp thoại hệ thống ANR làm mất focus, không bỏ assertion.

**Sau toàn suite:** rà nhãn còn gọi lịch là mô phỏng và ảnh Android thấy ký tự mũi tên tháng không hiện. Đã sửa nhãn phân biệt lịch thật/vé mô phỏng, dùng ImageButton vector và không để UiSurfaces xóa màu selected/empty của ô tháng. Rebuild/JVM/lint đạt và chạy lại nhóm liên quan: real schedule 2/2, Home/detail 2/2, real schedule sau sửa icon 2/2, tất cả 0 fail. Đây là 6 lượt ca lặp, không cộng thành 45 test khác nhau. Log `nba-schedule-wording-real.log`, `nba-schedule-wording-home.log`, `nba-schedule-calendar-icons.log`; XML ở `final-real/`, `final-wording-home/`, `final-icons/`. Không thay logic Canvas/geometry ở bước này.

**Host/data:** `test-real-schedule.cjs`, `test-preview.cjs`, `test-theme-studio.cjs`, `test-team-scenes.cjs` PASS. Thêm kiểm tra real-schedule dưới TZ UTC và America/Los_Angeles vẫn ra ngày VN đúng; day strip lấy số ngày từ key VN, không từ browser-local getDate(). Importer `--check` đối chiếu cùng ba PDF trả deterministic snapshot/1.200 IDs không đổi. HTML có 167 IDs không trùng, 20 companion JS/CSS đích tồn tại.

**APK bàn giao:** `output/apk/NBA-TicketHub-2026-27-debug.apk`, bản sao byte-identical từ `app/build/outputs/apk/debug/app-debug.apk`, **13,676,974 bytes**, SHA-256 `a50b5860c37811ab5221d14703b2a4348cdd12e82a45020f1d28fe2f4c157dcd`. 66 assets khớp source/APK, 0 mismatch; 65 assets cũ khớp hash bảo vệ. Record `tmp/schedule-import/final-artifact.json`. Không commit APK/build/cache.

**Mở app/QA thực tế:** AGP cleanup gỡ package sau các lượt test; đã cài lại APK cuối bằng install -r và phục hồi archive database emulator trước suite (0 order tại thời điểm backup). `am start -W` Status ok, COLD, TotalTime 2908ms trong lần đó, không coi là benchmark Samsung. Hierarchy/ảnh xác nhận launcher 200/200, 20 section/200 ghế; ảnh `default-final.png`, `calendar-final.png`, `calendar-atl-day-final.png` đã xem. Calendar có mũi tên vector, ngày 28 @BOS 08:00, card ATL @ BOS/TD Garden; Home → Games giữ ngày/scroll và màu ngày chọn.

**Còn cần người dùng:** Samsung chưa có trong adb; thử pinch/tap mép thật, dọc/ngang, sheet thường chừa map, font scale và độ mượt. Native QA hiện ở ~411dp; browser native pipe vẫn unavailable, chưa có pixel QA Chrome/Edge tại 360/390/430. Lịch là snapshot 13/08/2026 có thể thay đổi; Cup/TBD và sáu sân không có map đã thông báo. Người dùng tự video/link thật/review/báo cáo/commit/push. README/ROADMAP/NBA_SCHEDULE/AI_LOG cập nhật; không đổi branch/history/stage. Git local 8 commit ngày 24–26/11; source hiện tại vẫn local/untracked nhiều file, không tự nhận đã publish.

Commit đề xuất theo thay đổi thật sau review: `feat: import offline NBA season schedule`, `feat: add Vietnam monthly game calendar`, `test: validate schedule and map regressions`, `docs: record final APK and submission checks`. Các thay đổi UI local có trước cần review riêng, không stage toàn bộ mù quáng.

Người dùng xác nhận chốt UI và cho phép Gradle/emulator/Android tests. Đã đọc đề gốc 5 trang ở lượt rà gần nhất, đọc lại AGENTS/README/PROGRESS/AI_LOG/DESIGN/ROADMAP, status và giữ thay đổi local. Lịch thật là mở rộng được người dùng yêu cầu, không thay checklist Canvas demo 200.

### Dữ liệu và chức năng đã triển khai

- `tools/import-nba-schedule.py`: nhập 1.200 trận từ `nba-schedule.pdf` 23 trang, phát hành 13/08/2026, subject to change; đối chiếu 2.400 dòng (80/đội) với `team-schedule.pdf`, gồm ATL/BOS/LAL; xem trang mẫu calendar PDF 30 trang để bố trí lưới 7 cột. Không dùng giờ local của từng sân làm ET. Mã 30 đội khớp catalog, không trùng ID/matchup. ID theo mùa + số GAME nguồn, không theo giờ hay vị trí mảng.
- JSON offline `assets/schedules/nba-2026-27.json` và script-envelope HTML từ cùng JSON; mapping/hash/nguồn/ngày phát hành/import timestamp/crosscheck đính kèm metadata. Re-import bằng `python tools/import-nba-schedule.py --source-dir "$env:USERPROFILE/Downloads"`; thêm `--check` kiểm deterministic không sửa output. Chi tiết [NBA_SCHEDULE](NBA_SCHEDULE.md).
- America/New_York (có DST) → UTC → Asia/Ho_Chi_Minh cho hiển thị/lọc. PHI @ NYK 20/10/2026 19:00 ET là 21/10 06:00 VN; ATL @ BOS 27/11 20:00 ET là 28/11 08:00 VN. Nguồn có 1.200 giờ đã biết; hỗ trợ null/TBD mà không giả timestamp. 60 slot đội chưa xếp (2/đội) lưu metadata riêng, không bịa 60 trận hay cặp đấu. NBA Cup chưa có giờ không thể gán ngày VN chính xác; thông báo giữ ngày ET theo nguồn.
- Sáu trận Austin/Mexico City/Paris/Manchester vẫn hiện với venue thật, **Chưa có sơ đồ ghế**, không mở map sân thường thay thế. Giá/tình trạng/vé là mô phỏng; nhãn **Lịch NBA · Vé mô phỏng**. Source provenance mới DOCUMENT_SNAPSHOT chỉ tham chiếu asset snapshot; không bịa URL nguồn hoặc tuyên bố live verified.
- Home/Games/Teams/HTML dùng cùng lịch. Month grid Sunday-first, chuyển tháng, chọn ngày xem card, team/@away/giờ VN hoặc số trận; All 7d và Home only còn nguyên. Xem được trận quá khứ từ ngày lịch thật, không cho đặt trận đã bắt đầu. Nhóm sample fixtures vẫn giữ quy tắc upcoming. Gom nhóm ngày một lần mỗi render để tránh quét cả mùa cho từng ô.
- Geometry/Canvas/decor/logo/seat palettes/Your View/30 scenes giữ nguyên. Demo `rubric-demo-200` vẫn mở mặc định, hoạt động không phụ thuộc ngày. BookingStore/schema/storage key không đổi; namespace lịch mới tách sample/demo; không xóa hoặc viết lại order snapshot cũ.

### Kiểm chứng đang được chốt

Host schedule/preview/theme/scene tests đã đạt trong lượt tích hợp. Wrapper build/JVM/lint đã chạy đạt trước lượt sửa cuối (96 JVM, 0 lỗi lint/121 warning). Đã sửa wording TBD, resource UI và bộ lọc ngày theo lỗi thực tế; kết quả bản cuối sẽ được ghi riêng bên dưới khi các lệnh cuối hoàn tất.

Android: lượt đầu Gradle báo SUCCESSFUL nhưng 0 test vì chữ ký debug không khớp do ANDROID_USER_HOME tạm; không tính đạt. Chuyển về Android user home/khóa debug sẵn có, không uninstall app. Lượt đủ 39 ca phát hiện một khác biệt logic (sample đã bắt đầu lọt ngày chọn) và các RootViewWithoutFocus từ hộp thoại System UI/Pixel Launcher ANR, không nhầm với crash app. Đã sửa ngày quá khứ chỉ cho DOCUMENT_SNAPSHOT, giữ assertion fixture cũ. Đã chụp/nhận diện dialog, thử Wait; Pixel Launcher lặp ANR được Close riêng launcher, System UI chọn Wait và focus về app. Không sửa cấu hình máy/AVD hoặc wipe. Sau sửa phải chạy lại suite và báo số cuối thực tế; log trung gian được giữ.

Instrumentation cũ dùng `LegacyScheduleRule` tiêm schedule mẫu cố định để giữ tình huống/assertion interaction/booking; `RealScheduleInstrumentedTest` không dùng rule, đọc lịch thật để kiểm tra month/filter/no-map/home-arena. Không đồng nhất 37 regression fixture với 37 ca lịch thật. Database emulator có bản sao lưu trước nhóm booking; không có order cũ tại thời điểm sao lưu. Samsung chưa kết nối. Browser native pipe vẫn unavailable, không có ảnh Chrome/Edge bản mới; host DOM checks không chứng minh pixel.

> Mới nhất 27/11/2026: UI đã chốt; bản kỹ thuật cuối build đạt, JVM 91/91, lint 0 lỗi/116 cảnh báo, toàn Android suite 37/37 tại 360×640dp. Xem mục Kiểm chứng cuối ở cuối file. Samsung, video/link và tự review/commit/push còn do người dùng thực hiện.

### Đối chiếu đề thi hiện tại — 2026-11-27 (rà soát, không chạy Android)

Đã trích/đọc đủ 5 trang `De_thi_giua_ky_CNTN2024.pdf` do người dùng chỉ định. Hash bản Downloads khớp bản docs/sources. Các nhóm yêu cầu đã có code: Canvas demo 200 vị trí; phân khu/trạng thái; bounded pan/pinch và inverse Matrix hit-test; legend/filter/empty/clear; Reset animate chỉ camera; sheet thường thu/mở/cuộn/highlight/remove/đồng bộ; ViewModel giữ selection/camera khi configuration change, layout dọc/ngang và tái sử dụng đồ họa. Đây là đối chiếu triển khai, không kết luận đã nghiệm thu trên bản cuối.

Chưa đủ cơ sở xác nhận hoàn thành bài nộp: chưa chạy Wrapper build/unit/lint hoặc Android suite trên bản UI mới theo yêu cầu đang hoãn. Báo cáo Android lưu `tmp/final-validation/android-before.xml` là bản cũ 35 ca/11 failures; rerun bị môi trường gián đoạn, không chứng minh bản hiện tại còn 11 lỗi app hoặc đã sửa hết. Pan/pinch/tap mép sau zoom, sheet/reset/filter/rotation và độ mượt cần xác minh runtime/Samsung. Video README vẫn chưa có link. Git local có 8 commit có mục đích, đủ số lượng tối thiểu, nhưng quyền truy cập/link và bản cuối trên remote chưa xác minh. README/AI_LOG có nội dung nền, cần bổ sung kết quả chạy bản cuối, link video và review/điều chỉnh thực tế của sinh viên.

Sheet toàn màn hình mới là chế độ mở thêm, không thay sheet thường; khi kiểm tra mục 2.3 phải chứng minh sheet thường mở vẫn chừa vùng bản đồ. Login/theme/30 sân/QR/thanh toán thật không phải yêu cầu bắt buộc của đề này. Không tự sửa app hoặc chạy Gradle/emulator trong lượt rà soát. Đề xuất commit tài liệu sau review: `docs: record final exam requirement audit`.

### Trang trí sheet thu gọn và thêm toàn màn hình — 2026-11-27

Theo hai ảnh người dùng: bỏ giá khỏi dòng tiêu đề đang lặp/tràn; tách tên khu và giá/số ghế thành hai dòng, chỉnh padding/bo góc/handle/bóng và vùng chạm nút 48px/dp. Sheet thu gọn cao 96 để header không bị cắt. Thêm nút biểu tượng mở toàn màn hình cạnh Details/Collapse, cùng nút đó để thu lại; Esc trên HTML/Back Android quay về sheet thường trước khi rời màn. Collapse vẫn thu về sheet gọn.

HTML đưa sheet lên lớp phủ phone khi toàn màn hình; Android đưa cùng view lên lớp phủ root FrameLayout và gắn lại CoordinatorLayout khi thu. Bản đồ bên dưới không đổi kích thước nên camera/selection giữ nguyên; không thêm renderer/sơ đồ/transaction mới. Android XML root dọc/ngang thêm lớp chứa overlay, summary có subtitle và fullscreen icon. Your View HTML có khung 16:9 rộng hơn trong chế độ toàn màn hình.

File: HTML `index.html`, `mobile.js`, `pdf-layout.css`, `test-preview.cjs`; Android `SeatSheetController.java`, `MainActivity.java`, activity_main XML dọc/ngang, `strings.xml`, icon `ic_sheet_fullscreen.xml`; PROGRESS/AI_LOG. Node preview regression PASS gồm mở/thoát full-screen giữ selection/camera; scene test PASS. Parse 78 Java/35 XML, resource/HTML refs/protected hashes đạt; `git diff --check` đạt (cảnh báo LF/CRLF cũ). Chưa quan sát browser thật do native pipe lỗi ở các lượt trước; chưa kiểm chứng render/lifecycle Android mới. Gradle/emulator/Android tests vẫn hoãn tới chốt UI. Cần review ở 360/390/430 và thao tác Back/Collapse/xoay thực tế. Chưa commit/push. Đề xuất: `feat: polish seat sheet and add fullscreen details`.

### Seat Map team scenes — 2026-11-27 (chờ duyệt hình ảnh)

Đã tách đủ 30 SVG gốc từ Markdown người dùng cung cấp; mã nguồn khớp catalog theo lowercase, không có alias. `assets/team-scenes/SOURCES.json` ghi mapping/hash. HTML dùng SVG local; Android dùng 30 WebP lossless 720×1040 đã render sẵn (609,226 bytes), giữ gradient và không thêm dependency Android. Có script chuẩn bị asset riêng bằng resvg-py/Pillow.

Chỉ nền vùng bản đồ thay đổi: scene đứng yên, centerCrop/cover không kéo méo, lớp phủ tối giữa, Canvas trong suốt phía trên và controls/sheet trên cùng. Native wrapper bọc đúng vùng ArenaView ở dọc/ngang; HTML gắn lớp trang trí trong arena-stage. Nền lấy từ homeTeamId ngay khi chọn trận, độc lập Your Colors/Follow home team. Thiếu ID/asset về nền tối trung tính. Trong ArenaView chỉ sửa hai lệnh nền viewport; các phần renderer/geometry/seat/selection/perspective/fixture 200 giữ nguyên.

Kiểm chứng: Node scene suite và preview regression PASS (BOS @ NYK → NYK, NYK @ BOS → BOS, Lakers home → LAL; đổi nền ngay khi tải, camera không đổi scene, stale image/fallback và theme independence); Node theme suite PASS 31 palette. Parse cú pháp 78 Java/34 XML và resource/HTML assets đạt; 65 asset gốc/store/selection/perspective không đổi. Hash ArenaView khớp snapshot sau khi chuẩn hóa lại đúng hai câu lệnh nền được phép sửa. `git diff --check` đạt, chỉ cảnh báo LF/CRLF có trước. Đã xem contact sheet 30 WebP để kiểm tra họa tiết/gradient.

Computer Use vẫn lỗi native pipe/os error 2 nên **chưa quan sát browser thật, chưa xác nhận trực quan nhãn khu/giá khi mở Bottom Sheet** hoặc 360/390/430. Có nền tối giữa và label backgrounds gốc để giữ khả năng đọc nhưng cần người dùng duyệt. Không chạy Gradle/emulator/Android tests đến “chốt UI”. Không coi static/host checks là native runtime. PROGRESS/AI_LOG đã cập nhật, chưa nghiệm thu/commit/push. Commit đề xuất: `feat: add home-team scenes behind seat maps`.

### Sửa Games tràn nav và nháy sân cũ — 2026-11-27

- HTML: màn Games thiếu `overflow:auto` nên card vẽ tràn vào nav. Đã đưa màn này vào vùng cuộn riêng trong flex layout, giữ thanh điều hướng bên ngoài vùng cuộn. Android đã có ScrollView trong content frame phía trên nav; không đổi layout native vì chưa xác nhận cùng lỗi.
- Chuyển trận: Canvas HTML giữ bitmap cũ dù model đã xóa. Ẩn Canvas đồng bộ trước khi chuyển route, xóa hit-test frame cũ, ẩn sheet, khóa Continue/reset tổng và chỉ hiện lại sau lần vẽ scene mới đầu tiên. Giữ generation guard; vào lại arena luôn yêu cầu frame mới. Android ẩn ArenaView trước khi hiện arena screen, xóa render/sheet/tổng cũ, dùng thông tin trận mới và nền trung tính khi tải; hiện sau khi gắn dữ liệu/theme/selection mới. Không sửa renderer/geometry/booking.
- Node host regression PASS gồm tải chậm, hai trận tải chồng nhau, bỏ qua kết quả cũ, cached load và rời/quay lại trước frame đầu; hồi quy selection/account/booking cũ vẫn PASS. Theme suite PASS; cú pháp 77 Java và parse 33 XML/resource/assets/protected hashes PASS; diff whitespace đạt. Không có bằng chứng pixel browser hiện tại (kết nối Computer Use lỗi ở lượt trước), không chạy Gradle/emulator/Android tests theo yêu cầu chờ chốt UI. Cần người dùng refresh HTML để xác nhận danh sách nhiều trận cuộn tới card cuối trên nav. Chưa review/commit/push.

File: HTML `pdf-layout.css`, `mobile.js`, `test-preview.cjs`; Android `MainActivity.java`, `strings.xml`; PROGRESS/AI_LOG. Commit đề xuất: `fix: contain games scrolling and hide stale courts during loading`.

### Game details theo ảnh mới — 2026-11-27

Đã thay màn chi tiết trận bằng header Back/title/matchup, card logo hai đội + thời điểm bắt đầu/ngày/giờ/sân, hướng dẫn 3 bước và footer From/Select seats cố định. Android dùng `game_detail_screen.xml`/`GameDetailsCard.java`, gọi từ `BrowseController`; HTML dùng `index.html`/`mobile.js`/`pdf-layout.css`. Dữ liệu lấy từ trận được mở; thời gian còn lại tính lúc mở, không phải bộ đếm giữ ghế. Giữ logo thật và theme resolver home team, không thay Canvas/selection/booking. Không hiển thị lời hứa giữ chỗ; có nhãn mô phỏng.

Kiểm chứng: hai bộ Node preview/theme PASS; parse 77 Java/33 XML và tham chiếu resource/HTML/assets PASS; 69 hash bảo vệ không đổi; `git diff --check` đạt (cảnh báo LF/CRLF có trước). Computer Use vẫn lỗi native pipe/os error 2, nên chưa xem được render browser mới ở 360/390/430. Gradle/emulator/Android tests vẫn tạm hoãn đến khi chốt UI. Chưa nghiệm thu/commit/push. Đề xuất: `feat: restyle game details to match reference`.

UI follow-up 2026-11-27: removed count suffixes from Eastern/Western labels in HTML and Android strings. XML/label checks passed; Gradle/device tests deferred, user review pending.

## UI theo PDF đích — 2026-11-27 (chưa nghiệm thu)

Đây là trạng thái mới nhất, thay cho các kết quả build/UI lịch sử bên dưới. Đã sửa trực tiếp Java/XML/resources và HTML theo các màn trong PDF `Bố cục lại Game card, Make it yours, Games filter.pdf`: Home, Games list/Filters, Teams theo conference/division, sơ đồ/section sheet/Your View, review/saved booking, My Tickets và Make it yours. Dùng token trong `tools/arena-preview/theme.css`, font Archivo 900/Inter lưu offline kèm OFL. Khung chuẩn HTML 390×844; có lựa chọn 360/390/412/430 và CSS co giãn. Bổ sung token kích thước frame/dock/nav theo mẫu.

- Bảo toàn logo thật, 200 vị trí demo, geometry/court/khán đài/palette ghế; 69 file bảo vệ (65 asset và 4 renderer/state/store/geometry) khớp hash snapshot đầu lượt. Accent đặt vé tiếp tục qua resolver theo đội chủ nhà khi bật Follow home team. Không áp dụng `map-theme.js` từ ZIP vì sẽ đổi màu renderer. Your View vẫn là **góc nhìn mô phỏng**, có mở rộng; không phải ảnh đúng khu/ghế.
- Giữ account demo cục bộ và luồng lựa chọn/đặt vé. Không thêm QR/barcode có vẻ quét được, bộ đếm giữ chỗ hay giao dịch thật từ nội dung tham khảo trong brief. Các phần này khác mẫu và cần phạm vi riêng nếu được yêu cầu.
- Kiểm chứng: `node tools/arena-preview/test-preview.cjs` PASS (200 vị trí, selection/filter/reset/sheet, account reload/logout bảo toàn dữ liệu, hồi quy Phase 4–6B); `node tools/arena-preview/test-theme-studio.cjs` PASS (31 palette/contrast/resolver). Đây là DOM/Canvas/storage doubles, không phải trình duyệt thật.
- JavaCompiler parse **76 file Java**, chỉ cú pháp; XML parse **30 file**, tham chiếu resource cục bộ/HTML IDs/assets/CSS braces đạt; `git diff --check` đạt, chỉ cảnh báo LF/CRLF có trước ở REQUIREMENTS. Không xem đây là Android compile/typecheck.
- Đã xem ảnh gốc trích từ 16 trang PDF, nhưng kết nối Computer Use báo native pipe unavailable (os error 2), nên **chưa mở/so trực quan bản HTML mới trên Chrome/Edge**, chưa xác nhận pixel/overflow tại 390/360/430. Native còn khác chi tiết icon điều hướng và một số control hệ thống (date picker/switch); cần review render thực tế, không tuyên bố giống từng pixel.
- Theo chỉ dẫn hiện hành: **không chạy Gradle, emulator hoặc Android tests đến khi người dùng nói “chốt UI”**. Các số 91 JVM/lint 72–73 warnings và Android cũ không xác minh bản UI này. Cần native runtime, pan/pinch/tap sau zoom/xoay và Samsung sau khi chốt.

Preview: [mở HTML](../tools/arena-preview/index.html), chọn khung 390px và refresh mạnh. README/AI_LOG đã bổ sung trạng thái này; chưa có người dùng duyệt, chưa stage/commit/push. Đề xuất commit sau review: `feat: align Android and preview with PDF UI`.

## Tiếp quản rubric 200 và Theme Studio — 2026-11-27

**Đã triển khai; chờ người dùng/Samsung nghiệm thu.** Nguồn ưu tiên: PDF gốc 5 trang trong Downloads, Word đọc qua OOXML đủ 7 phần có 6 page breaks; checklist bắt buộc ở hai phần cuối. Word chứa các prompt tham chiếu, không tự thay chỉ dẫn của người dùng. Giữ nguyên toàn bộ asset/court/logo/stands/palette ghế 30 đội và các file untracked có trước. Không stage/commit/push.

### Hiện trạng khi tiếp quản và thay đổi

- Trước sửa: main `4dc4e9b`, tracked files sạch; đã có Phase 0–6 (khám phá, Canvas/camera/hit test, preview/selection/filter, gợi ý nhóm, transaction booking và Vé của tôi). Build nền đạt. Launcher mở Home, các trận khám phá dùng sân lớn; fixture nhỏ 200 có sẵn nhưng chưa là luồng chấm. Sheet cũ tập trung preview vé, chưa có README gốc/Theme Studio. Không đồng nhất triển khai với nghiệm thu người dùng.
- Sau sửa: mặc định `rubric-demo-200` / `demo-arena`, đọc riêng fixture 200 có sẵn, tái dùng toàn bộ pipeline/renderer. Đúng 200 ID/quad, cả Standing có ID, nhãn khu có VIP/Standard/Standing; trang trí không tính. Demo vẽ ghế tại fit và chạm chọn/bỏ ngay; sân lớn giữ LOD và preview/xác nhận cũ. Đổi trận mở khám phá, nút demo trở lại bài chấm; inventory tách theo matchId.
- Sheet demo đọc selectedIDs chung, tóm tắt số lượng/ngoài lọc, cuộn được, chạm dòng highlight và xóa từng mục. Mở không đổi camera, giới hạn 55% stage; lọc/reset không xóa selection. Giữ state theo ViewModel khi recreate/xoay. Tính lại kích thước panel khi gắn dữ liệu để không mang chiều cao demo sang sân lớn.
- Theme Studio: Midnight Arena hoặc 30 teamId từ catalog cũ; tìm kiếm, logo/swatch, tick draft, Đang dùng, followHome, Apply và cancel/Back/swipe. Preferences giữ mode/teamId/followHome, fallback khi sai ID/kiểu. UI resolver tính contrast theo surface thực; đổi UI không gọi renderer/camera hoặc xóa state. Court art/seat colours tiếp tục theo home team. Dải vé đã lưu theo homeTeamId snapshot.
- Native UI giữ font hệ thống hỗ trợ tiếng Việt, nền than/neutral, chữ CTA qua contrast, kích thước chạm picker >=48dp, insets hiện hữu. Preview HTML chỉ thêm picker UI, không thay Canvas/source-data hoặc thêm demo HTML. Team Detail độc lập chưa có trong nền cũ; giữ tap tile mở lịch, giữ lâu tile mở palette preview đội.
- README gốc có kiến trúc/tọa độ/hit-test/state/performance/AI usage và kịch bản video ~3 phút. Link video ghi rõ chưa có; chưa xác minh URL GitHub/video. Local history có 8 commit thật ngày 24–26/11, chưa suy ra đáp ứng việc chấm quy trình.

### File thuộc lượt này

- Java mới: `data/mock/RubricDemo.java`, `data/ThemePreferences.java`, `state/UiTheme.java`, `ui/arena/ThemeStudioController.java`, `ui/arena/UiSurfaces.java`.
- Java sửa: `MainActivity.java`, `ui/arena/ArenaRenderData.java`, `ArenaView.java`, `ArenaFilterController.java`, `SeatSheetController.java`, `BrowseController.java`, `BookingController.java`, `SeatFinderController.java`.
- Resource: `layout/activity_main.xml`, `layout-land/activity_main.xml`, `layout/browse_shell.xml`, `values/ids.xml`, `values/strings.xml`, `values/themes.xml`, `values-night/themes.xml`.
- Tests: mới `data/UiThemeTest.java`, `ui/arena/RubricDemoInstrumentedTest.java`, `ThemeStudioInstrumentedTest.java`; sửa bước vào Home/Lịch trong `PhaseFourInstrumentedTest.java`, `PhaseFiveInstrumentedTest.java` vì launcher mới, giữ assertion cũ.
- HTML: `tools/arena-preview/index.html`; mới `theme-tokens.js`, `theme-studio.js`, `theme-studio.css`, `test-theme-studio.cjs`.
- Tài liệu: `README.md` mới; cập nhật `docs/REQUIREMENTS.md`, `DESIGN.md`, `ROADMAP.md`, `PROGRESS.md`, `AI_LOG.md`. `.gradle/takeover-*` là cache/log/ảnh QA không nộp Git. File untracked có trước không thuộc gói thay đổi này.

### Kiểm chứng và giới hạn

- Trước Theme Studio: Wrapper build/unit/lint đã chạy; lượt connected đầu thiếu thiết bị. Gradle lượt khác báo SUCCESSFUL nhưng XML 0 test, **không tính đạt**. Chạy instrumentation trực tiếp tuần tự sau cài APK trả **OK (2 tests), 136.337s**, log `.gradle/takeover-p0-direct2.log`: launcher/200 targets, tap sau pan+zoom, sheet/focus/remove/filter/reset/recreate/xoay. Emulator có hộp thoại Process system not responding, chọn Wait; không nhận đây là crash app hay AI đã sửa hệ thống.
- Build Theme Studio: `./gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --no-configuration-cache` **BUILD SUCCESSFUL**, 91 JVM tests không failure/error. Test màu dùng catalog thật đủ 30 + Midnight, control 3:1 trên surface/raised, CTA/text 4.5:1, hero đã blend. Resolver theo context, ID lỗi và fixture 200 được kiểm. Lint sau SwitchCompat **0 errors/72 warnings** tại bản trung gian, không suppress.
- `node tools/arena-preview/test-theme-studio.cjs` **PASS** (31 palettes/contrast/resolver/catalog không thay); `node tools/arena-preview/test-preview.cjs` **PASS** (Phase 4–6, gợi ý nhóm/conflict/tổng/independent matches). `node --check tools/arena-preview/theme-studio.js` đạt. Đây là host/DOM doubles, không pixel/browser/Android.
- Nhóm Gradle Android với class-list comma chỉ quan sát được **2 demo tests** trong XML, không ghi các lớp còn lại là đã chạy. Log `.gradle/takeover-regression2.log` BUILD SUCCESSFUL, XML demo 2/2; đã đổi sang package để kiểm toàn bộ. Kết quả bản cuối được bổ sung dưới đây sau khi runner kết thúc; không lấy các bằng chứng lịch sử ở phần dưới làm bằng chứng cho bản sửa mới.

### Cần Samsung/người dùng

Chạy luồng README/video trên Samsung thật ở dọc/ngang, sheet mở/thu, pan/pinch nhiều ngón thật, hit sát biên, font scale thường/lớn, 360–412dp, Apply/cancel/swipe/reopen và theo home team. So Lakers → Nets → Midnight; mở Knicks với followHome bật/tắt; kiểm dải vé đã lưu luôn giữ home team. Kiểm ghế nhóm/đặt mô phỏng/reopen Vé của tôi, tổng và chống đặt trùng. Chưa đo FPS/GPU/heap, chưa nghiệm thu process death draft, chưa QA browser preview trực quan, chưa có video hay xác nhận sinh viên đã review/hiểu/điều chỉnh. Không có câu hỏi phạm vi cần thêm; dừng chờ review sau nhiệm vụ này.

Commit đề xuất để người dùng tự chia theo thay đổi thực: `feat: add default 200-position assessment arena`, `feat: add UI-only Theme Studio`, `docs: document assessment demo and AI verification`. Không tạo commit hoặc giả thời gian để đạt rubric.

## Phase 6B — bảng Gợi ý ghế dùng chung (2026-11-26)

**Đã triển khai 6B và kiểm thử bản sửa sau QA; chưa nghiệm thu người dùng/Samsung.** Trước sửa đã đọc AGENTS/tài liệu và `git status --short --branch`: branch main có nhiều thay đổi 6A chưa commit và file untracked có trước. Giữ nguyên chúng; không reset/clean/stage/commit/push. Mục 6A phía dưới giữ nguyên làm lịch sử.

### Phạm vi và tiêu chí tương ứng

| Yêu cầu được giao | Kết quả 6B |
| --- | --- |
| Một bảng cho đơn/nhóm, lấy lọc ban đầu và cho sửa | BottomSheetDialog chung: số người, ngân sách USD mỗi vé, tầng/khu/loại vé, Giá thấp/Gần sân; query giữ qua recreate trong ViewModel. Bộ lọc sơ đồ hiển thị được ngân sách tùy nhập |
| Đúng trận, ghế trống, thỏa ngân sách/khu/tầng, tối đa 3 | SeatFinder dùng inventory[matchId] sau overlay SQLite; lọc trước xếp hạng, giữ truy vấn khi rỗng. Giá thấp theo tổng; Gần sân theo khoảng cách hình học từ tâm ghế tới biên court logic |
| Nhóm N cùng hàng/khu/đoạn, không qua lối đi | Duyệt row range của layout; kiểm khoảng góc tâm quad so với pitch hàng. Không nối hai section và không chỉ xét số ghế. Nhóm chỉ dùng ghế SEATED; kiểm tra missing slot bằng số ghế liên tiếp nhưng geometry cách hai slot |
| Từng giá, tổng, lý do và xem góc nhìn | Từng khu/hàng/ghế, giá đủ 2 chữ số thập phân, tổng minor units, lý do; chạm thẻ focus ArenaView rồi mở góc nhìn Canvas đã có. Đóng góc nhìn vẫn giữ bảng kết quả |
| Chọn đủ nhóm sau kiểm lại; ghế bận giữ lựa chọn cũ | Đọc lại BookingStore trên worker, kiểm toàn bộ trước khi thêm ID. Xung đột không sửa selection/tổng/replacement; tìm lại loại ghế vừa bận. Không giữ chỗ: checkout 6A vẫn recheck/transaction |
| Theme, bảng gọn, tiếp tục 6A | Accent đội nhà cho nút mở bảng/nút thao tác; bảng kéo/thu tối đa 42% màn hình, nội dung tự cuộn, còn thấy phần sơ đồ phía trên. Chọn nhóm thêm vào selection cũ không trùng ID; Tiếp tục dùng BookingController 6A |
| HTML cho bấm thử | Cập nhật tools/arena-preview/index.html thành 6B; cùng payload hình học cũ, PreviewBookings và checkout 6A, cùng các trường và tối đa 3 kết quả. HTML dùng quad đã project để xếp gần sân; không nhận pixel/ranking parity tuyệt đối với geometry logic Android |

### File thuộc thay đổi 6B

- Tạo: `app/src/main/java/com/example/nbatickethub/state/SeatFinder.java`, `app/src/main/java/com/example/nbatickethub/ui/arena/SeatFinderController.java`, `app/src/test/java/com/example/nbatickethub/state/SeatFinderTest.java`, `app/src/androidTest/java/com/example/nbatickethub/SeatFinderInstrumentedTest.java`, `tools/arena-preview/seat-finder.js`.
- Sửa Android: `app/src/main/java/com/example/nbatickethub/MainActivity.java`; `state/ArenaSelection.java`, `state/ArenaSelectionViewModel.java`, `ui/arena/ArenaFilterController.java`, `ui/arena/SeatSheetController.java` trong cùng Java root; `app/src/main/res/layout/activity_main.xml`, `layout-land/activity_main.xml`, `values/strings.xml`.
- Sửa preview: `tools/arena-preview/index.html`, `mobile.js`, `mobile.css`, `test-preview.cjs`, `README.md`.
- Tài liệu: `docs/PROGRESS.md`, `AI_LOG.md`, `DESIGN.md` mục 17, `ROADMAP.md` cập nhật phạm vi 6B theo lệnh người dùng. Không sửa assets/geometry/logo/dependency/toolchain; các thay đổi 6A có trước vẫn được giữ và không nhận là mới làm trong 6B.

### Kết quả kiểm chứng bản cuối

- Wrapper: `./gradlew.bat assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.nbatickethub.SeatFinderInstrumentedTest' --no-configuration-cache` → **BUILD SUCCESSFUL 1m36s**; log `.gradle/phase6b-final.log`.
- **88 JVM tests, 0 failures/errors/skipped**, gồm 7 SeatFinderTest mới: giá/ngân sách, gần sân, nhóm 3/tổng, không nối lối đi/missing slot dù số liên tiếp, rỗng/khu/tầng, atomic selection khi có ghế bận, idempotent và đúng tồn kho hai trận MSG/stale match. XML ở `app/build/test-results/testDebugUnitTest/`.
- **Lint: 0 errors, 68 warnings**, không suppress hoặc thay dependency để làm qua. Báo cáo `app/build/reports/lint-results-debug.sarif`.
- **2 UI 6B tests, 0 failures/errors/skipped**, emulator Medium Phone API 37, 1080×2400px / 420dpi (~411×914dp), không thay kích thước máy. Test bấm/scroll bảng thực, nhập 3, recreation giữ query, chạm thẻ xem Canvas perspective, đóng rồi Chọn cả nhóm, checkout có đủ 3 vé đúng match; helper SQLite khác đặt một ghế sau lúc tìm, chọn nhóm báo xung đột và giữ selection cũ; ngân sách 0 cho rỗng và giữ giá trị. XML lưu riêng [native-final.xml](../tmp/phase6b/native-final.xml).
- Node: `node tools/arena-preview/test-preview.cjs` **PASS**, gồm hồi quy 4–6A và 6B: đơn/nhóm, giá/gần sân, adjacency theo quad, không nối khu/missing slot, từng giá/tổng, preview, nhóm vào checkout, conflict sau search không chọn một phần, tìm lại loại booked, rỗng/invalid và hai trận cùng sân. Log `.gradle/phase6b-preview.log`. Đây là DOM/Canvas/storage doubles, không phải kiểm browser pixel. `node --check` mobile.js và seat-finder.js đạt.
- Đã xem ảnh emulator sau sửa: [nhóm 3 và sơ đồ phía trên](../tmp/phase6b/phase6b-qa/group-results.png), [góc nhìn Canvas](../tmp/phase6b/phase6b-qa/perspective.png), [ghế bận](../tmp/phase6b/phase6b-qa/conflict.png), [rỗng giữ ngân sách 0](../tmp/phase6b/phase6b-qa/empty.png). Nhóm L10/R1/14–16 hiển thị từng vé **86,25 US$**, tổng **258,75 US$**, đúng phần cent. Chưa coi ảnh này là nghiệm thu Samsung/người dùng.
- Hồi quy cuối chạy riêng `./gradlew.bat connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=CLASS' --no-configuration-cache`: **3 PhaseFour tests** đạt (1m27s, `.gradle/phase6b-regression4.log`, [XML](../tmp/phase6b/regression4.xml)); **2 PhaseSix tests** đạt (58s, `.gradle/phase6b-PhaseSixInstrumentedTest.log`, [XML](../tmp/phase6b/PhaseSixInstrumentedTest.xml)); **6 BookingStore tests** đạt (22s, `.gradle/phase6b-BookingStoreInstrumentedTest.log`, [XML](../tmp/phase6b/BookingStoreInstrumentedTest.xml)). CLASS tương ứng là `com.example.nbatickethub.ui.arena.PhaseFourInstrumentedTest`, `com.example.nbatickethub.PhaseSixInstrumentedTest`, `com.example.nbatickethub.BookingStoreInstrumentedTest`. Tất cả log **BUILD SUCCESSFUL**, XML 0 failures/errors/skipped. Tổng **13 Android tests distinct** gồm 2 ca mới 6B + 11 ca hồi quy. Không coi lượt nhiều class ban đầu (thực tế chỉ 2 tests) là đã chạy hết hồi quy.
- Hồi quy PhaseFour giữ nguyên các assertion vùng vé/CTA nhìn thấy, candidate/filter/camera, đổi hai trận cùng sân/khác sân, perspective, recreate và ngang/dọc; nhóm PhaseSix giữ back/double confirm/reopen/conflict. Storage kiểm transaction rollback, concurrency, unique matchId + seatId, snapshot và tồn kho riêng cùng sân. Chưa chạy lại toàn bộ camera/scale suite hoặc PhaseFive trong 6B.
- XML resource, dependency JS/CSS của index.html và toàn bộ local links mới của mục 6B đã kiểm **PASS**; `git diff --check` đạt (chỉ cảnh báo line ending ở AI_LOG). `git diff -- app/src/main/assets` rỗng; staged paths **0**. PowerShell có thể hiển thị NativeCommandError cho stderr cảnh báo deprecated Java; kết luận dựa trên Gradle SUCCESSFUL và XML thật, không bỏ qua test thất bại.

- [APK debug 6B](../app/build/outputs/apk/debug/app-debug.apk): **10466270 byte**, SHA-256 `0ee7cdce9e9d3f7f7667d2918da9c079bc0d25600f0a24aa09652da9f9b4fab5`. Đây là bản mô phỏng cục bộ.

### Lỗi phát hiện, giới hạn và cách mở

Lần QA ảnh đầu bảng 58% che vùng sân và formatter currency mặc định làm tròn cent; đã sửa còn 42%, giữ 2 chữ số thập phân và màu nút đội nhà, chạy lại 2 UI tests và xem ảnh cuối. Cache sandbox thiếu dependency; dùng cache Gradle user hiện có qua quyền công cụ, không đổi cấu hình máy. Lượt test mới ban đầu lỗi import closeSoftKeyboard và tham số Gradle chưa quote, đã sửa; không sửa assertion để che lỗi nghiệp vụ.

Browser host unavailable; auto-review từ chối chọn cửa sổ Edge vì đang chứa trang cá nhân ngoài phạm vi 6B. AI đã hỏi quyền dùng cửa sổ đó, chưa nhận phản hồi tại thời điểm ghi. **Chưa bấm/QA pixel browser 6B**, không suy từ Node hoặc QA 6A cũ. Chưa thử Samsung, 360dp/ngang cho bảng 6B, font lớn, process death hoặc FPS/heap. Các ghế, giá, booking và khoảng cách đều mô phỏng; dữ liệu không phải giao dịch NBA thật.

Mở thử: Edge/Chrome → Ctrl+O → `D:\24tn-fitus\project\nba-tickethub\tools\arena-preview\index.html` → Ctrl+F5 → chọn trận → Chọn ghế → **Gợi ý ghế** → nhập 1 hoặc 3 người/ngân sách/khu/tầng/ưu tiên → **Tìm ghế**. Chạm thẻ xem góc nhìn, đóng rồi Chọn cả nhóm → Tiếp tục để thử checkout 6A. Không cần server; giữ JS/CSS và thư mục dữ liệu đi kèm. Hướng dẫn tại [README preview](../tools/arena-preview/README.md).

Đã cập nhật PROGRESS/AI_LOG/DESIGN/ROADMAP. Chưa có xác nhận nghiệm thu; không có vấn đề phạm vi cần quyết định thêm. Dừng trong 6B để người dùng review. Commit đề xuất: `feat: add shared single and group seat recommendations`.

## Phase 6A — đặt vé mô phỏng và Vé của tôi (2026-11-26)

**Đã triển khai và kiểm thử 6A; chưa nghiệm thu người dùng/Samsung.** Bắt đầu từ `main` / HEAD `88c511a`, không có tracked diff, chỉ có các file untracked sẵn có (sources và công cụ preview cũ); giữ nguyên chúng. Không stage/commit/push.

### Yêu cầu được giao và kết quả triển khai

| Yêu cầu 6A | Kết quả |
| --- | --- |
| Tiếp tục → xác nhận, quay lại giữ ghế | Native Views với cặp đấu, giờ/múi giờ, sân, khu/hàng/số, từng giá và tổng; nhãn Đặt vé mô phỏng, theme đội nhà; CTA đặt trong summary sheet |
| Kiểm tra trống đúng trận, không đặt trùng | SQLite transaction kiểm toàn bộ selection; nêu ghế bận; unique `(match_id,seat_id)`, request ID idempotent, busy state; lỗi ghi rollback toàn bộ |
| Thành công và Vé của tôi | Mã đơn UUID, Xem vé, tab điều hướng và empty/loading/error; thẻ vé đọc snapshot đã chốt, lưu DB riêng trên thiết bị |
| Sơ đồ sau đặt và hai trận cùng sân | Worker overlay BOOKED trước render; không chọn lại ghế đã đặt; chỉ overlay inventory đúng matchId |
| Preview | Cập nhật index.html đang có; localStorage của trình duyệt riêng Android, nhãn mô phỏng, không thanh toán |

### File tạo/sửa trong nhiệm vụ

- Mới: `data/BookingStore.java`, `state/BookingViewModel.java`, `ui/arena/BookingController.java` trong Java root; Android tests `BookingStoreInstrumentedTest.java`, `PhaseSixInstrumentedTest.java`; `tools/arena-preview/booking-store.js`.
- Sửa Java: `MainActivity`, `state/BrowseNavigation`, `ui/arena/ArenaPreviewLoader`, `ui/arena/BrowseController`.
- Sửa XML/resources: `layout/activity_main.xml`, `layout-land/activity_main.xml`, `layout/browse_shell.xml`, `values/strings.xml`.
- Sửa preview: `index.html`, `mobile.js`, `mobile.css`, `selection-model.js`, `test-preview.cjs`, `README.md`.
- Tài liệu: `PROGRESS.md`, `AI_LOG.md`, `DESIGN.md`, `ROADMAP.md`. Scripts/log/ảnh trong `tmp/phase6` và `.gradle/phase6*` là artifact QA cục bộ, không stage.

### Kiểm chứng đã quan sát

- Wrapper `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --no-configuration-cache`: BUILD SUCCESSFUL ở lượt đầu; 81 JVM tests, lint 0 errors/68 warnings. Không đổi SDK/AGP/Java/dependency.
- SQLite thật trên emulator: **6 tests / 0 failures/errors/skipped**, gồm đơn nhiều ghế thành công/giá/tổng, retry cùng request + duplicate request khác, một ghế bận và trạng thái gốc BOOKED/LOCKED, đóng/mở DB giữ snapshot, hai match MSG dùng cùng seatId, hai helper cạnh tranh, trigger lỗi ghi ticket thứ hai rollback cả order/ticket thứ nhất. Lượt chạy class list chỉ công bố XML 6 ca repository; không tính UI/hồi quy chưa xuất hiện trong XML là đã chạy.
- UI lượt trước chỉnh bố trí summary: **1 test 411dp đạt** (`tmp/phase6/ui-411.xml`) và **1 test 360dp đạt** (`tmp/phase6/PhaseSixInstrumentedTest-360.xml` trước lượt mới). Kiểm quay lại giữ selection, recreate confirmation, xác nhận lặp, Xem vé, Activity đóng/mở lại và chặn chọn ghế đã đặt. Test setup ban đầu chờ game trong ViewModel quá sớm sau recreate; sửa chờ catalog/controller sẵn sàng, không nới assertion nghiệp vụ.
- Hồi quy phát hiện lỗi thật ở 360dp: thanh Tiếp tục độc lập làm danh sách không còn 48dp; **2/3 PhaseFour đạt, 1 ca fit thất bại**. Đã chuyển CTA vào summary để giữ bounds Canvas/list; kết quả chạy lại được ghi dưới đây. Ảnh native cũng phát hiện heading Vé của tôi tối trên nền tối; đã đổi chữ trực tiếp trên list sang resource browse_text, giữ chữ thẻ nền trắng.
- HTML host `node tools/arena-preview/test-preview.cjs` PASS: hồi quy 4–5, xác nhận/back/double-confirm, snapshot, storage reload, BOOKED, conflict không lưu một phần, hai trận cùng sân. DOM/Canvas/storage doubles là bằng chứng logic, không thay browser/Android. `node --check` mobile.js/booking-store.js đạt.
- **Bấm thật Edge file://** trên khung phone mặc định 390 CSS px, browser zoom sẵn có 75%: chọn trận BOS@NYK, khu L05, R1 ghế 9, 86,25 US$; quay lại giữ 1 ghế; xác nhận double-click tạo đúng 1 thẻ trong Vé của tôi; reload trang rồi mở Vé của tôi vẫn giữ mã đơn, giờ và giá cũ. Phát hiện/sửa sheet che Tiếp tục (đưa sheet cao hơn 52px); đã bấm trọn luồng sau sửa, CTA và thẻ trong khung nhìn thấy. Không phải DevTools viewport 390×844 được đo trong lượt này; không suy ra Samsung hoặc pixel parity.

### Kết quả cuối trên bản bàn giao 6A

- **Build/JVM/lint/storage:** Wrapper `./gradlew.bat assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.nbatickethub.BookingStoreInstrumentedTest --no-configuration-cache`: **BUILD SUCCESSFUL, 1m20s**; **81 JVM tests, 0 failures/errors/skipped**, lint **0 errors/68 warnings**, **6 SQLite Android tests, 0 failures/errors/skipped**. Log `.gradle/phase6-final.log`, XML `tmp/phase6/storage-final.xml`. PowerShell có exit code 1 do native stderr cảnh báo Java deprecated được bọc thành NativeCommandError; Gradle cuối log báo SUCCESSFUL và XML tất cả ca đạt. Không ghi shell exit này thành lỗi nghiệp vụ hoặc bỏ qua test thất bại.
- **UI 6A cuối, 360×640dp** (945×1680px, 420dpi): **2 tests, 0 failures/errors/skipped**, BUILD SUCCESSFUL 1m23s. XML `tmp/phase6/PhaseSixInstrumentedTest-360.xml`, log `.gradle/phase6-PhaseSixInstrumentedTest-360.log`. Luồng back/selection, chờ CTA thực sự nhìn thấy đủ ít nhất 47dp, recreate dialog, xác nhận lặp, mã đơn/Xem vé, Activity reopen và BOOKED; ca mới cố ý đặt một ghế qua helper thứ hai trong khi đang xem draft, xác nhận báo đúng ghế, không thêm đơn, giữ ghế còn trống khi chọn lại. Lượt trung gian test assertion CTA chạy trong cùng frame vừa đổi GONE→VISIBLE; đã chờ layout và giữ thêm assertion 47dp, không giảm yêu cầu vùng nhìn thấy.
- **Hồi quy cuối ở 360dp:** chạy riêng `connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.nbatickethub.ui.arena.PhaseFourInstrumentedTest` → **3/3 đạt**, BUILD SUCCESSFUL 1m57s; `...class=com.example.nbatickethub.PhaseFiveInstrumentedTest` → **2/2 đạt**, BUILD SUCCESSFUL 1m23s. Cả hai thêm `--no-configuration-cache`; XML/log tương ứng trong `tmp/phase6/*-360.xml` và `.gradle/phase6-*-360.log`. Giữ nguyên assertion list vé nhìn thấy ≥48dp, preview 16:9 và CTA cũ. Rotation/selection/filter/camera, home/detail/navigation/30 đội vẫn qua các ca đã có; đây không phải chạy toàn bộ camera/scale suite.
- Tổng nhóm Android cuối: **13 ca distinct (6 storage + 2 UI 6A + 3 Phase 4 + 2 Phase 5), không failures/errors/skipped**. Lượt UI 411dp trước sửa summary chỉ là bằng chứng phiên bản trung gian, không gộp vào 13 ca cuối. Emulator đã xác minh khôi phục **1080×2400px / 420dpi**, không còn override size.
- Ảnh đã xem: [xác nhận](../tmp/phase6/qa-360/confirmation.png), [thành công](../tmp/phase6/qa-360/success.png), [Vé của tôi](../tmp/phase6/qa-360/my-tickets.png), [ghế bận](../tmp/phase6/qa-360/conflict.png). Heading Vé của tôi sáng trên nền tối sau sửa; thẻ/giá/tổng và cảnh báo ghế bận đọc được ở 360dp. Chưa phải review Samsung/người dùng.
- `node tools/arena-preview/test-preview.cjs` đạt cả empty state và luồng 6A/hồi quy; cú pháp JS, parse resource XML, dependency HTML và `git diff --check` đạt. Git chỉ cảnh báo LF/CRLF ở file cũ, không lỗi whitespace. Source assets không có diff; không sinh lại geometry/court/logo.
- [APK debug](../app/build/outputs/apk/debug/app-debug.apk): **9204158 byte**, SHA-256 `1d27bb3e91e6786609a9bc02bd20583f0d80617fbf577dbdaa5d2ee829de10de`. Đây là bản debug mô phỏng; không thanh toán thật.

Đã cập nhật PROGRESS/AI_LOG/DESIGN/ROADMAP và README preview theo phạm vi được giao. Staged paths **0**; không commit/push. Dừng 6A, chờ người dùng review; Samsung và các hạn chế nêu ở dưới còn chưa kiểm chứng.

### Cách mở preview và điểm dừng

Chrome/Edge → Ctrl+O → `D:\24tn-fitus\project\nba-tickethub\tools\arena-preview\index.html` → Ctrl+F5. Không cần server. Giữ JS/CSS, payload `preview/arena-data` và logo assets đi kèm ở vị trí hiện tại. Chọn trận → khu → vé trống → Chọn ghế → Tiếp tục → Xác nhận đặt vé → Xem vé. Tab Vé của tôi dùng dữ liệu lưu riêng của trình duyệt; không đồng bộ SQLite Android. Browser không có Web Locks chưa bảo đảm cạnh tranh nhiều tab, Android có SQLite constraint/transaction.

**Chưa thử trên Samsung thật**, chưa đo FPS/heap/GPU, font scale lớn, chưa nghiệm thu process death khi đang chỉnh draft/xác nhận chưa commit; persistence đơn đã commit được kiểm độc lập qua DB reopen và Activity reopen. Không coi build/test là nghiệm thu thẩm mỹ hoặc review của người dùng. Chỉ 6A, không có 6B/thanh toán thật/tài khoản/backend. Không có câu hỏi phạm vi cần xin phép thêm; chờ người dùng review giao diện và thử trên Samsung.

Commit đề xuất: `feat: add atomic simulated bookings and persistent my tickets`.


### Cho phép đưa Phase 4–5 lên GitHub — 2026-11-26

Người dùng yêu cầu “push phase 4 5 len”, cho phép commit/push phần đã làm. Giữ nhánh main/origin hiện có, không force push. Gói source gồm Android Phase 4–5, tests, logo/provenance, HTML preview và exporter Java/template cần thiết để tái tạo payload. Không đưa tmp, log/ảnh QA, APK/build/cache, PDF đầu vào hoặc asset HTML sinh tự động (~109 MB) vào Git. Hướng dẫn clone → export một lần → mở HTML ở tools/arena-preview/README.md. Các dòng “không commit/push” phía dưới là điểm dừng lịch sử trước yêu cầu mới; không được sửa thành người dùng đã nghiệm thu mọi giao diện. SHA và trạng thái remote được kiểm tra/báo trong bàn giao Git, không suy ra thành công từ việc chỉ tạo commit.

## Phase 5 — Trang chủ, lịch đấu, đội bóng và chi tiết trận (2026-11-26)

**Đã triển khai, đang chờ người dùng review.** Phạm vi mới do người dùng giao thay tên Phase 5 cũ trong roadmap; không coi các công việc scale/process death/performance P0 đã xong. Phase 6 Đặt vé/Vé của tôi chưa triển khai. Giữ các thay đổi đã có trong working tree; không stage/commit/push.

### Nội dung và tiêu chí

- Java + Views/XML: Trang chủ có trận nổi bật gần nhất chưa bắt đầu, poster chia hai màu đội, hai logo/tên lớn, đường sân nhẹ, giờ/sân/giá từ và CTA Chọn ghế; phía dưới là Trận sắp tới/Khám phá theo đội. Nền tối, chữ Việt rõ, accent vàng. Một binder poster dùng cho cả ba màn để thông tin/giá nhất quán. Chi tiết dùng màu chủ nhà, CTA cố định đáy; chuyển browse bằng alpha 140ms, không animate lúc cuộn.
- Ba tab Trang chủ/Lịch đấu/Đội bóng. Giữ nguyên bộ lọc lịch Phase 4 và dữ liệu tương đối 33 trận. 30 đội mở lịch ALL_UPCOMING cả nhà/khách, kể cả ngoài 7 ngày. Thẻ mở detail; CTA ở home/detail mở sân bằng đúng Game/matchId. Geometry theo arenaId, theme theo homeTeamId và vé theo matchId giữ nguyên trách nhiệm.
- `BrowseNavigation` trong ViewModel giữ màn, origin, ID chi tiết và scroll. Back từ sân về màn trước; Đổi trận mở lịch. Back từ detail giữ lọc/cuộn lịch. Khôi phục cuộn chờ pre-draw sau layout; capture chỉ lấy offset của màn đang mở. Giữ bộ máy Canvas/pan/zoom/hit-test/renderer/confirmation Phase 4.
- Catalog cũ chưa có ảnh logo. Bổ sung **30 PNG offline, 1,771,563 byte** từ ESPN CDN, nguồn/ngày tải/hash ở [SOURCES.json](../app/src/main/assets/logos/SOURCES.json). Logo là thương hiệu NBA/đội, không khai báo giấy phép mở; dùng nhận diện giáo dục. Worker decode bitmap, không tải mạng lúc chạy app. Không thay 34 asset cũ, geometry/court art/payload sân. HTML dùng `teamBadgeUrl` riêng để không ghi đè contract logo giữa sân.
- [HTML preview](../tools/arena-preview/index.html) có cùng ba tab/poster/detail/CTA; nối lại bản đồ và vé cũ, nhãn Preview/Lịch mẫu, không booking. Đường mở chính xác: Chrome → Ctrl+O → `D:\24tn-fitus\project\nba-tickethub\tools\arena-preview\index.html`; F12 → Device Toolbar → 390 × 844, Ctrl+F5 nếu đang giữ bản cũ. Không cần server. Giữ JS/CSS, preview/arena-data và app/src/main/assets/logos tại đúng vị trí.

### Kiểm chứng thực tế

- Wrapper `assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest --no-configuration-cache`, bản cuối chạy class PhaseFive ở 360dp: **BUILD SUCCESSFUL**, **81 JVM tests / 0 failures**, lint **0 errors / 68 warnings**. Log `.gradle/phase5/final-state-360.log`. Ba test JVM mới kiểm stack/origin/scroll khi đổi màn; test cũ xác minh giá từ cùng inventory. Không sửa SDK/Java/Gradle/dependency hoặc suppress lỗi lint.
- **360×640dp** (945×1680px/420dpi): 2 PhaseFive tests qua; card/CTA thực sự trong vùng nhìn thấy, detail recreate, home/chi tiết vào đúng MSG/Chase, 30 đội, Knicks sân khách mở home arena/theme Boston, quay lại giữ lọc và scroll 280px. **411.4×914.3dp** (1080×2400px/420dpi): 2 PhaseFive tests qua cùng các điều kiện. Bản cuối có thêm recreate khi đang xem detail trận sân khách rồi về lịch đúng 280px. Log `.gradle/phase5/final-state-360.log` (**1m36s**), `final-state-411.log` (**45s**); XML `tmp/phase5/results-360-final.xml`, `results-411-final.xml`, mỗi cỡ 2 tests/0 failures/errors/skipped. Kích thước emulator khôi phục trong finally về 1080×2400/420dpi.
- Hồi quy trên bản Phase 5 ở 360dp: **3 PhaseFour tests / 0 failures** (`.gradle/phase5/regression-360.log`, `tmp/phase5/results-phase4-360.xml`); **1 MatchCalendar test / 0 failures** (`final-calendar-360.log`, `results-calendar-360.xml`). Bao gồm candidate/CTA/blocked, hai trận cùng sân, khu thấp/cao, sheet/camera, recreate/xoay theo các ca Phase 4 và date/team/homeOnly/empty/recreate theo ca calendar. Đây không phải lượt chạy toàn bộ suite camera cũ.
- Sau sửa xung đột scroll, chạy lại **1 MatchCalendar test ở 411dp / 0 failures/errors/skipped**, BUILD SUCCESSFUL 23s; log `.gradle/phase5/final-calendar-411.log`, XML `tmp/phase5/results-calendar-411.xml`. APK debug cuối **9,119,630 byte**, SHA-256 `37ee340f0bcbcbe012c1afcad44d37df2d4e862056cc167555b8ea0171f5efe8`; toàn bộ **65 source asset files** khớp byte trong APK, gồm 34 asset cũ và 31 file logo/provenance mới.
- **Chrome Guest Responsive 390×844 CSS px**: trực tiếp mở file và bấm home poster → detail → chọn ghế; CTA home vào sân trực tiếp; BOS@NYK đúng MSG/86,25 US$, LAL@GSW đúng Chase/89,25 US$; so hai poster/nhận diện, CTA đáy nằm trong màn. Chạm L05 từ toàn sân mở preview/vé, không cần zoom. Quan sát console sau nạp lại và đi cả hai sân không còn lỗi ứng dụng. Browser connector unavailable nhưng điều khiển cửa sổ Chrome bằng Computer Use hoạt động. Chưa coi HTML và Android giống từng pixel.
- Node `test-preview.cjs` PASS: home/detail/direct CTA/back, 30 logo/đội, sân khách và scroll, lọc lịch, overview/list/confirm/blocked/fullscreen, cùng sân giữ camera/lọc và đổi sân reset. Test dùng DOM/Canvas doubles; ảnh/thao tác Chrome được kiểm riêng. `node --check mobile.js`, `team-logos.js`, `git diff --check`, parse XML resources và hash 30 PNG đạt. Có cảnh báo LF/CRLF ở file cũ, không phải lỗi whitespace.

Ảnh Android đã xem: [Home 360dp](../tmp/phase5/qa-360-final/phase5-qa/home.png), [Knicks detail 360dp](../tmp/phase5/qa-360-final/phase5-qa/nyk-detail.png), [Warriors detail 360dp](../tmp/phase5/qa-360-final/phase5-qa/gsw-detail.png); [Knicks detail 411dp](../tmp/phase5/qa-411-final/nyk-detail.png), [Warriors detail 411dp](../tmp/phase5/qa-411-final/gsw-detail.png). Artifact dưới tmp/.gradle là cục bộ, không tự stage.

### Lỗi trong quá trình QA và giới hạn

Build trung gian bắt sai tên string và text bị mất dấu khi ghi qua PowerShell; đã ghi lại UTF-8. Lint bắt paddingVertical trong style không hỗ trợ minSdk24; thay bằng paddingTop/Bottom. Test bắt formatter USD theo locale Việt bỏ cents; đã cố định hai chữ số thập phân. Test scroll ban đầu cuộn trước layout nên chưa tạo được offset; setup giờ chờ layout và xác nhận offset trước mở card. Ca bổ sung recreate ở detail bắt lỗi thật: offset trong ViewModel còn 280 nhưng UI quay về 0, vẫn thất bại khi chờ 45s. Đã bỏ capture onPause cũ với lịch ẩn, không refresh lịch ẩn, loại callback post khôi phục offset cũ; cả refresh và navigation khôi phục tại pre-draw, ViewModel là nguồn scroll thay vì cạnh tranh với saved-state riêng của ScrollView. Giữ nguyên yêu cầu UI phải về 280px; bản cuối cả 360/411dp qua. Lượt 3 PhaseFour hồi quy phía trên có trước phần bổ sung scroll này; hai ca PhaseFive cuối kiểm lại navigation đến sân trên bản mới.

Chrome bắt CTA poster thừa margin kế thừa và legend trắng trên nền sáng, đã sửa CSS. Console bắt ảnh logo mới dùng nhầm trường logoImage không có bounds của court renderer; đã tách teamBadgeUrl, giữ artwork cũ và thêm assertion contract vào host test. Không nới assertion để che lỗi. Emulator có hộp **System UI isn't responding** trong lượt đầu; đã chọn Wait và chạy lại, không nhận là lỗi app đã được sửa.

**Chưa thử trên Samsung thật**, chưa đo FPS/heap/GPU hoặc kiểm process death, chưa duyệt thủ công mọi đội/mọi hướng màn/font scale. Đã kiểm recreate/navigation/CTA trong emulator, không suy ra đã có nghiệm thu thẩm mỹ của người dùng. Bộ kiểm scale và hồ sơ P0 cũ vẫn cần theo dõi riêng. Lịch/giá/vé là mô phỏng. Dừng Phase 5, chờ duyệt; không có vấn đề phạm vi cần xin phép thêm.

### File tạo/sửa trong Phase 5

- Java: MainActivity; state/BrowseNavigation (mới), ArenaSelectionViewModel; ui/arena/BrowseController (mới), MatchPoster (mới), MatchPickerController, ArenaPreviewLoader.
- XML/resources: layout/browse_shell, calendar_screen và values/browse_styles (mới); activity_main cả dọc/ngang, match_card, match_filters, strings.
- Assets/tools: assets/logos/30 PNG + SOURCES.json (mới), tools/download-team-logos.py (mới). HTML: index.html/mobile.js/test-preview.cjs/README; browse.css và team-logos.js (mới).
- Tests: BrowseNavigationTest và PhaseFiveInstrumentedTest (mới); MatchCalendarInstrumentedTest, PhaseFourInstrumentedTest, ArenaPreviewInstrumentedTest điều chỉnh thao tác qua màn detail mới, giữ assertion nghiệp vụ.
- Tài liệu: PROGRESS.md, AI_LOG.md, ROADMAP.md, DESIGN.md. Những file khác đang dirty từ trước được giữ nguyên.

Commit đề xuất sau review: `feat: add NBA match discovery and detail navigation`. AI không commit/push.

Cập nhật: 2026-11-25 (Asia/Saigon).

## Tóm tắt

Người dùng đã giao nâng cấp màn sơ đồ Phase 3 và Phase 4 ngày 2026-11-25. **Đã triển khai chọn/bỏ nhiều ghế, đổi ghế có hủy, lọc tầng/khu, Bottom Sheet, góc nhìn mô phỏng và ViewModel giữ state khi xoay.** Header/theme lấy từ homeTeamId của trận mẫu đang xem. Build/unit/lint và test APK compile đạt: 65 JVM tests, lint 0 lỗi/26 cảnh báo. Chưa chạy test Android hoặc nghiệm thu Samsung do ADB không có thiết bị. Giữ nguyên dữ liệu và thiết kế 30 đội/626.904 ghế mô phỏng; chưa làm đặt vé/thanh toán, không commit/push. Các mục trước là lịch sử; bằng chứng Phase 4 ở cuối file.

## Cấu trúc Android

```text
nba-tickethub/
├── AGENTS.md
├── docs/
│   ├── REQUIREMENTS.md
│   ├── ROADMAP.md
│   └── PROGRESS.md
├── app/
│   ├── build.gradle.kts
│   ├── .gitignore
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/nbatickethub/MainActivity.java
│       │   ├── res/
│       │   └── keepRules/rules.keep
│       ├── test/java/com/example/nbatickethub/ExampleUnitTest.java
│       └── androidTest/java/com/example/nbatickethub/ExampleInstrumentedTest.java
├── gradle/
│   ├── libs.versions.toml
│   ├── gradle-daemon-jvm.properties
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── .gitignore
└── local.properties (cấu hình riêng máy, được ignore)
```

Có các thư mục cục bộ `.gradle/` và `.idea/`. `MainActivity` thiết lập edge-to-edge và hiển thị layout có dòng `Hello World!`. Chưa thấy xử lý nghiệp vụ, tầng dữ liệu hoặc tích hợp backend trong mã hiện tại.

## Git — khảo sát Phase 0, trước khi repository xuất hiện

| Kiểm tra | Kết quả |
| --- | --- |
| `git --version` | Git 2.55.0.windows.2 |
| `.git` tại thư mục gốc | Không có |
| `git status --short --branch` | Thất bại: `fatal: not a git repository (or any of the parent directories): .git` |
| `git remote -v` | Cùng lỗi chưa phải repository |
| Branch, remote, lịch sử và file tracked | Chưa xác định được |

Ở thời điểm khảo sát Phase 0, AI không chạy `git init`, `git add`, commit hoặc push; chưa thể xác định tracked/untracked vì chưa có repository. Trạng thái Git mới ở cuối Phase 1 được ghi riêng bên dưới.

## Cấu hình đã đọc

| Hạng mục | Giá trị khai báo/quan sát |
| --- | --- |
| Tên dự án / module | `Nba TicketHub` / `:app` |
| Ngôn ngữ và UI hiện có | Java, Android Views/XML |
| Namespace / application ID | `com.example.nbatickethub` |
| minSdk / compileSdk / targetSdk | 24 / 37 / 37 |
| Phiên bản app | versionCode 1, versionName 1.0 |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0; có JAR, scripts và SHA-256 distribution trong properties |
| Java source / target | 11 / 11 |
| Gradle daemon JVM yêu cầu | 25, theo `gradle-daemon-jvm.properties` |
| Java từ terminal | OpenJDK 25.0.3; JAVA_HOME trỏ tới JBR của Android Studio |
| Android SDK cục bộ | Đường dẫn trong local.properties tồn tại, có platform `android-37.0` |
| Kho dependency | Google, Maven Central; plugin có thêm Gradle Plugin Portal |
| Quản lý dependency | Version catalog `gradle/libs.versions.toml` |
| Dependency ứng dụng | Activity KTX, AppCompat, ConstraintLayout, Material |
| Dependency test | JUnit 4, AndroidX JUnit, Espresso |
| Release | Có khai báo optimization và packageScope trong build script |
| Manifest | Một launcher Activity exported; có cấu hình backup và data extraction; chưa khai báo quyền mạng |

Java source 11 và JVM chạy Gradle 25 là hai cấu hình khác nhau; chưa có bằng chứng đây là lỗi. Chưa xác minh tương thích AGP/Gradle/dependency hoặc khả năng resolve artifact. Không tự đổi phiên bản hay package ID. Dependency KTX đang có trong template dù mã ứng dụng là Java; chưa thay đổi khi chưa cần.

## Rà soát `.gitignore`

- Có sẵn: cache Gradle, local.properties, một số file IDE, output build, capture và output native build.
- Đã bổ sung ở gốc: toàn bộ `.idea/`, cache Kotlin, `build/` ở mọi cấp, APK/AAB, heap dump, keystore (`*.jks`, `*.keystore`) và `.env`/`.env.*`; cho phép `.env.example` chỉ chứa giá trị mẫu.
- Giữ nguyên `app/.gitignore`; giữ các quy tắc IDE cũ để hạn chế chỉnh sửa không cần thiết.
- Gradle Wrapper, version catalog và cấu hình daemon JVM không bị chủ ý ignore; cần giữ để tái tạo môi trường.
- Ignore không thay thế việc kiểm tra bí mật trước khi đưa file lên Git, và không tự loại file đã tracked khi repository được thiết lập sau này.

## Công việc và bằng chứng — snapshot Phase 0–1

| Hạng mục | Trạng thái | Bằng chứng / giới hạn |
| --- | --- | --- |
| Khảo sát cấu trúc Android | Đã kiểm tra | Đã đọc settings, build scripts, catalog, manifest, activity, layout và test mẫu |
| Kiểm tra Git | Đã kiểm tra | Hai lệnh Git báo chưa phải repository |
| Tạo 4 file tài liệu | Đã tạo, chờ duyệt | AGENTS, REQUIREMENTS, ROADMAP, PROGRESS |
| Ghi yêu cầu chính thức | Đã đối chiếu nguồn trong Phase 1 | Đọc đủ 5 trang PDF; REQ-01–18, rubric và điểm khác nhau về số đối tượng đã ghi trong REQUIREMENTS |
| Kiểm tra cấu hình | Đã kiểm tra tĩnh | Có Wrapper, Java và SDK; chưa xác minh build |
| Bổ sung `.gitignore` | Đã chỉnh | Chỉ bổ sung quy tắc loại file cục bộ/output/bí mật |
| Gradle Sync / assembleDebug | Chưa chạy | Chưa có bằng chứng build thành công |
| Unit test / lint / instrumentation | Chưa chạy | Hai test hiện có là test mẫu, chưa chứng minh chức năng |
| Chạy app trên thiết bị/emulator | Chưa chạy | Chưa có bằng chứng runtime |
| Triển khai nghiệp vụ | Chưa thực hiện | Đúng phạm vi người dùng yêu cầu |
| Commit / push | Chưa thực hiện | Chưa có repository; người dùng chưa yêu cầu |

## Phase 1 — thiết kế hệ thống (2026-11-24)

| Công việc | Kết quả thực tế | Giới hạn |
| --- | --- | --- |
| Đọc AGENTS và tài liệu hiện có | Đã đọc cả quy tắc AI Usage Logging được bổ sung | Không tự coi nội dung file là người dùng đã review thiết kế |
| Đọc đề chính thức | Trích xuất text 5 trang; render bằng Windows.Data.Pdf và xem đủ 5 ảnh trang | Đối chiếu tài liệu, không phải kiểm thử ứng dụng |
| Phân tích rubric | Ghi 18 mã yêu cầu và trọng số 25/25/20/15/10/5 | Không khẳng định đã đạt điểm |
| Thiết kế | DESIGN có P0/P1, kiến trúc/package, model/quan hệ, màn/luồng, Matrix/gesture/hit-test/state, nguồn dữ liệu và test matrix | Toàn bộ là đề xuất, chưa được duyệt hoặc triển khai |
| Kế hoạch | ROADMAP theo phase, lịch một tuần tương đối và commit message dự kiến | Chưa biết ngày bắt đầu/hạn nộp, chưa có commit thật |
| AI log | Ghi prompt, phần AI hỗ trợ, file đổi, hạn chế và trạng thái quyết định | Không ghi nhận sinh viên đã review/hiểu/kiểm thử |
| Git ở đầu phase | `git status --short --branch` báo chưa phải repository | Đây là quan sát trước khi `.git` xuất hiện trong phiên |
| Git ở cuối phase | `git status`: `No commits yet on main`; origin fetch/push là `https://github.com/m1hdat/nba-tickethub.git`; `git ls-files` rỗng | `.git` xuất hiện trong lúc làm tài liệu, không do AI khởi tạo. Chưa có commit/staged file; chưa kiểm chứng remote online hoặc quyền truy cập |

Phạm vi file tài liệu thay đổi Phase 1: tạo `docs/DESIGN.md`, `docs/AI_LOG.md`; cập nhật `docs/REQUIREMENTS.md`, `docs/ROADMAP.md`, `docs/PROGRESS.md`. Không sửa AGENTS, `.gitignore`, application code hoặc cấu hình build.

### Kiểm chứng tài liệu và phạm vi thay đổi

- Đã đọc text và ảnh của đủ 5 trang nguồn; rubric trang 4 xác nhận 150–250 đối tượng, trong khi mục 2.1/checklist ghi 50–250. Chọn 200 là đề xuất bao phủ cả hai.
- Kiểm tra tự động đạt: 6 file Markdown (AGENTS + 5 file docs) có UTF-8 và code fence hợp lệ; 15 link cục bộ tồn tại; REQ-01–18 có truy vết trong DESIGN. So sánh SHA-256 40 file mã ứng dụng/Gradle/ignore/AGENTS trước và sau khi ghi tài liệu: không thay đổi, không thêm/bớt file trong tập kiểm tra.
- Tính thử số học cho một ví dụ world→screen→world và zoom giữ tâm: đạt. Đây chỉ là đối chiếu công thức trong tài liệu bằng Python, không phải test Matrix Android hoặc test ứng dụng.
- Chưa chạy Gradle Sync, build, unit test, lint, instrumentation, emulator/device, gesture test hay performance profiling. Test matrix trong DESIGN chỉ là kế hoạch.
- Chưa có review hoặc phê duyệt của người dùng cho Phase 1; không có kết quả nghiệm thu application.

## Điểm cần xác nhận tiếp theo

- Review [DESIGN.md](DESIGN.md), quyết định D-01–D-07: loại vị trí, scope checkout, dữ liệu/asset, fixture/tiền, kiến trúc/package, filter-focus và lịch/repository.
- Xác nhận dùng origin `m1hdat/nba-tickethub`; hiện branch `main` chưa có commit, chưa có file tracked và chưa kiểm tra remote online.
- Chỉ sau khi người dùng thống nhất thiết kế mới bắt đầu Phase 2. Khi được làm tiếp, ghi lệnh/kết quả môi trường thật; không suy ra build thành công từ cấu hình tĩnh.

Commit message đề xuất cho tài liệu Phase 1: `docs: define NBA ticket purchasing system design and phase 1 plan`. **AI không chạy init/add/commit/push.** File untracked có cả nền dự án và PDF đã có trước thay đổi tài liệu của phase; không coi toàn bộ untracked là phần AI mới tạo.

## Đối chiếu thiết kế với AGENTS mới — 2026-11-24

- Nhiệm vụ thực tế: đối chiếu lại DESIGN với quy định hiện hành, tập trung ArenaView/Canvas. Đây là rà soát tài liệu trong Phase 1, không mở phase triển khai.
- Đã đọc AGENTS mới, REQUIREMENTS, ROADMAP, PROGRESS, DESIGN và AI_LOG. Không sửa AGENTS hoặc tự coi các quyết định D-01–D-07 là đã được người dùng duyệt.
- Kết luận: thiết kế cũ phù hợp về hướng; cần viết tường minh `ArenaView extends View`, `onDraw(Canvas)`/Paint, không ảnh sơ đồ tĩnh và test tọa độ/hit-test/selection bắt buộc khi triển khai.
- Đã bổ sung DESIGN mục 6.0: hợp đồng một Canvas, renderer hỗ trợ trên chính Canvas đó, ranh giới state/transform/hit-test và bảng 12 mục đối chiếu. Làm rõ đồng bộ palette/legend/filter và D-05 không mở lại lựa chọn công nghệ trái AGENTS.
- File thay đổi của nhiệm vụ này: `docs/DESIGN.md`, `docs/PROGRESS.md`, `docs/AI_LOG.md`. Không sửa application code, cấu hình build, đề gốc, REQUIREMENTS hoặc ROADMAP; kế hoạch chưa có thay đổi được xác nhận.
- Kiểm chứng đã chạy bằng Python: 6 file Markdown có UTF-8/code fence/bảng hợp lệ, 16 link cục bộ tồn tại; tập đường dẫn và SHA-256 của 42 file ngoài phạm vi không đổi (mã app, Gradle, AGENTS/ignore, REQUIREMENTS, ROADMAP, PDF). Không chạy Gradle/build/test/lint/runtime; chưa có ArenaView implementation để chứng minh tuân thủ bằng thực thi.
- Git đầu nhiệm vụ: `No commits yet on main`, các file dự án vẫn untracked; AI không init/đổi branch/add/commit/push.
- Chưa có người dùng phê duyệt hoặc nghiệm thu thiết kế; dừng để người dùng review. Commit message đề xuất: `docs: align ArenaView design with updated Canvas rules`.

## Cập nhật phạm vi toàn arena — 2026-11-24

- Người dùng đã xác nhận phạm vi toàn NBA Arena: court trung tâm, nhiều tầng/section/hàng và từng ghế; kiến trúc hỗ trợ hàng nghìn đến hàng chục nghìn ghế. 200 chỉ còn fixture kiểm thử ban đầu, không giới hạn sản phẩm cuối. Đây là quyết định phạm vi đã có thật, chưa phải phê duyệt tất cả giải pháp kỹ thuật.
- Đã sửa DESIGN/ROADMAP theo hierarchy Arena→Level→Section→Row→Seat, schema không khóa số lượng, zoom theo kích thước ghế, LOD/culling/index bắt buộc, worker/version/cache và chiến lược kiểm tra 200/1k/10k/30k/50k.
- Đã làm rõ sơ đồ/capacity/giá/status đều mô phỏng và metadata thực phải có nguồn/ngày, tách snapshot với live. Không có dữ liệu sân NBA thực nào được xác minh trong lượt này.
- Đã bổ sung đính chính vào chính mục đối chiếu trước trong AI_LOG: tuân thủ Canvas không chứng minh thiết kế 200 ghế đủ cho toàn arena. Giữ nguyên lịch sử prompt và kết quả kiểm tra cũ.
- Phạm vi file sửa: DESIGN, ROADMAP, AI_LOG và PROGRESS. Không sửa code, build, AGENTS, REQUIREMENTS hoặc PDF; con số 200 trong REQUIREMENTS được DESIGN giải thích là phương án fixture rubric ban đầu, không yêu cầu trần sản phẩm.
- Cần làm rõ cách nộp full-arena với giảng viên do rubric gốc ghi 150–250 đối tượng; không tự coi con số giới hạn được thay bằng quy mô lớn. Lịch một tuần cần đánh giá lại; không giảm scope về một khu 200 để vừa lịch.
- Kiểm chứng bằng Python đạt: 6 Markdown file có UTF-8/code fence/bảng hợp lệ, 16 link cục bộ tồn tại, đủ REQ-01–18 và D-01–D-09; kiểm tra bỏ trần zoom 8×fit/đường hit-test tuyến tính/bố cục 200 làm giới hạn trong DESIGN. Tập đường dẫn và SHA-256 41 file mã/cấu hình/nguồn ngoài phạm vi không đổi. Chưa triển khai/test generator/index/LOD hoặc chạy Android/build/lint/benchmark; chưa có kết quả quy mô lớn được chứng minh.
- Git đầu nhiệm vụ: main chưa có commit; AI không init/add/commit/push. Dừng ở tài liệu để người dùng review D-01–D-09; không hỏi lại phạm vi toàn arena đã chốt.
- Commit message đề xuất: `docs: expand ArenaView design to full arena and scalable seat rendering`.

## Phase 2 — Project Foundation & Data Model (2026-11-24)

Trạng thái: **Đã triển khai phần code trong phạm vi giao; kiểm tra JVM đạt; Android build chưa đạt trong môi trường hiện tại; chưa được người dùng review/nghiệm thu.** Không tự chuyển Phase 3.

### Model và luồng đọc

- `Team`, `Game`: đội/trận demo; Game tham chiếu hai đội và arena, có mô tả thời gian mô phỏng.
- `Arena → ArenaLevel → Section → SeatRow → Seat`: hierarchy vật lý độc lập inventory. Arena có world/court bounds; level/section/row có footprint vành khuyên; Seat có ID, rowId, số vị trí, kind và geometryIndex, không chứa giá hoặc trạng thái theo trận.
- `GameSeat`: thông tin offer/vé theo khóa (gameId, seatId), gồm Money, baseStatus và provenance. Đây chưa phải vé đã mua/Booking/My Tickets. Cùng Seat có giá/trạng thái khác nhau ở hai trận.
- `WorldRect`, `AnnularSector`, `SeatGeometry`: hình học logic Java thuần, không Canvas/Matrix/screen coordinates. SeatGeometry giữ bốn đỉnh bất biến; compiler mock hiện sinh rect, validator kiểm được cả quad xoay.
- `Money` lưu long minor units và mã tiền; giá mock nhân hệ số từng trận bằng số nguyên, làm tròn half-up, phát hiện overflow. `SeatStatus` chỉ có AVAILABLE/BOOKED/LOCKED; chưa có selection state.
- `DataProvenance` phân biệt MOCK/REAL_SNAPSHOT/LIVE_VERIFIED. Reader mock chỉ chấp nhận MOCK; toàn bộ sơ đồ/sức chứa/lịch/giá/inventory hiện tại là dữ liệu tổng hợp, không có nguồn NBA thực đã được xác minh.
- `ArenaDataset` giữ map ID, flat seat order, geometry và inventory bất biến; constructor chỉ trả về khi validator đạt. Mảng đỉnh được clone; collection ngoài không sửa được dữ liệu.

Luồng blocking (chỉ gọi trên worker): `assets/mock/*.json → AndroidAssetSource → MockArenaRepository → StrictJson → MockArenaJsonReader → ArenaGeometryCompiler → ArenaDataset/ArenaDataValidator`.

`AndroidAssetSource` chỉ giữ AssetManager và chặn gọi trên main thread. Repository nhận AssetSource để unit test không phụ thuộc Android; đóng stream kể cả khi lỗi, báo tên asset và từ chối path traversal/UTF-8 lỗi. Phase này chưa nối repository vào MainActivity; UI template giữ nguyên. Executor/UI state sẽ được nối khi có nhiệm vụ sau, không đọc assets trong onDraw.

### JSON và hình học toàn arena

- Manifest v1 có provenance, arena/court, teams, games và mockInventory từng trận, levels, sections; mỗi section có angular span, rowCount, seatsPerRow và giá nền mock. Dữ liệu hình học/ghế được sinh xác định theo version, ID và seed, không khai báo tay hàng chục nghìn ghế.
- Compiler tạo các vành tầng không chồng nhau quanh court trung tâm, nhiều section với khoảng cách góc, row radial ranges, seat ID riêng và tọa độ world. World units là đơn vị mô phỏng, không phải kích thước đo tại sân NBA.
- Validator kiểm ID trùng, FK, hai đội khác nhau, schema version, section/row/range/geometryIndex, thứ tự hàng, hierarchy containment, số ghế/geometry, quad hợp lệ, shape chồng nhau/đè court, inventory đầy đủ, currency theo trận và giá hợp lệ.
- Private grid/SAT trong validator chỉ phát hiện hình học chồng lấn; chưa cung cấp query touch/viewport hay ArenaSpatialIndex cho UI. Không triển khai hit-testing tương tác, pan/zoom hoặc chọn ghế.
- Không có giới hạn domain 200. Budget tài nguyên mặc định: 100.000 vị trí, 500.000 offers, manifest tối đa 1.048.576 ký tự/depth 64. Seat/offer budget truyền được qua constructor; số lượng vượt budget bị báo lỗi trước cấp phát lớn, không bị cắt âm thầm. Budget không phải sức chứa NBA thực hoặc giới hạn schema.
- StrictJson dùng Java chuẩn để giữ nguyên Gradle/dependency và kiểm tra cùng parser trên Android/JVM; xử lý số chính xác, escape/Unicode, từ chối duplicate key/trailing content/syntax lỗi. Chỉ dùng cho manifest mock v1 đang có; tích hợp provider thật cần nhiệm vụ riêng.

| Manifest / test | Tầng | Section | Hàng | Tổng vị trí | Ghế ngồi | Vị trí đứng | Trận |
| --- | --- | --- | --- | --- | --- | --- | --- |
| arena-small.json | 3 | 20 | 40 | 200 | 190 | 10 | 2 |
| arena-10k.json | 3 | 20 | 200 | 10.000 | 9.500 | 500 | 2 |
| arena-30k.json | 3 | 20 | 600 | 30.000 | 28.500 | 1.500 | 2 |
| Test biến rowCount từ 30 lên 50 của manifest 30k | 3 | 20 | 1.000 | 50.000 | 47.500 | 2.500 | 2 |

50k chỉ là cấu hình phát sinh trong unit test, chưa tạo asset thứ tư. Tất cả profile dùng cùng reader/compiler/validator. Kết quả load/validate quy mô lớn không chứng minh frame time hoặc hit-testing/rendering trên Android.

### File tạo mới và thay đổi

Prefix mã chính: `app/src/main/java/com/example/nbatickethub/`. Có **25 file Java mới**, chỉ trong model/data/geometry; không tạo package state/ui rỗng.

| Thư mục dưới prefix | File mới |
| --- | --- |
| model/ | Team.java, Game.java, Arena.java, ArenaLevel.java, Section.java, SeatRow.java, Seat.java, GameSeat.java |
| model/ | Money.java, SeatStatus.java, PositionKind.java, DataProvenance.java, WorldRect.java, AnnularSector.java, SeatGeometry.java, ModelChecks.java |
| data/ | ArenaDataset.java, ArenaDataValidator.java, ArenaRepository.java, AssetSource.java, AndroidAssetSource.java |
| data/json/ | StrictJson.java |
| data/mock/ | MockArenaJsonReader.java, MockArenaRepository.java |
| geometry/ | ArenaGeometryCompiler.java |

Các file còn lại:

- `app/src/main/assets/mock/arena-small.json`, `arena-10k.json`, `arena-30k.json` (3 manifest mới).
- `app/src/test/java/com/example/nbatickethub/data/ModelTest.java`, `JsonParsingTest.java`, `ArenaDataTest.java`, `RepositoryTest.java`, `TestAssets.java` (4 test class + 1 helper mới).
- `tools/test-foundation.ps1` (runner kiểm tra JVM dự phòng, output dưới `.gradle/`, không thay APK/Gradle verification).
- Cập nhật `docs/PROGRESS.md`, `docs/AI_LOG.md`, `docs/ROADMAP.md` theo tiến độ và giới hạn Phase 2 được giao.

Không sửa MainActivity/XML/manifest, Java/SDK/AGP/Gradle/dependency, AGENTS/REQUIREMENTS/DESIGN hoặc PDF. `docs/sources/` đã untracked từ đầu lượt, không phải file AI mới tạo trong Phase 2. Git đầu lượt: main theo origin/main, HEAD `a4e6788`, có 3 commit trước đó; AI không tạo các commit này.

### Kiểm tra thực tế

| Kiểm tra / lệnh | Kết quả thực tế | Giới hạn |
| --- | --- | --- |
| `./gradlew.bat --offline --no-daemon assembleDebug testDebugUnitTest lintDebug` | Lần đầu không tạo được lock tại C:\\.gradle | Chưa tới compile |
| Wrapper với GRADLE_USER_HOME trong workspace và cache dependency có sẵn chỉ đọc | Qua cấu hình plugin sau khi sửa đường dẫn GRADLE_RO_DEP_CACHE; còn thiếu AAPT2 artifact offline | Không thay Gradle files; không coi configuration là build đạt |
| Wrapper dùng binary AAPT2 đúng 9.4.1-15978811 đã có trên máy, cache/user-home trong workspace và tắt configuration-cache qua CLI | Lượt cuối `BUILD FAILED`, task `:app:compileDebugJavaWithJavac`: `AccessDeniedException` đối với SDK platform android-37.0/android.jar; lượt trước còn báo core-for-system-modules.jar | Dừng trước APK và Gradle test/lint; AAPT2 override là thử nghiệm tạm thời, không ghi vào cấu hình |
| Java compile `--release 11 -encoding UTF-8 -Xlint:all` qua tools/test-foundation.ps1 | Đạt cho 25 file Java mới; AndroidAssetSource compile riêng với bản sao SDK jar cục bộ | Không phải DEX/APK hoặc runtime Android |
| JUnit 4.13.2 qua tools/test-foundation.ps1 | **OK (31 tests)**: 30 test mới + 1 ExampleUnitTest cũ; lượt cuối 1.644 giây do JUnit báo | Chưa chạy Gradle test task; test mẫu không chứng minh nghiệp vụ |
| Unit test quy mô lớn | Đọc/validate 10k, 30k và 50k vị trí đạt; so inventory/physical seats, deterministic ID/geometry/status, immutable data, dữ liệu lỗi và stream handling | Chưa benchmark render/FPS/touch/memory trên thiết bị |
| `git diff --check`, kiểm tra phạm vi, UTF-8/JSON/link | Đạt: 6 Markdown file/17 link cục bộ hợp lệ, 3 JSON parse được và gắn MOCK; 25 Java mới/5 file test-helper/runner không lỗi UTF-8 hoặc trailing whitespace; SHA-256 của 35 file được bảo vệ không đổi | Chưa có người dùng review/nghiệm thu; Git chỉ cảnh báo chuyển LF→CRLF theo cấu hình sẵn có, không phải lỗi diff |

Lệnh JVM runner đã thực sự chạy (PowerShell tại root):

```powershell
powershell -NoProfile -File tools/test-foundation.ps1 `
  -DependencyCacheRoot C:/Users/Dell/.gradle/caches/modules-2/files-2.1 `
  -AndroidJarPath C:/Users/Dell/AppData/Local/Android/Sdk/platforms/android-37.0/android.jar
```

Runner sao chép JUnit/Hamcrest/SDK jar được dùng sang `.gradle/foundation-check` để tránh lỗi truy cập jar bên ngoài workspace. Một lần javac đọc trực tiếp JUnit cache báo AccessDenied trong compiler cleanup; đã khắc phục runner bằng bản sao cục bộ và chạy lại sạch. Không sửa JDK/SDK hoặc quyền máy.

Lệnh Gradle cuối sử dụng các biến môi trường và cờ tạm thời dưới đây; log cục bộ nằm tại `.gradle/phase2-gradle-final.log`:

```powershell
$env:GRADLE_USER_HOME = "$PWD/.gradle/phase2-home"
$env:GRADLE_RO_DEP_CACHE = 'C:/Users/Dell/.gradle/caches'
$env:ANDROID_USER_HOME = "$PWD/.gradle/android-user-home"
$env:JAVA_TOOL_OPTIONS = "-Duser.home=$PWD/.gradle/runtime-home"
./gradlew.bat --offline --no-daemon --no-configuration-cache `
  "-Pandroid.aapt2FromMavenOverride=$PWD/.gradle/phase2-tools/aapt2.exe" `
  assembleDebug testDebugUnitTest lintDebug
```

Các đường dẫn cache/SDK ở trên là môi trường kiểm tra hiện tại, không phải cấu hình cần commit. Binary AAPT2 và Wrapper distribution đã có trên máy được sao chép vào `.gradle/` cho lượt kiểm tra này; thư mục này bị ignore. Chưa có APK được xác minh, chưa chạy emulator/device hoặc connectedDebugAndroidTest.

### Việc còn lại trước Phase 3

- Người dùng review code/model/manifest và kết quả Phase 2. Chưa ghi nhận người dùng đã đọc, hiểu, tự test hoặc nghiệm thu.
- Chạy lại Gradle assembleDebug/testDebugUnitTest/lintDebug trong môi trường truy cập SDK bình thường, xử lý lỗi nếu có; kết quả JVM không thay thế việc này.
- Giữ ArenaView, Canvas/LOD/culling, spatial index tương tác, Matrix/pan/zoom/hit-test/selection, Booking, Smart Seat Finder và My Tickets chưa triển khai theo giới hạn giao việc.
- Commit message đề xuất: `feat: add arena data foundation and validated mock assets`. AI không stage/commit/push.

## Review Phase 2 và khảo sát nguồn — 2026-11-25

- AI đã review source/data/compiler/validator/test và tài liệu; chạy lại JVM runner: **31 test đạt** (30 mới + 1 mẫu), JUnit báo 1.773 giây. AndroidAssetSource chỉ compile, chưa chạy trên Android.
- Phát hiện validator P2 đã tái hiện bằng probe riêng: bốn đỉnh quad đều ở trong row nhưng cạnh có trung điểm bán kính 339.899961 < innerRadius 340; ArenaDataset vẫn nhận. Chi tiết và vị trí code tại [SOURCES.md](SOURCES.md). Chưa sửa code hoặc thêm regression test trong nhiệm vụ review này; chưa kết luận mock assets hiện hành sai.
- Build Android chưa được xác minh. Lượt này không chạy lại Gradle; chỉ đọc lại log Phase 2 báo AccessDeniedException ở SDK jar. Không ghi test JVM là APK/runtime đạt.
- Tạo SOURCES: nguồn primary, giấy phép, API Java/Views/XML, điều kiện SDK/JDK, ưu tiên theo phase và các nguồn chưa xác minh đủ. ArenaView vẫn tự triển khai Canvas/Paint/Matrix; không thư viện renderer thay thế. Không import dataset, code bên ngoài hoặc dependency mới.
- File sửa/tạo trong lượt: `docs/SOURCES.md`, `docs/AI_LOG.md`, `docs/PROGRESS.md`. Giữ nguyên application/test/manifest/build/catalog/assets/runner và roadmap/design. Probe nằm ở `.gradle/phase2-review/`, không phải Phase 3.
- Kiểm tra cuối đạt: 7 Markdown file có UTF-8/code fence/bảng hợp lệ, 26 link cục bộ tồn tại; SOURCES có 17 mục nguồn. SHA-256/tập đường dẫn 73 file mã/test/assets/config/runner/tài liệu thiết kế và roadmap ngoài phạm vi không đổi; git diff --check đạt, staged diff rỗng. Chưa có review/nghiệm thu hoặc quyết định chọn thư viện cụ thể từ người dùng.
- Commit message đề xuất: `docs: review phase 2 and catalog licensed reference sources`. AI không stage/commit/push; chưa chuyển Phase 3.


## Phase 3A — dữ liệu đa sân và Canvas preview, 2026-11-25

### Đã thực hiện và phạm vi

- Đọc AGENTS, REQUIREMENTS, DESIGN, ROADMAP, PROGRESS, SOURCES và source/test/config; kiểm tra Git `main...origin/main`. Chạy lại nền 31 test trước sửa: đạt (2.217 giây qua runner JVM). Không suy ra người dùng đã review Phase 2 từ việc giao nhiệm vụ mới.
- Sửa lỗi containment đã ghi ở review trước; thêm regression đúng quad có edge đi vào inner hole. Không triển khai hit-testing touch.
- Catalog JSON ba sân, source identity CC0 tách MOCK geometry; layout khác nhau ở bowl shape, tỷ lệ, tầng, section/row density, gap và court angle mô phỏng. MSG 42 section/606 hàng/16.908 ghế; Chase 34/576/17.584; Crypto 50/656/19.056. Không coi số ghế này là capacity thật. Chỉ ba sân khả dụng, catalog/renderer không hard-code giới hạn 3/200; test 30 entries là profile tổng hợp chỉ cho kiểm thử cấu trúc.
- Worker đọc/validate/generate/project geometry bất biến và cache Path; ArenaView tự vẽ full court + stands/rows/quads/status bằng Canvas/Paint. onDraw không I/O, không sinh hình học hoặc object theo ghế. Chưa có LOD/culling/camera Matrix/touch/selection nghiệp vụ.
- Launcher MainActivity dùng preview XML dọc/ngang, Spinner, tên đội, counts, legend và nhãn mô phỏng. Reset disabled ghi 3B, debug ghế ghi 3C. Giữ venue ID qua recreation; loader có cancel/version guard/lifecycle close. Kiểm chứng runtime vẫn chưa diễn ra.
- Không thêm dependency, đổi Gradle/SDK/Java cấu hình dự án hoặc sửa AndroidManifest. Không WebView/ảnh sơ đồ/logo/per-seat View; không nhập mã vendor.

### File tạo/thay đổi

Đường dẫn Java dưới `app/src/main/java/com/example/nbatickethub/`:

- Sửa `MainActivity.java`, `data/ArenaDataValidator.java`.
- Tạo `model/ArenaProfile.java`, `data/ArenaCatalog.java`, `data/ArenaCatalogReader.java`, `geometry/ArenaScene.java`, `geometry/ArenaSceneCompiler.java`.
- Tạo `ui/arena/ArenaView.java`, `ui/arena/ArenaRenderData.java`, `ui/arena/ArenaPreviewLoader.java`.
- Assets mới: `app/src/main/assets/venues/catalog.json` và `app/src/main/assets/mock/{msg,chase,crypto}.json`. Các fixture Phase 2 giữ nguyên.
- Sửa `app/src/main/res/layout/activity_main.xml`, `app/src/main/res/values/strings.xml`; tạo `layout-land/activity_main.xml`, `drawable/preview_selector.xml`, `values/preview_colors.xml`.
- Sửa `app/src/test/java/com/example/nbatickethub/data/ArenaDataTest.java`; tạo `ArenaPreviewDataTest.java` cùng package.
- Tạo `app/src/androidTest/java/com/example/nbatickethub/ArenaPreviewInstrumentedTest.java` (hai ca mới, chưa chạy thiết bị).
- Tạo `tools/generate-preview-assets.py`; mở rộng runner có sẵn `tools/test-foundation.ps1` để chạy test preview. `tools/` và `docs/sources/` đã là untracked từ đầu lượt; không xóa hoặc ghi đè các nguồn đề của người dùng.
- Cập nhật `docs/DESIGN.md`, `docs/ROADMAP.md`, `docs/PROGRESS.md`, `docs/SOURCES.md`, `docs/AI_LOG.md`. Log/cache/SDK copy/build mirror ở `.gradle/` bị ignore, không đưa vào commit.

### Kiểm chứng thực tế

| Kiểm tra | Kết quả quan sát | Giới hạn |
| --- | --- | --- |
| JVM runner sau sửa | `OK (36 tests)`; lượt cuối 2.821 giây, gồm kiểm tra cạnh projected quad trong row | Java thuần, không phải UI |
| Wrapper `assembleDebug testDebugUnitTest assembleDebugAndroidTest` | **BUILD SUCCESSFUL**, lượt cuối 53 giây; 67 task, 8 executed/59 up-to-date | Trong `.gradle/phase3a-project`, cùng source, chỉ local SDK path/cache/AAPT2 override khác do sandbox |
| Gradle unit XML reports | 36 tests, 0 failures/errors/skipped; 6 suite; regression validator và ba venue dataset đạt | 35 test foundation/preview + 1 test mẫu; không bao gồm instrumented |
| APK ứng dụng / APK test | Đã tạo `app-debug.apk` và `app-debug-androidTest.apk` trong mirror `app/build/outputs/apk/` | Build APK test không có nghĩa đã chạy test |
| Wrapper `lintDebug` | **Không chạy được lint analysis**: thiếu `com.android.tools.lint:lint-gradle:32.4.1`; offline cache thiếu; lượt online `Permission denied: getsockopt` khi tải POM từ Google Maven | Không có báo cáo lint đạt; không suppress lỗi hoặc đổi version để vượt kiểm tra |
| ADB `devices -l` | Lỗi fatal `Cannot mkdir '\.android': Permission denied` | Không liệt kê được thiết bị; không tuyên bố đã chạy hoặc xác minh không có thiết bị kết nối |
| Connected tests/UI/FPS | **Chưa chạy/chưa đo** | Chưa xác nhận bố cục đẹp, gesture, accessibility hoặc hiệu năng trên emulator/device |

Lượt build trước phát hiện gọi `WorldRect.width()/height()` không tồn tại; AI đã sửa dùng right-left/bottom-top và build lại đạt. Lượt combined có lint ban đầu dừng vì thiếu artifact; tách build/test APK để xác minh riêng. Lỗi truy cập SDK jar ở Phase 2 được tránh trong bản sao kiểm chứng bằng cách sao chép SDK jars/tools đã có vào workspace; không sửa SDK gốc hoặc `local.properties` gốc. Không coi đây là bằng chứng lệnh root plain chạy thành công trong sandbox.

Lệnh JVM:

```powershell
./tools/test-foundation.ps1 -JdkPath 'C:/Program Files/Android/Android Studio/jbr'
```

Lệnh Wrapper thực tế ở mirror (các biến môi trường chỉ trong process kiểm tra):

```powershell
$repoRoot = $PWD.Path
$mirror = Join-Path $repoRoot '.gradle/phase3a-project'
$env:GRADLE_USER_HOME = Join-Path $repoRoot '.gradle/phase2-home'
$env:ANDROID_USER_HOME = Join-Path $repoRoot '.gradle/android-user-home'
$env:JAVA_TOOL_OPTIONS = "-Duser.home=$repoRoot/.gradle/runtime-home"
# GRADLE_RO_DEP_CACHE không được đặt; dependencies có sẵn được copy vào cache writable.
& "$mirror/gradlew.bat" -p $mirror --offline --no-daemon --no-configuration-cache `
  "-Pandroid.aapt2FromMavenOverride=$repoRoot/.gradle/phase2-tools/aapt2.exe" `
  assembleDebug testDebugUnitTest assembleDebugAndroidTest
# lintDebug thử cả offline và online (bỏ --offline ở lượt online).
```

Log: `.gradle/phase3a-verified.log`, `.gradle/phase3a-lint.log`. Báo cáo JUnit: `.gradle/phase3a-project/app/build/test-results/testDebugUnitTest/`. APK preview: `.gradle/phase3a-project/app/build/outputs/apk/debug/app-debug.apk`. Mirror có settings/build/version catalog/Wrapper giống root; `local.properties` mirror trỏ `.gradle/sdk-mirror`. Không cần sao chép cấu hình kiểm chứng này vào dự án để Run từ Android Studio.

### Cách người dùng chạy và review

1. Mở **thư mục repository gốc** trong Android Studio. Giữ JDK/SDK/Gradle dự án đã chọn; Sync Gradle. Cần truy cập Google Maven để resolve lint artifact còn thiếu nếu chạy lint.
2. Device Manager → khởi động emulator API 24 trở lên (hoặc thiết bị thật), chọn module `app`, bấm Run. MainActivity launcher mở Arena Preview, không cần Intent đặc biệt.
3. Chờ counts hiện; lần lượt chọn MSG, Chase, Crypto. So sánh đường bao/tầng/gap/court angle và các counts ở trên; kiểm tra màu legend và nhãn SIM/*, court lines, section labels ở dọc/ngang. Xoay khi đang xem Crypto để xem có phục hồi đúng sân.
4. 3A là preview tĩnh: không kiểm tra pan/pinch/tap chọn ghế tại mốc này; Reset và seat debug đang ghi phase sẽ bổ sung. Ghi lại screenshot/nhận xét để quyết định trước 3B.
5. Ở môi trường truy cập SDK/network/device bình thường, chạy tại root:

```powershell
./gradlew.bat assembleDebug testDebugUnitTest lintDebug
./gradlew.bat connectedDebugAndroidTest
```

Chỉ chạy connected khi emulator/device khả dụng. AI chưa chạy lượt connected; việc hướng dẫn không phải bằng chứng người dùng đã làm.

**Điểm dừng:** chờ review giao diện và chấp nhận mức mô phỏng; còn thiếu lint/runtime inspection. Không tự triển khai 3B/3C/4, commit hoặc push. Đề xuất commit: `feat: add data-driven Canvas previews for three simulated NBA arenas`.

Kiểm tra cuối 3A: SHA-256 và tập đường dẫn **76 file source/assets/resource/test** trong mirror giống root; **9 file Gradle/catalog/Wrapper** giống root (chỉ local.properties mirror khác có chủ đích). Resource XML parse đạt; 7 Markdown file có fence cân bằng và 28 link cục bộ tồn tại; `git diff --check` đạt, staged diff rỗng. APK cuối 7.003.344 byte, SHA-256 `86a697e0ffb45c4152ec5d845d2c520753ac14bbe0050489022c07c4da1bd701`. Đây là kiểm tra artifact/source, không phải kiểm tra giao diện.


## Chẩn đoán treo emulator và HTML Preview — 2026-11-25

### Báo cáo người dùng và mức kết luận

Người dùng tự chạy ứng dụng trên Android Emulator và báo dialog **“Process system isn't responding”**. Đây là báo cáo runtime từ người dùng; AI chưa tự quan sát dialog hoặc tái hiện. Chưa có thời điểm chính xác so với boot/app launch/đổi sân, package gây ANR, stack hay system trace. **Chưa thể quy nguyên nhân cho ứng dụng, JSON, Canvas, GPU hoặc RAM; chưa tuyên bố đã sửa xong lỗi treo.** AI đã hỏi bổ sung thời điểm xuất hiện bằng câu hỏi tùy chọn, chưa nhận trả lời tại lúc ghi mục này.

### Kiểm tra đã thực hiện

| Hạng mục | Bằng chứng hiện tại | Kết luận/giới hạn |
| --- | --- | --- |
| Logcat | Chạy ADB devices và logcat system/events/crash, kể cả dùng Android user directory writable | Client lỗi `Cannot mkdir '\.android': Permission denied`; `.gradle/anr-logcat-attempt.txt` chỉ chứa lỗi công cụ, không phải Logcat thiết bị |
| Android Studio | Phát hiện cửa sổ project, thử đọc qua computer-use | Công cụ trả `Computer Use app approval timed out`; không đọc được Logcat UI. Không đổi quyền máy hoặc giả vờ đã thấy stack |
| IDE log lưu trên host | Thử tìm log, đọc thư mục Google dưới Local AppData | Bị AccessDenied; không kết luận “không có log” chỉ từ lỗi quyền |
| Emulator/config | Lúc kiểm tra có Studio/adb, không thấy process emulator/qemu; đọc config.ini/hardware-qemu.ini của Medium_Phone | Profile API 37 x86_64/4 core; config RAM 2.048 MB/GPU auto, **runtime config gần nhất RAM 4.096 MB/GPU host**. Không sửa cấu hình; chưa biết mức RAM trống hoặc lỗi driver; CIM memory cũng bị AccessDenied |
| JSON/main thread | MainActivity chỉ gọi loader; loader dùng single ExecutorService; AndroidAssetSource từ chối mở assets trên main Looper | Không tìm thấy đường JSON parsing/I/O main thread trong source. Catalog và arena load đều trên worker; instrumented test mới xác minh guard/worker/callback nhưng chưa chạy thiết bị |
| Generation/validation | Compiler tạo từng row/seat; scene projection tiền tính bất biến trên worker. Mock JSON là cấu hình gọn, không khai báo 20k seat records để parse trực tiếp | O(N) phần generation/projection; validator dùng broad-phase grid + SAT, chi phí theo candidate chứ không bảo đảm tuyến tính worst-case. JVM timings không thay Android profile |
| onDraw | Không JSON, sinh ghế/Path hay vòng request redraw; Paint/RectF/geometry cache | Vẫn vẽ toàn snapshot, O(số path + tổng độ phức tạp hình học + labels); ba drawPath lớn trước đây không có nghĩa công việc render O(1) |
| Allocation/invalidate | Không new object theo ghế trong onDraw; chỉ một điểm invalidate ở setRenderData | Không có invalidate loop/postDelayed/animation loop trong source. Bổ sung guard cùng snapshot; slow-draw log tối đa một lần/snapshot, có tạo string chẩn đoán ở nhánh chậm đó |
| Rủi ro tìm thấy | Bản cũ gộp toàn bộ ghế vào 3 Path trạng thái, hàng toàn sân vào 1 Path | Có khả năng chi phí tessellation/upload/texture lớn dù chuẩn bị trên worker. **Đây là giả thuyết/rủi ro render, không phải root cause ANR đã có stack xác nhận** |

Các nguồn Android primary và giới hạn áp dụng được thêm vào SOURCES mục 8. Không giảm số ghế, tắt validation, đổi SDK/Gradle, vô hiệu hóa hardware acceleration hoặc tự sửa AVD để né lỗi.

### Thay đổi trong tương tác này

- `geometry/SeatPathBatches.java`: nhóm theo section/status, tối đa **256 ghế mỗi Path**, không bỏ hay gộp ghế thành đại diện. Các snapshot có 155/138/187 batch tương ứng MSG/Chase/Crypto. Test chứng minh mỗi index xuất hiện đúng một lần, section/status đúng, số ghế không đổi.
- `geometry/ArenaOutlines.java`: sampling section/row và label point Java thuần dùng chung Android/HTML exporter. Không thay tọa độ ghế hoặc thuật toán projection.
- Sửa `ui/arena/ArenaRenderData.java`: Path hàng theo section; ghế theo bounded batches. Tất cả chuẩn bị trên worker, không dựng lại trong onDraw.
- Sửa `ui/arena/ArenaView.java`: vẽ các Path cache mới, bỏ invalidate khi snapshot không đổi, `Trace` section `ArenaView.draw`; warning tag `ArenaPipeline` khi CPU onDraw >32ms, tối đa một lần/snapshot. Warning là chẩn đoán, không phải FPS hay số đo toàn pipeline GPU.
- Sửa `ui/arena/ArenaPreviewLoader.java`: assert không chạy arena pipeline trên main Looper; trace stage `Arena.loadValidateGenerate`, `Arena.project`, `Arena.paths`; Logcat timing `loadValidateGenerateMs/projectMs/pathsMs`, worker name và batch count sau load. Không log mỗi ghế/frame.
- Sửa `ArenaPreviewDataTest.java`: thêm hai ca batch coverage/limits/status/section + cancellation/outlines. Sửa `ArenaPreviewInstrumentedTest.java`: thêm ca asset I/O guard, worker load, callback main và loại kết quả stale.
- Tạo `tools/java/ArenaPreviewExport.java`, `tools/export-arena-preview.ps1`, `tools/test-arena-preview.cjs`, `preview/arena-preview.template.html`, `preview/README.md`, `preview/.gitignore`; sinh `preview/arena-preview.html` khoảng 7 MB (artifact bị ignore).
- Cập nhật PROGRESS/AI_LOG theo yêu cầu; sửa bổ sung DESIGN/SOURCES để tài liệu pipeline và căn cứ rendering khớp code. Giữ các thay đổi Phase 3A/untracked có sẵn, không sửa model/dataset counts/giá/status đầu vào hoặc cấu hình Gradle.

### HTML Preview và tính đồng nhất

Mở trực tiếp [arena-preview.html](../preview/arena-preview.html) bằng Edge/Chrome/Firefox; không server/npm/CDN/mạng/emulator. Chọn sân, phóng đại rồi cuộn để xem ghế. Đây là công cụ review riêng, không thay Android Custom View/Canvas và không triển khai gesture/hit-testing của Android 3B/3C.

Exporter gọi **chính** repository/compiler/validator/scene/outlines/batches Java, xuất mọi seat ID, row/section, status và 8 tọa độ quad. HTML không tự sinh tọa độ bằng thuật toán JavaScript khác. Test kiểm SHA-256 nguồn Java/JSON và hash byte float32 của toàn geometry so với Java scene; kiểm ID/FK/status, mỗi ghế xuất hiện đúng một lần. Dữ liệu vẫn là hình học mô phỏng: MSG 16.908, Chase 17.584, Crypto 19.056, tổng **53.548** ghế. Không nêu đây là seating chart chính thức.

Sinh lại và kiểm tra khi đổi JSON/Java:

```powershell
./tools/export-arena-preview.ps1
node tools/test-arena-preview.cjs
```

`preview/arena-preview.html` chứa snapshot lớn, bị ignore để không commit bản sao hình học; template/exporter/test/README là nguồn cần quản lý. File đã tồn tại trong workspace để người dùng mở ngay.

### Kết quả kiểm tra thực tế

- JVM runner: **38 test đạt**, JUnit 2.640 giây (37 foundation/preview + 1 mẫu). Hai test mới không chỉ kiểm đếm, mà kiểm coverage/status/section của mọi ghế và hủy preparation.
- Export/Node verification: đạt cả **53.548 ghế**, SHA JSON/source/float32 geometry, batch coverage và script thật chạy với DOM/Canvas test double: đổi ba sân, zoom/reset/resize, coalesce requestAnimationFrame và không tự redraw khi idle. **Không phải browser screenshot, kiểm tra pixel/GPU hoặc FPS.** Browser access host không khả dụng; chưa kiểm tra trực quan trang bằng trình duyệt trong lượt này.
- Các số timing exporter dưới đây là **một lượt Java CLI trên host/JBR**, gồm JIT/thứ tự load khác nhau, không warmup/benchmark chuẩn; `jvmCliThread=main` là thread CLI, **không phải Android UI main thread**:

| Profile | load + validate + generate | Project | Batch indices | Ghế |
| --- | --- | --- | --- | --- |
| MSG | 352,0 ms | 39,0 ms | 22,3 ms | 16.908 |
| Chase | 191,8 ms | 11,3 ms | 9,5 ms | 17.584 |
| Crypto | 160,7 ms | 13,3 ms | 9,0 ms | 19.056 |

Không đo chi phí Android Path build/tessellation bằng CLI này và không dùng timing host để kết luận emulator không thể treo. Android load/draw timing mới chỉ được instrument trong code, chưa có log runtime đọc được.

### Thu thập chứng cứ khi lỗi tái diễn

Ở PowerShell bình thường ngoài sandbox, với emulator đang kết nối, lấy serial thực từ devices. Không chỉ lọc theo package app vì sẽ mất system-server events:

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android/Sdk/platform-tools/adb.exe'
& $adb devices -l
# Thay emulator-5554 bằng serial thực ở devices.
& $adb -s emulator-5554 logcat -d -v threadtime -b main -b system -b events -b crash > .gradle/arena-logcat.txt
& $adb -s emulator-5554 shell dumpsys activity lastanr > .gradle/arena-lastanr.txt
& $adb -s emulator-5554 shell dumpsys gfxinfo com.example.nbatickethub framestats > .gradle/arena-framestats.txt
& $adb -s emulator-5554 shell dumpsys meminfo com.example.nbatickethub > .gradle/arena-memory.txt
```

Các lệnh trên là **hướng dẫn chưa chạy thành công trong phiên AI**, không phải log đã thu được. Tìm `ANR in`, `am_anr`, `Input dispatching timed out`, `system_server`, `Choreographer`, `OpenGLRenderer`, `ArenaPipeline`; đối chiếu timestamp boot/mở app/đổi sân, main stack và RenderThread. Logcat tag ArenaPipeline của build mới giúp tách thời gian load/project/path với CPU onDraw. Nếu cần dùng bugreport/Perfetto theo nguồn Android, giữ artifact local, không tự upload log.

**Trạng thái:** đã xử lý rủi ro Path lớn và tạo HTML review; chưa xác nhận lỗi hệ thống được khắc phục, chưa chạy connected tests/UI/FPS hoặc hoàn thành 3B/3C. Người dùng chưa review HTML trong tương tác này. Không commit/push. Đề xuất commit: `fix: bound arena render paths and add shared-geometry HTML preview`.

### Kiểm chứng cuối của lượt chẩn đoán

- Wrapper mirror `assembleDebug testDebugUnitTest assembleDebugAndroidTest`: **BUILD SUCCESSFUL**. Lượt có thay đổi chức năng/test chạy 57 giây (12 task executed); lượt cuối sau định dạng code chạy 35 giây (1 task executed, 66 up-to-date). XML reports xác nhận **38 test, 0 failure/error/skipped**. APK kiểm thử biên dịch thành công, không đồng nghĩa instrumentation đã chạy.
- So SHA-256/tập đường dẫn **78 file app source/assets/resources/tests** và **9 file build/Wrapper** giữa root/mirror đều khớp; chỉ SDK path trong local.properties mirror khác. Không đổi cấu hình Gradle dự án gốc.
- Node test cuối đạt cả hash template/source/JSON/float32, 53.548 seats và event/idle logic. HTML standalone 7.247.339 byte, SHA-256 `3d701d3e128965db202b7a7c82bec00311665e51f5b9f57f0c4b8b7c5bb6d635`; APK debug 7.004.164 byte, SHA-256 `b0f5d00fc0d4a4943d50aa9ad212df302b3da9428c548b26834f8fa9c4d46f11`. Không phải bằng chứng chất lượng hiển thị/FPS.
- 8 Markdown files có fence cân bằng và 32 link cục bộ tồn tại; `git diff --check` đạt, staged diff rỗng; HTML output được gitignore như dự kiến. Các file/thay đổi có sẵn trước lượt giữ nguyên ngoài phần sửa được mô tả.
- Lint **không chạy lại** trong lượt này; lỗi cache/mạng từ Phase 3A chưa được giải quyết. Chưa có Logcat/stack thiết bị, connected tests hoặc kiểm tra trực quan browser/emulator. Log build mới: `.gradle/arena-anr-build-final.log`; report XML/APK ở mirror như hướng dẫn trước.


## Chỉnh Arena Geometry và Canvas sau review HTML — 2026-11-25

**Người dùng đã review bản HTML trước và báo chưa đạt thẩm mỹ/độ chân thực.** Đó là phản hồi review, không phải nghiệm thu Phase 3A. Lượt này chỉ chỉnh preview 3A; chờ người dùng review lại bản mới.

### Thay đổi và tiêu chí đối chiếu

| Tiêu chí người dùng | Kết quả triển khai |
| --- | --- |
| Giảm khoảng trống, cân tỷ lệ court/stands | Level gap 12–25 world units; aisle chuẩn hóa theo bán kính. Court length 1130/1050/1160, kiểm cả apron không lấn khán đài. Không giảm ghế |
| Section tự nhiên, bowl liên tục | Giao tia với superellipse tránh kéo giãn gần trục; cắt góc section không đều; kiểm full tier chiếm ít nhất 338° để tránh khe trang trí quá lớn |
| Ba sân thực sự khác hình học | MSG n=4.6 + gallery; Chase n=2.5, oval và 3 tầng; Crypto n=3.6, bowl dài + 4 tầng. 42/34/50 section, 16.908/17.584/19.056 ghế MOCK |
| Phân tầng, ghế và nhãn dễ nhận biết | Catalog palette cho fill/seat theo tầng; booked/locked màu chung; label nền sáng, chữ tối 9sp Android/9 CSS px HTML; nét hàng mảnh và nhạt hơn section; thêm chú giải SIM-tier trên Android dọc/ngang |
| Chung nguồn dữ liệu, Android Canvas giữ nguyên | Java scene/outlines/batches → Android cached Paths và HTML export. Java style tokens gồm kích thước nhãn/nét; HTML không sinh lại seat geometry, có zoom review 100–600% |
| Nguồn và dữ liệu trung thực | SOURCES §9 ghi trang official, nền tảng ticketing và giới hạn truy cập; tất cả geometry/section/inventory vẫn gắn SIMULATION |

### File liên quan

Lượt tiếp nối kế thừa các file Phase 3A chưa commit. Chỉnh trực tiếp: `tools/generate-preview-assets.py`; ba `assets/mock/{msg,chase,crypto}.json`, `assets/venues/catalog.json`; `geometry/ArenaRenderStyle.java`; `ui/arena/ArenaView.java`, `ArenaRenderData.java`; `MainActivity.java`; XML dọc/ngang và strings; `tools/java/ArenaPreviewExport.java`; template HTML; `ArenaPreviewDataTest.java`, `tools/test-arena-preview.cjs`; DESIGN/PROGRESS/SOURCES/AI_LOG và README preview. Renderer/compiler/profile/parser/palette đã có một phần chỉnh sửa ở trạng thái đầu lượt, không nhận là tất cả do lượt này tạo mới. `ArenaSceneCompiler` giao tia hiện tại được kiểm chứng và tài liệu công thức sửa lại cho khớp code.

Sinh lại HTML và ba `preview/qa-*.png` để kiểm tra; HTML/PNG là output ignored, không tài nguyên Android. `tools/render-arena-review.py` dùng Pillow dựng ảnh từ snapshot Java, **không chứng minh browser/Android pixel parity**.

### Kiểm chứng thực tế

- `./tools/export-arena-preview.ps1`: thành công, đủ 53.548 ghế; bản đầu tăng court với oval mới bị validator từ chối `Court/apron outside central arena clearance`. Đã điều chỉnh court Chase/Crypto và chạy lại đạt, không bỏ validation.
- `./tools/test-foundation.ps1 -JdkPath 'C:/Program Files/Android/Android Studio/jbr'`: **41 test đạt**, lượt cuối 4.901 giây JUnit; có assertion coverage góc tier đầy. Không dùng test mẫu làm bằng chứng chức năng.
- `node tools/test-arena-preview.cjs`: đạt hash asset/Java/float32 geometry, toàn bộ ID/quan hệ/status/batch, palette/appearance, đổi ba sân, zoom 600/reset/resize/coalescing/idle qua DOM/Canvas test double.
- Wrapper ở mirror `.gradle/phase3a-project` với cùng app source/build config, SDK/cache workspace và AAPT2 override như mốc trước: `assembleDebug testDebugUnitTest assembleDebugAndroidTest` **BUILD SUCCESSFUL**, 1 phút 7 giây; 67 tasks (19 executed). Log `.gradle/arena-visual-revision-build.log`. Không nhận plain root build đã đạt. Test assertion thêm sau build được chạy lại riêng bằng Wrapper, kết quả xác minh cuối bổ sung dưới đây.
- `python tools/render-arena-review.py`: tạo ba ảnh QA; AI đã mở xem cả ba bowl để kiểm tra silhouette, gap, court, nhãn/palette. Đây là ảnh Pillow từ snapshot, không phải browser screenshots.
- Computer-use inventory thấy Edge nhưng đọc window bị công cụ dừng: `could not determine the current browser URL on Windows with enough confidence to enforce policy`. Đã dừng thao tác browser, không thử vượt chặn; **chưa kiểm tra trực quan HTML trong browser trong lượt này**.
- Chưa chạy connected tests/emulator/FPS; lint không chạy lại (giới hạn dependency/network lịch sử chưa xử lý). Không kết luận sửa ANR hoặc đạt hiệu năng Android.

Mở lại [HTML Preview mới](../preview/arena-preview.html), chọn lần lượt MSG/Chase/Crypto; xem toàn cảnh, legend tầng, tăng zoom để xem ghế và cuộn, bấm Vừa khung. Nếu tab đang mở bản cũ cần reload file. Chỉ người dùng xác nhận lại mức thẩm mỹ/chấp nhận mô phỏng; chưa có phản hồi cho bản mới. Không triển khai 3B/3C, không stage/commit/push.

Commit đề xuất: `feat: refine simulated arena geometry and shared Canvas styling`.

Kiểm chứng cuối bản chỉnh geometry: Wrapper chạy lại `testDebugUnitTest` sau assertion coverage mới **BUILD SUCCESSFUL trong 50s** (2 executed/20 up-to-date). XML xác nhận **41 tests, 0 failure/error/skipped**. SHA-256/tập source kiểm tra 79 app files và 9 build/Wrapper files root/mirror khớp; chỉ local.properties mirror khác có chủ đích. Resource XML parse đạt, 8 Markdown files có fence cân bằng và 33 link local tồn tại. `git diff --check` đạt; staged diff rỗng; HTML và ba QA PNG được ignore.

HTML mới 7.304.200 byte, SHA-256 `a8e4f0f0cce202819d23d5477e44de00d20d6ff0dd049826653890820076ee3e`; APK 8.321.318 byte, SHA-256 `9a4c51c3069a8423cf017fc031557f0cdb38f4187b3534122e982b038316dd66`. Log unit cuối `.gradle/arena-visual-revision-tests.log`. Đây là kiểm chứng nguồn/artifact, không phải nghiệm thu thẩm mỹ hoặc performance runtime. Không commit/push.


## Phase 3A.1 — theme đội chủ nhà độc lập hình học — 2026-11-25

**Đã triển khai ba demo; chờ người dùng review, chưa nghiệm thu và chưa sang 3B.** Người dùng giao bổ sung theme và tách geometry; chưa xác nhận đã xem bản theme mới. Chi tiết hợp đồng/ưu tiên cấu hình ở DESIGN §12, nguồn ở SOURCES §10.

### Kết quả theo tiêu chí

| Tiêu chí giao | Triển khai và bằng chứng |
| --- | --- |
| Geometry của sân, theme có thể đổi độc lập | ArenaGeometry không có màu/đội; ArenaTheme không có tọa độ. Catalog v2 tách geometry/themes/statusPalette. 3 hash float32 toàn ghế khớp bản v3 trước lượt này, đủ 53.548 ghế |
| Theo đội nhà/cấu hình trận | resolveTheme nhận override; JSON có previewGameThemeId nullable; auto dùng đội nhà/fallback. Spinner Android/HTML cho review override, giữ arena và zoom; không gọi loader khi đổi theme |
| Màu sân/ghế/tầng/nhãn theo dữ liệu | Court wood/alternate/lines/apron/paint/lettering/center và tên chữ baseline/center; tier section/seatBackground/accent; background/concourse/label/row/border palettes. Chữ kiểm contrast >=4.5:1; palette ghế mô phỏng |
| Trạng thái nhất quán | Một seatStatusPalette chung; dấu tròn status trên nền ghế theo tier, legend lấy cùng dữ liệu. Marker coords do Java xuất; không làm màu đội thay nghĩa AVAILABLE/BOOKED/LOCKED |
| Ba demo cùng hướng để review | Knicks/MSG, Warriors/Chase, Lakers/Crypto; ba card top-down chung khung và map lớn zoom 100–600%. Android Java Canvas, không WebView/ảnh sơ đồ/logo official |
| Không sinh lại ghế khi đổi theme | Java RenderData không cache màu; setArenaTheme giữ scene/Path. HTML kiểm 9 arena×theme combinations, geometry hash/cache preparation count/zoom không đổi |

### File tạo/sửa

- Mới: `model/ArenaGeometry.java`, `ArenaTheme.java`, `SeatStatusPalette.java`; `geometry/ArenaSeatMarkers.java`; `androidTest/.../ui/arena/ArenaThemeInstrumentedTest.java`.
- Sửa: `ArenaProfile`, `ArenaCatalog`, `ArenaCatalogReader`, `ArenaSceneCompiler`, `ArenaRenderStyle`; `ArenaRenderData`, `ArenaView`, `MainActivity`; XML dọc/ngang, strings; `ArenaPreviewDataTest`, `ArenaPreviewInstrumentedTest`.
- Dữ liệu/tools: `assets/venues/catalog.json` (v2), generator assets; Java exporter; HTML template, test Node, tool QA, README preview. Ba mock manifest được generator ghi lại theo cùng cấu hình v3, không đổi số ghế/tọa độ.
- Tài liệu: DESIGN/ROADMAP/PROGRESS/SOURCES/AI_LOG. Giữ các thay đổi cũ ngoài phạm vi; không thay SDK/Gradle/dependency, cấu hình máy hoặc Git history.
- Output local ignored: HTML mới, ba QA PNG và `qa-themes.png`. Không nộp ảnh vào renderer Android.

### Kiểm tra thực tế

- `./tools/test-foundation.ps1 -JdkPath 'C:/Program Files/Android/Android Studio/jbr'`: **44 test đạt** ở lượt chức năng (3.765 giây); gồm theme priority/fallback, shared state palette, defensive tier list, từ chối màu/schema/provenance/contrast/reference sai, marker nằm trong mọi seat, cùng 41 test nền đã cập nhật schema. Kết quả cuối có ghi riêng bên dưới.
- `./tools/export-arena-preview.ps1` và `node tools/test-arena-preview.cjs`: đủ 53.548 ghế, hashes nguồn/asset/float32, ID/FK/status/batch/marker data và theme RGB/strings bằng cấu hình sau Java validation. Script thật chạy qua test double kiểm ba card, 9 tổ hợp, không chuẩn bị lại Path, không đổi zoom và không redraw loop.
- Lượt Node đầu so chuỗi hex bị fail do Java xuất lowercase còn JSON dùng uppercase; đã so theo RGB chuẩn hóa chỉ đối với chuỗi hex, không bỏ assertion equality. Không có khác biệt màu thực được che giấu.
- Wrapper mirror `assembleDebug testDebugUnitTest assembleDebugAndroidTest`: **BUILD SUCCESSFUL trong 1 phút**, 67 tasks (22 executed). Không nhận lệnh root plain chạy đạt; mirror dùng cùng app/config, chỉ SDK/cache path/AAPT2 override như mốc trước. Đã thêm test và build lại cuối sau cấu hình previewGameThemeId, kết quả cuối ghi bên dưới.
- `python tools/render-arena-review.py`: tạo ba QA map và contact sheet chung góc nhìn. AI đã mở xem contact sheet ba demo. Đây là Pillow từ Java snapshot/theme, không chứng minh browser/Android pixel parity.
- CUA inventory lượt này báo `Browsers: Error: The browser access host is unavailable`. Không mở/điều khiển browser hoặc nhận đã xem HTML trực tiếp. Node không có playwright/puppeteer; không cài thêm phần mềm. Ba demo HTML và QA được bàn giao để người dùng mở.
- Instrumentation kiểm bitmap/đổi theme/giữ Path và recreate override **đã viết và biên dịch, chưa chạy trên emulator/device**. Không chạy connected hoặc lint trong lượt này; giới hạn runtime/lint cũ chưa xử lý. Không tuyên bố hết ANR hoặc đo được FPS/memory Android.

### Review bản mới

Mở [HTML](../preview/arena-preview.html), reload nếu tab giữ bản cũ. Auto hiển thị ba home theme ở ba card; chọn từng arena xem map lớn. Chọn theme khác khi đang zoom để đối chiếu cùng geometry; chọn lại auto để về đội nhà/cấu hình trận. Android có spinner theme thứ hai và legend tương ứng. Có [ảnh so sánh QA](../preview/qa-themes.png) và ba QA từng sân (đều local/ignored).

Màu ghế/tầng, ván gỗ và lettering là mô phỏng, không phải court edition/seating chính thức. Chờ người dùng review độ dễ nhìn của status dots, nhãn, các palette và ba court. Không cần quyết định thêm để hoàn thiện phần đã giao; không tự coi bản này được duyệt hay chuyển 3B/3C.

Commit đề xuất: `feat: separate arena geometry from home-team themes`.

### Kiểm chứng cuối Phase 3A.1

Wrapper mirror `assembleDebug testDebugUnitTest assembleDebugAndroidTest`: **BUILD SUCCESSFUL trong 1m4s**, 67 tasks (18 executed, 49 up-to-date), log `.gradle/phase3a1-build-final.log`. XML xác nhận **44 tests, 0 failure/error/skipped**. JVM fallback cuối 44 tests đạt, 4.376 giây JUnit. So tập file/SHA-256: **84 app files và 9 build/Wrapper files** root/mirror khớp (local.properties mirror khác có chủ đích như trước).

Export/Node cuối đạt: cả ba hash tọa độ float32 khớp baseline lưu trước theme refactor, mọi 53.548 seats và markers hợp lệ, theme RGB/strings khớp Java/JSON, status palette chung; chín tổ hợp arena/theme giữ cache/zoom. Ba comparison canvases có cùng viewport 480×360 và court angle 0°. Resource XML parse đạt, 8 Markdown files có fence cân bằng và 37 link local tồn tại; diff whitespace check đạt, staged diff rỗng. HTML/QA output ignored.

HTML mới 8.986.318 byte, SHA-256 `d19f994c1830b3101b98ccc0832a14e5f2018c81c8744ed12c567437fc659abf`. APK mới 8.323.574 byte, SHA-256 `aa6c8257560e1997f9c1c89efbfa6c492a39166ee25bfcffa125933062e2ee3e`. Các kiểm tra là bằng chứng source/artifact/logic, không phải pixel parity, runtime performance hoặc nghiệm thu thẩm mỹ. Chưa chạy connected/lint; browser host không khả dụng. Không commit/push và chưa có review mới từ người dùng.


## Phase 3A.1 — 30 thiết kế mặt sân, tách palette khán đài theo arenaId — 2026-11-25

**Số đã triển khai: 30 court designs / 30 teamId, 3 arena geometries, 0 logo asset và 30 mã đội fallback.** Ba arena là MSG, Chase Center, Crypto.com Arena; không tuyên bố đã làm 30 geometry hoặc có dữ liệu ghế chính thức. Chờ người dùng nghiệm thu trực quan HTML. Không sang 3B/3C.

### Phạm vi và kết quả

- Mỗi court có hai lớp hình học riêng ngoài màu/logo: wood layout và decorative motif. Có bảng đủ 30 đội/hai đặc điểm tại DESIGN §13; dữ liệu vector thực do `tools/court_designs.py` sinh ra, không chỉ 30 bảng màu. Có key edge accents, trim và lettering dữ liệu theo teamId, vạch thi đấu rõ và chung geometry Java.
- Catalog v3 tách `ArenaStands` theo arenaId khỏi theme court; đổi 30 đội trên từng arena giữ palette/seat geometry. Cả 53.548 seat quads vẫn khớp hash baseline trước thay đổi. Trạng thái vé dùng một palette + halo trắng, không đổi nghĩa theo màu ghế hoặc đội.
- `CourtDesign.Logo` có slot asset/provenance, fallback code, width/height riêng, fit ảnh giữ tỷ lệ và đúng tâm. Hiện không có asset official được xác minh nên dùng mã đội, không giả là đã tích hợp 30 logo. Mã/ảnh được vẽ trước lớp vạch sân. Unit test kiểm fit landscape/portrait; luồng ảnh thật chưa được chạy trên thiết bị vì bản demo không có asset ảnh.
- HTML chọn được đủ 30 đội, mặc định court-only/ẩn tên-mã-logo; có gallery 30 mặt sân cùng backing 480×280 và công tắc palette trung tính. Bỏ ẩn danh để thấy tên trong dropdown; bấm card cập nhật court lớn phía trên. Không tự gán 27 đội vào venue home chưa có geometry.
- Behance mở trực tiếp lỗi 403; tìm được hai image index cùng project nhưng raw ảnh cache miss. SOURCES §11 ghi giới hạn này, không bịa đã xem toàn bộ nguồn/tác giả/license. Dùng phong cách phân lớp đồ họa làm tham khảo giới hạn, tự thiết kế vector, không sao chép ảnh/logo.

### Files

- Mới: `model/CourtDesign.java`, `ArenaStands.java`; `geometry/CourtMarkings.java`; `ui/arena/CourtRenderData.java`; `tools/court_designs.py`, `court_review_renderer.py`, `render-court-review.py`, `tools/.gitignore`.
- Sửa: ArenaTheme/Profile/CatalogReader; ArenaView/RenderData/PreviewLoader/MainActivity; `assets/venues/catalog.json`, asset generator; Java exporter, HTML template/Node test, các test JVM/instrumentation; QA arena tool; docs DESIGN/ROADMAP/PROGRESS/SOURCES/AI_LOG và preview README. Source trong mock manifests/seat counts không thay đổi về nội dung geometry.
- Output ignored: HTML mới, `qa-courts30.png`, `qa-courts30-blind.png` và QA ba arena. Cache `tools/__pycache__` được ignore, không xóa cache hoặc thêm nó vào Git. Không thay SDK/Gradle/dependency/framework/cấu hình máy.

### Kiểm tra thực tế

- `./tools/test-foundation.ps1 -JdkPath 'C:/Program Files/Android/Android Studio/jbr'`: **47 test đạt**, lượt cuối 5.061 giây JUnit. Ba test mới kiểm 30 nhóm wood và 30 nhóm decor đã bỏ màu/identity, center fit và vạch chung; các test cũ được cập nhật cho contract palette arena/schema v3. Lượt compile đầu trong quá trình migration lỗi 22 chỗ test còn tham chiếu `theme.tier`/constructor cũ; đã cập nhật theo hợp đồng mới rồi chạy lại đạt, không bỏ các assert chức năng.
- Export + `node tools/test-arena-preview.cjs`: đạt theme/artwork Java ↔ JSON sau chuẩn hóa RGB/float32, 30 lựa chọn và 30 thumbnail đều 480×280, ẩn danh không draw chữ/mã, neutral mode, mark trước competition lines, **90 arena×court combinations** giữ world hash/seat palette/cache/zoom; reset/resize/coalescing/idle đạt qua test doubles.
- Wrapper mirror `assembleDebug testDebugUnitTest assembleDebugAndroidTest`: **BUILD SUCCESSFUL trong 55s**, 67 tasks (14 executed/53 up-to-date). Log `.gradle/courts30-build.log`; app và instrumentation APK compile được. Mirror/source equality và XML test results kiểm cuối bên dưới; không nhận plain root build hoặc connected test đã chạy.
- `python tools/render-court-review.py`: tạo và AI đã mở xem bảng named/blind-neutral 30 court. 30 chữ ký wood và 30 decor khác nhau sau bỏ màu; ảnh blind-neutral có minimum pairwise mean RGB difference 6.6314/255 (cặp 04/14). Đây chỉ là QA ảnh từ vector, không thước đo độ đẹp/độ chân thực hoặc nghiệm thu browser. `python tools/render-arena-review.py` cũng sinh lại ba QA arena với artwork mới và palette theo arena.
- CUA lần đầu báo kernel reset, retry inventory trả `The browser access host is unavailable`. Không thao tác browser tiếp; **chưa chạy kiểm tra pixel/thao tác trực quan trong browser thực**. Logic HTML được kiểm qua script thật với DOM/Canvas test double; cần người dùng mở file để nghiệm thu thị giác.
- Chưa chạy connected tests, Android runtime/bitmap checks, FPS/heap hoặc lint trong lượt này. Không kết luận đã sửa dialog hệ thống cũ hoặc mọi P0 đã hoàn tất. Không stage/commit/push.

### Cách review và điểm dừng

Mở [HTML mới](../preview/arena-preview.html), reload nếu đang giữ bản cũ. Mặc định ẩn tên để so bố cục; bỏ ẩn tên để chọn đội theo tên. Bật “Trung tính màu” để so 30 court không dựa vào màu/logo, bấm từng card để xem lớn. Bỏ “Chỉ xem mặt sân” để đối chiếu court trên 3 arena mô phỏng, kiểm màu ghế giữ nguyên khi đổi đội.

Có [bảng QA có tên](../preview/qa-courts30.png) và [bảng QA ẩn tên/trung tính](../preview/qa-courts30-blind.png), không phải browser screenshot. Chờ người dùng đánh giá tính khác biệt và thẩm mỹ; chưa nghiệm thu 30 court mới. Giữ Phase 3A.1, không tự chuyển phase.

Commit đề xuất: `feat: add 30 distinct court concepts and blind comparison preview`.

### Kiểm chứng cuối — bản 30 court

Đọc XML Gradle xác nhận **47 tests, 0 failure/error/skipped**. Mirror khớp **88 app files và 9 build/Wrapper files** với root; cấu hình SDK/local.properties mirror khác có chủ đích như các mốc trước. APK chứa đúng byte catalog 30 theme hiện tại và DEX có CourtRenderData/CourtMarkings, không chỉ kiểm sự tồn tại file APK. Build log `.gradle/courts30-build.log` ghi BUILD SUCCESSFUL 55s.

Node cuối đạt cả 30 wood/30 decor signatures đã bỏ màu/identity, 30 option/card, kích thước 480×280, hidden/neutral và 90 tổ hợp giữ arena palette/world hash/cache/zoom. Cả ba hash geometry ghế khớp baseline trước theme. XML resource parse đạt; 8 Markdown files có fence cân bằng và 41 link cục bộ tồn tại. `git diff --check` đạt, staged diff rỗng; HTML/QA và Python cache được ignore.

HTML 9.168.848 byte, SHA-256 `e2ebe976e7156a17a85a3b87e049c1565cbf0f5da0e5a0d3f0148e5671524bfa`; APK 8.323.574 byte, SHA-256 `e2ac95178d99d8b7df057683676cf2977c47b0533a6ecaa28a4444bfb2e4d68e`. Không có browser/device visual verification hoặc nghiệm thu người dùng mới trong lượt này. Không commit/push, giữ Phase 3A.1.

## Phase 3A.1 — 30 khán đài sân nhà, palette theo teamId — 2026-11-25

**Đã triển khai và kiểm host logic: 30/30 đội → 30 cấu hình arena riêng; 30 court designs giữ nguyên; 626.904 ghế mô phỏng; 0 logo assets / 30 mã đội fallback. Toàn bộ 30 khán đài còn dùng hình học MOCK. Chưa nghiệm thu trực quan.** Quy tắc palette theo arenaId ở các mốc trước được thay bằng yêu cầu mới: màu ghế theo theme đội, geometry theo arena.

### Mục tiêu, phạm vi và kết quả

- Kiểm `git status --short --branch`/diff sau interrupt: giữ working tree cũ; không nhận toàn bộ diff tích lũy là thay đổi của lượt này. Prompt HTML tên/logo trước đó bị interrupt khi mới đọc/kiểm tra, chưa lưu thay đổi hiển thị. Bản mới mặc định hiện tên đầy đủ/mã đội bằng dữ liệu có sẵn, vẫn giữ hide-identity để review ẩn danh.
- Thêm 27 geometry profile với tỷ lệ/độ bo, độ sâu tầng, section cuts, aisle width, hàng và số ghế riêng. Ba mock manifests MSG/Chase/Crypto giữ **nguyên byte**, toàn bộ seat quads vẫn đúng ba hash baseline cũ. So hash riêng từng `court` và tên theme xác nhận giữ cả 30 thiết kế, logo slot/fallback/size và tên đội. Không thêm/xóa logo asset.
- Schema v4 có home mapping đầy đủ, kể cả khả năng dùng chung arena. 30 home mappings hiện tại khác nhau; shared-home fixture đổi NYK/GSW cùng Chase giữ tọa độ/Paths/zoom nhưng đổi palette và court. Đây là fixture test, không mapping NBA thật.
- `ArenaTheme.seatTier` tạo section/seat/accent từ hai màu theme đã có, đậm nhạt theo tầng. Cả Android Canvas và HTML dùng kết quả Java này. Trạng thái giữ palette chung và halo trắng; label vẫn nền/ink cố định tương phản. UI ghi rõ màu ghế thiết kế theo theme đội, không màu ghế vật lý xác minh.
- HTML chọn đủ 30 đội, tự cập nhật home arena/title/court/palette. Mặc định hiện toàn arena và tên/code. Danh sách thiếu logo gồm cả 30 đội hiện trong HTML. 30 thumbnail outline cùng frame; tải chi tiết ghế cho sơ đồ lớn qua local companion scripts, cache tối đa hai arena. Court-only/ẩn danh/trung tính vẫn hoạt động với 30 court cùng kích thước.
- Android chọn theme đồng bộ venue và load geometry bằng worker; cùng arena đổi theme dùng lại Paths. Giữ Java Canvas, kiến trúc data-driven, SDK/Gradle/dependency/config máy. Không triển khai Android pan/pinch, hit-testing, chọn ghế hoặc phase mới.
- Sources §12 liệt kê đủ 30 sân/nguồn/mức mô phỏng. Directory NBA dùng cho identity; Philadelphia dùng tên Xfinity trên venue site thay tên Wells Fargo còn cũ trong directory. Chart reference không được coi là tọa độ xác minh. Không có ảnh venue/chart/logo ngoài được nhập vào app.

### File tạo hoặc sửa trong nhiệm vụ

- Mới: `tools/arena_layouts.py`; 27 `app/src/main/assets/mock/{arenaId}.json` tương ứng bảng SOURCES §12.
- Sửa dữ liệu/model: `assets/venues/catalog.json`; `ArenaCatalog.java`, `ArenaCatalogReader.java`; `ArenaProfile.java`, `ArenaTheme.java`, `ArenaStands.java`.
- Sửa hiển thị: `MainActivity.java`, `ui/arena/ArenaView.java`, `res/values/strings.xml`; `preview/arena-preview.template.html`, `.gitignore`, `README.md`.
- Sửa authoring/export/QA/test: `tools/generate-preview-assets.py`, `court_designs.py`, `java/ArenaPreviewExport.java`, `render-arena-review.py`, `test-arena-preview.cjs`; `ArenaPreviewDataTest.java`, `ArenaPreviewInstrumentedTest.java`.
- Tài liệu: SOURCES/PROGRESS/AI_LOG/DESIGN/ROADMAP. Output ignored: HTML, 30 `arena-data/*.js`, QA images và helper/log/build trong `.gradle`. Các thay đổi cũ khác tiếp tục được giữ nguyên.

### Kiểm chứng thực tế và giới hạn

- `./tools/test-foundation.ps1 -JdkPath 'C:/Program Files/Android/Android Studio/jbr'`: **48 tests đạt**, lần chạy trước tối ưu bộ nhớ của test signature, JUnit 28.588s. Gradle chạy lại source cuối như bên dưới. Test mới kiểm 30 home mappings, 30 full-coordinate signatures riêng, màu theo tầng, shared-home fixture và map thiếu đội bị từ chối. Các assertions ba manifest cũ giữ nguyên; test scenes mở rộng từ 3 lên 30, không giảm yêu cầu containment/ID/trạng thái.
- `./tools/export-arena-preview.ps1` và `node tools/test-arena-preview.cjs`: **PASS**, 30/30 đội/sân, tổng **626.904** ghế, full float32 geometry SHA-256 và batches/markers hợp lệ; 30 wood + 30 decor layouts không màu/identity. Kiểm title/code defaults, logo dưới vạch, ẩn danh/trung tính, shared-home palette/Path/zoom, stale loads, lỗi thiếu payload/retry, cache ≤2, reset/resize/idle. DOM/Canvas là doubles, không browser pixel proof.
- Gradle Wrapper ở mirror `.gradle/phase3a-project`: `assembleDebug testDebugUnitTest assembleDebugAndroidTest` **BUILD SUCCESSFUL** lần đầu 1m22s, 21 executed/46 up-to-date (`.gradle/stands30-build.log`). XML xác nhận **48 tests, 0 failures/errors/skipped**. APK instrumentation chỉ được compile, chưa chạy trên thiết bị. Kết quả xác minh artifact cuối được bổ sung ở cuối mục.
- `python tools/render-arena-review.py` và `python tools/render-court-review.py`: sinh bảng 30 home arenas, ba demo và 30 court named/blind-neutral từ dữ liệu xuất Java. AI đã xem QA ba demo và bảng 30 sân, không thay nghiệm thu của người dùng. Court blind minimum RGB difference vẫn 6.6314/255 (04/14), chỉ sanity check chứ không điểm thẩm mỹ.
- Computer Use: browser inventory báo host unavailable; native Edge AX đọc được. Click tab lỗi `coordinate input geometry is unavailable`; thử mở file bằng keyboard bị công cụ **dừng do không xác định URL Windows đủ tin cậy để áp dụng policy**. Dừng UI automation, không vượt chặn; chưa xác minh ảnh browser hoặc chạy chọn 30 đội bằng trình duyệt thật.
- `adb devices -l` trong sandbox lỗi tạo `\.android`; retry được cấp quyền trả danh sách **không có thiết bị**. Không chạy `connectedDebugAndroidTest`. Không đo Android FPS/heap/ANR; không tuyên bố đã sửa nguyên nhân dialog trước. Không chạy lại lint do giới hạn artifact môi trường đã ghi ở mốc trước.

### Review và điểm dừng

Mở [HTML Preview](../preview/arena-preview.html) với thư mục `arena-data` cạnh nó; reload tab cũ. Chọn 30 đội hoặc bấm 30 card; xem ghế chi tiết ở sơ đồ lớn/zoom. [QA 30 sân](../preview/qa-homearenas30.png) giúp so palette/độ bo/tầng, [QA ba demo](../preview/qa-themes.png) cho Knicks/Warriors/Lakers. Tất cả 30 sân trong bảng SOURCES §12 vẫn mô phỏng; chưa có sân nào được nghiệm thu là seating chart chính thức.

PROGRESS/SOURCES/AI_LOG đã cập nhật; DESIGN §14 và ROADMAP ghi hợp đồng mới. Chưa có xác nhận review/kiểm thử mới từ người dùng. Không cần quyết định bổ sung để hoàn thành phần được giao; chờ review hình ảnh và mức khác biệt của 30 khán đài. **Dừng ở 3A.1; không commit/push.** Commit đề xuất: `feat: add 30 home arena layouts with team seat palettes`.

### Kiểm chứng artifact cuối — 30 sân nhà

Phát hiện unit tests đọc JSON trực tiếp nhưng Gradle chưa khai báo các asset là input, khiến lượt build chỉ đổi metadata có thể giữ kết quả test `UP-TO-DATE`. Đã bổ sung `inputs.dir("src/main/assets")` cho task Test trong `app/build.gradle.kts`, không thay phiên bản/dependency/toolchain. Lần build sau bổ sung này **thực sự chạy lại testDebugUnitTest**: BUILD SUCCESSFUL **1m22s**, 1 task executed/66 up-to-date (`.gradle/stands30-build-inputs.log`); XML mới xác nhận **48 tests, 0 failure/error/skipped**. Đây là file build duy nhất sửa thêm trong nhiệm vụ để theo dõi input kiểm thử.

Đối chiếu cuối: **115 app files + 9 build/Wrapper files** root/mirror trùng byte, bao gồm rule input mới; nguồn SDK/local.properties mirror vẫn khác có chủ đích như các mốc trước. APK chứa đúng byte catalog v4 và đủ 30 mock manifests hiện tại; DEX có court renderer/markings/seatTier. 8 Markdown files có fence cân bằng và 48 link local tồn tại; XML resources parse được, `git diff --check` đạt, staged diff rỗng. Node cuối PASS, gồm thêm assertion **30 palette ghế riêng** ngoài 30 geometry riêng. So baseline court/name/logo-slot và ba manifest/seat hashes cũ tiếp tục PASS.

HTML 1,451,214 byte, SHA-256 `a54c2f1ff768c297b4c0a1a632ff2cac41bcf48de1c1f9a24b9203dcd889d5a3`; 30 local payload tổng 108,932,826 byte, mỗi file có hash đối chiếu Java exporter. Chỉ payload sân được chọn được tải; cần giữ thư mục arena-data cạnh HTML. APK 8,325,538 byte, SHA-256 `d5dc1831f98aaffc63103efbafec0390e4eaab82b2576ed47779a6e3a03fd429`. Lượt assemble/unit/instrumentation-assemble cuối dùng chính source này; instrumentation chưa chạy vì ADB không có thiết bị. Không có browser pixel/Android runtime acceptance mới; chờ người dùng review. Không commit/push.

## Phase 3B — Android Matrix, gesture và mức chi tiết (2026-11-25)

**Đã triển khai, đã kiểm build/unit/lint; chưa nghiệm thu gesture hoặc hiệu năng thiết bị.** Người dùng xác nhận duyệt 3A trong prompt giao 3B. Không triển khai hit-testing, highlight hay chọn ghế của 3C/4.

### Thay đổi và tiêu chí

- `ViewportTransform` quản lý Android Matrix và inverse duy nhất cho world → View-local. Fit 90% vùng View đã trừ padding, xử lý bounds có gốc khác 0. Min zoom = fit; max zoom đủ để cạnh ghế nhỏ nhất đạt 24dp, không khóa cứng 8×fit. Mỗi trục nhỏ hơn viewport căn giữa; trục lớn hơn clamp không để kéo mất sơ đồ. Resize cùng View giữ tâm world và tỷ lệ so với fit; đổi dataset luôn fit mới.
- Pan một ngón có touch slop. Pinch tính span và midpoint của hai pointer ID, inverse điểm giữa cũ rồi neo tại điểm giữa mới; dùng scale thực sau clamp. Rebase khi thêm/bớt ngón, kể cả nhấc ngón đầu hoặc ngón thứ hai, để không lấy delta cũ. CANCEL giải phóng gesture, parent không giành gesture đang chạy. Đây là triển khai REQ-04/05, còn chờ kiểm chứng runtime.
- “Vừa khung” được nối ở MainActivity, chỉ bật khi có dữ liệu; animation 250ms về camera fit, chạm mới/đổi sân/resize/detach hủy animation. Tắt animation hệ thống được tôn trọng; cùng arena đổi theme vẫn giữ camera. REQ-09 đã triển khai, còn chờ Samsung xác nhận.
- LOD theo cạnh ghế nhỏ nhất chiếu ra dp: section/nhãn ở xa, thêm đường hàng quanh 6dp, từng ghế quanh 16dp; hysteresis 15%. LOD chỉ thay lệnh vẽ, không thay tọa độ, palette hay inventory. Ghế giữ đúng nền, halo và status-dot cũ khi hiện chi tiết.
- Worker chuẩn bị AABB section/batch và danh sách batch theo section từ các Path hiện có. Inverse viewport lấy vùng world, thêm lề bảo thủ cho nhãn/nét; bỏ section ngoài vùng và chỉ xét batch của section còn thấy. Overview không duyệt/vẽ seat batches. Canvas còn clip vùng View. Tái dùng Paint, RectF, Matrix, mảng và Paths; không I/O/sinh ghế trong onDraw. Đây là phần cache/LOD/culling của REQ-13; chưa có bằng chứng FPS/GPU đạt trên Samsung.
- `screenToWorld`, `worldToScreen`, `visibleWorld` sẵn cho 3C, dùng cùng Matrix với Canvas. REQ-06 mới có nền biến đổi; chưa có hit-testing và không tuyên bố hoàn tất REQ-06.

### File thuộc nhiệm vụ này

Tạo `app/src/main/java/com/example/nbatickethub/ui/arena/ViewportTransform.java` và hai test `app/src/androidTest/java/com/example/nbatickethub/ui/arena/ViewportTransformInstrumentedTest.java`, `ArenaCameraInstrumentedTest.java`.

Sửa `ArenaView.java`, `ArenaRenderData.java` cùng package; `MainActivity.java`; `res/layout/activity_main.xml`, `res/layout-land/activity_main.xml`, `res/values/strings.xml`; `ArenaPreviewInstrumentedTest.java` (Reset nay được bật theo hành vi 3B); `docs/PROGRESS.md`, `docs/AI_LOG.md`, `docs/ROADMAP.md`. Không sửa assets, compiler/model, CourtRenderData, HTML/tools, Gradle hoặc AGENTS trong 3B. Các thay đổi có sẵn từ trước nhiệm vụ được giữ lại.

### Kiểm chứng thực tế

- Root `./gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --no-configuration-cache`: **BUILD SUCCESSFUL**. Lượt đầu online 1m29s; lượt source cuối 38s (27 executed/49 up-to-date), log `.gradle/phase3b/verified-build.log`. Không dùng mirror cho bằng chứng 3B.
- XML unit test xác nhận **48 tests, 0 failures/errors/skipped**. Đây là kiểm tra hồi quy data/geometry hiện có; không thay cho test Android Matrix/gesture. Test mới gồm 5 ca Matrix (fit/round-trip, moving focal/clamp, limits/reset, resize/new bounds, animated-reset endpoint) và 1 ca ArenaView (nhấc từng ngón, kéo tiếp, LOD/culling/cache). Các ca Android đã compile vào test APK, **chưa chạy**.
- Lint cuối: **0 errors, 7 warnings** (phiên bản AGP mới, plurals, overdraw nền và hai màu chưa dùng). Không đổi AGP/SDK/dependency để xử lý cảnh báo.
- Root build trong sandbox ban đầu không tạo được lock ở `C:\.gradle`; retry ngoài sandbox. Offline lint thiếu `graphics-shapes-desktop:1.0.1`; lượt online tải dependency và thành công. Không thay cấu hình máy/dự án để vượt lỗi đó.
- `adb devices` ngoài sandbox trả danh sách rỗng. **Không chạy connectedDebugAndroidTest**; chưa có Android runtime, kiểm ngón tay thật, frame timing/GPU/heap hoặc bằng chứng sửa ANR cũ. Giữ trace `ArenaView.draw`, thời gian CPU onDraw và số section/batch thực sự vẽ để kiểm trên thiết bị; không suy diễn đây là FPS.
- So SHA-256 với baseline chụp đầu 3B: **34 asset files và CourtRenderData trùng byte** (tổng 35 file). Như vậy JSON geometry, màu ghế, tên đội, logo slot/fallback và 30 court designs không đổi; logic camera không ghi vào seat quads. Staged rỗng; không commit/push.

APK: `app/build/outputs/apk/debug/app-debug.apk`. Test APK: `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`. Khi có Samsung kết nối/ủy quyền ADB, chạy `./gradlew.bat connectedDebugAndroidTest` để thực thi các ca Android đã biên dịch.

### Checklist Samsung — người dùng thực hiện, chưa có kết quả

- Mở app: thấy trọn sân, ở giữa, không mất khán đài ngoài cùng; thử cả dọc/ngang.
- Pinch gần một section và di chuyển đồng thời hai ngón: nội dung đi theo tâm; zoom tới min/max không lật/biến mất. Ở biên, clamp có quyền dịch anchor để giữ sân trong vùng truy cập.
- Lần lượt nhấc ngón trái/phải sau pinch, giữ ngón còn lại đứng yên rồi kéo tiếp: không nhảy vị trí; thử thêm ngón thứ ba rồi bỏ ra, ngắt gesture và làm lại.
- Khi zoom gần, kéo hết bốn hướng: tới được các khán đài nhưng không kéo mất cả sơ đồ. Thu nhỏ thấy section/nhãn; zoom gần thấy ghế, màu nền/halo/status-dot đúng; không có vùng ghế biến mất sai khi kéo qua mép.
- Bấm “Vừa khung” sau pan/zoom: trở lại đúng góc mở đầu; chạm giữa animation rồi kéo tiếp không giật về fit. Thử khi animation hệ thống tắt.
- Đổi nhiều sân có tỷ lệ khác nhau (MSG/Chase/Crypto và các đội khác): fit mới, đúng tên/mặt sân/màu ghế, không giữ độ phóng đại của sân cũ. Ghi lại sân và thao tác nếu có giật/đơ/sai vùng vẽ.

Chờ người dùng review 3B và cung cấp kết quả Samsung; chưa xác nhận các mục checklist. Không chuyển phase. Commit đề xuất: `feat: add bounded arena camera gestures and viewport detail rendering`.

Kiểm tra cuối: XML resources parse đạt; 8 Markdown files có code fence cân bằng và 48 link cục bộ tồn tại; `git diff --check` đạt, staged rỗng. APK thực tế chứa đúng byte cả 34 asset files hiện tại và DEX có ViewportTransform. APK **8.469.554 byte**, SHA-256 `8aa7d6f35f6294e1361f969c59b0a8633a2a297b1c9e88ae53d459ea20bd6137`. Không coi APK/hash hoặc test APK compile là bằng chứng gesture đã đạt.

## Phase 3C — hit-testing và kiểm tra một ghế (2026-11-25)

**Đã triển khai và kiểm JVM/build/lint; chờ test Android/Samsung và nghiệm thu chung 3B+3C.** Người dùng giao rõ 3C, chưa xác nhận đã test hoặc nghiệm thu runtime 3B. Không làm chọn nhiều ghế, Bottom Sheet, giá/tổng hoặc đặt vé.

### Triển khai và tiêu chí tương ứng

- REQ-06: tap hợp lệ dùng chính `ViewportTransform.screenToWorld()` (inverse Matrix đang dùng để concat Canvas), rồi `SeatHitTester.find()` trên `ArenaScene.seats` world cuối. Không áp lại projection hoặc dùng geometry canonical cũ.
- `SeatHitTester` Java thuần: worker dựng AABB và sparse grid riêng theo section; mỗi quad có mặt trong mọi cell AABB chạm tới. Query chỉ xét section chứa điểm, một cell/section và kiểm chính xác point-in-convex-quad. Lối đi/court/khoảng trống không snap sang ghế gần nhất. Quad dùng cạnh đóng, không mở rộng epsilon; nếu có cạnh chung, geometry index nhỏ hơn thắng, đã có test biên. Index và seat-ID lookup publish cùng ArenaRenderData, không dựng lại khi pan/zoom/theme.
- ArenaView chỉ dò khi frame gần nhất đã vẽ ghế (LOD 2), thuộc đúng dataset và khớp scale/translation hiện hành; không dò ghế còn ẩn hoặc frame camera chưa vẽ. Một ghế trúng được viền trắng/tối trên Canvas, giữ màu ghế và status-dot; hiện **khu / hàng / số ghế** từ dataset trong TextView hiện có. Tap trống ở LOD ghế xóa debug highlight và không trả ghế. Đổi dataset hoặc dỡ sân xóa highlight/thông tin cũ. Đây là focus tạm để kiểm tra, chưa phải selection nhiều ghế/ViewModel Phase 4.
- REQ-04/05/06, biên gesture: giữ pointer-ID/rebase của 3B. Tap bị hủy vĩnh viễn trong gesture sau POINTER_DOWN/UP, kéo vượt slop, CANCEL hoặc giữ quá long-press timeout. Kiểm slop cả ACTION_UP (khi không có MOVE) và historical samples của event gộp; pinch nhấc ngón không trở thành tap. Tọa độ dùng View-local, loại vùng ngoài padding viewport.
- REQ-13: index dựng trên worker và có cancellation; highlight Path/mảng touch/Paint tái sử dụng. Cập nhật Path highlight khi xử lý tap/đổi dataset, không trong onDraw; không I/O/query/index build trong onDraw. Chưa có số đo FPS/GPU trên Samsung.

### File của nhiệm vụ này

Tạo:

- `app/src/main/java/com/example/nbatickethub/geometry/SeatHitTester.java`.
- `app/src/test/java/com/example/nbatickethub/geometry/SeatHitTesterTest.java`.
- `app/src/androidTest/java/com/example/nbatickethub/ui/arena/SeatInspectionInstrumentedTest.java`.

Sửa: `ui/arena/ArenaView.java`, `ui/arena/ArenaRenderData.java`, `MainActivity.java` trong Java package hiện tại; `res/values/strings.xml`, `res/values/preview_colors.xml`; `tools/test-foundation.ps1` để runner fallback không bỏ qua test mới; `docs/PROGRESS.md`, `docs/AI_LOG.md`, `docs/ROADMAP.md`. Tổng 12 file thuộc 3C. Không sửa assets, 30 thiết kế đội, compiler/model, Matrix camera, layout, HTML hoặc cấu hình Gradle/SDK. Giữ các thay đổi 3A/3B có sẵn, không stage/commit/push.

### Kết quả thực tế

- **Trước sửa:** root `./gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --no-configuration-cache` đạt trong 2s (1 executed/75 up-to-date), log `.gradle/phase3b/pre3c-build.log`. Không thấy lỗi build còn sót từ 3B; kết quả cache không phải kiểm tra gesture runtime.
- **Bản 3C cuối:** cùng lệnh Wrapper trên root **BUILD SUCCESSFUL, 52s**, 19 executed/57 up-to-date, log `.gradle/phase3c/final-build.log`. XML: **54 tests, 0 failures/errors/skipped**. Lint **0 errors, 7 warnings** (AGP mới, plurals, overdraw nền, hai màu chưa dùng), không đổi toolchain để xử lý cảnh báo.
- 6 test JVM mới: quad xoay và khoảng trống trong AABB; cạnh/góc và ownership; ghế cắt nhiều grid cells; 5.000 điểm synthetic đối chiếu ray-crossing độc lập; **626.904 tâm ghế ở 30/30 sân** tìm đúng index, 30 điểm court + 30 điểm lối đi không hit và 3.000 điểm world ngẫu nhiên đối chiếu oracle; cancellation worker. Đây là kiểm chứng world-space/index, không chứng minh inverse Android/tap đã chạy.
- Fallback `./tools/test-foundation.ps1 -JdkPath 'C:/Program Files/Android/Android Studio/jbr'`: **OK (54 tests)**, JUnit 45.181s, log `.gradle/phase3c/foundation.log`. Không dùng fallback thay bằng chứng build Wrapper.
- 2 test Android tích hợp mới đã compile: inverse tap theo đúng ID trước/sau pan/zoom, metadata và highlight, overview/camera-chưa-vẽ không query, lối đi và đổi ba sân; drag/CANCEL/UP không MOVE/historical excursion, nhấc từng ngón sau pinch không tap, gesture mới tap lại bình thường. **Chưa chạy** vì `adb devices` trả danh sách rỗng; không chạy connectedDebugAndroidTest. Chưa có kiểm tra trực quan, thao tác Samsung, frame/GPU hoặc bằng chứng sửa ANR cũ.
- Đối chiếu baseline đầu 3C: toàn bộ 34 assets, CourtRenderData và ViewportTransform (36 file) không đổi byte; các app source có sẵn chỉ đổi 5 file đã liệt kê. APK chứa đúng 34 assets và SeatHitTester trong DEX. APK **8.470.614 byte**, SHA-256 `23450ca323ecd8fabb349ebac88f9168719336f693a10aa63e94d973126ce364`.

APK để test: `app/build/outputs/apk/debug/app-debug.apk`. Khi có Samsung kết nối và đã ủy quyền ADB: `./gradlew.bat connectedDebugAndroidTest` để chạy bộ test Android (gồm cả các ca 3B chưa chạy).

### Checklist Samsung — chưa có kết quả người dùng

- Mở sân ở góc vừa khung, chạm khu/ghế đang ẩn: không dò/highlight ghế. Zoom gần cho hiện từng ghế rồi chạm: viền đúng một ghế, khu/hàng/số ghế đúng vị trí.
- Kéo và pinch quanh ghế, chạm lại chính ghế đó: thông tin vẫn đúng; thử ghế ở nhiều tầng và sát mép viewport.
- Chạm lối đi, khoảng giữa ghế và mặt sân: không nhận ghế; debug highlight cũ được xóa khi tap trống ở mức ghế.
- Kéo xong thả ngón; pinch rồi lần lượt nhấc ngón trái/phải; thử CANCEL/ngắt thao tác: không có hit mới. Sau đó tap riêng một ghế vẫn hoạt động.
- Bấm Vừa khung rồi zoom lại; đổi MSG/Chase/Crypto hoặc đội khác: fit đúng, không giữ highlight/nhãn từ sân cũ. Thử dọc/ngang; ghi lại sân/thao tác nếu lệch ghế hoặc giật/đơ.

Chờ người dùng test/review 3C; chưa nghiệm thu toàn Phase 3, không chuyển Phase 4. Commit đề xuất: `feat: add indexed arena seat hit testing and inspection highlight`.

Kiểm tra cuối 3C: XML resources parse đạt; 8 Markdown files có fence cân bằng, 48 link cục bộ tồn tại; `git diff --check` đạt và staged rỗng. So baseline app/src xác nhận chỉ 5 file có sẵn được sửa đúng danh sách, cộng 3 file mới của 3C; các app files còn lại giữ nguyên. Không có kết quả Android runtime hoặc người dùng nghiệm thu mới.

## Màn sơ đồ nâng cấp và Phase 4 — 2026-11-25

**Đã triển khai; build/unit/lint và test APK compile đạt. Chưa có instrumentation runtime/Samsung hoặc nghiệm thu độ mượt/thẩm mỹ.** Người dùng giao Phase 4 rõ ràng; không coi việc giao việc là đã nghiệm thu 3B/3C hoặc đã thử trên máy.

### Chức năng và tiêu chí

- REQ-03/07/08: chọn/bỏ nhiều ghế AVAILABLE, không chọn ghế đã bán/khóa; viền chọn riêng giữ status-dot và màu nền của mọi theme. Lọc tầng/khu, xóa lọc, số vị trí/số còn trống; lựa chọn và tổng toàn bộ không mất theo lọc/LOD/reset. Danh sách thể hiện số ghế ngoài lọc, chạm hàng đó xóa lọc kèm thông báo và định vị; xóa từng hàng/xóa tất cả, list cuộn và tái sử dụng row.
- REQ-10/11/12: BottomSheetBehavior có tóm tắt count/tổng, phần chi tiết cuộn, nút Đổi ghế/Bỏ hoặc Chọn cố định dễ tiếp cận. ViewModel giữ selection/filter/replacement/focus/sheet và snapshot camera khi recreate. Không đưa dataset/index/bitmap vào Bundle. Process-death/snapshot phiên lớn vẫn là Phase 5, chưa làm trong nhiệm vụ này.
- Yêu cầu người dùng: header gọn, màu từ **homeTeamId của trận mô phỏng trong dataset**, chữ đen/trắng theo luminance; nút chính/reset cùng accent. Chọn 30 trận mẫu theo sân/đội qua điều khiển “Trận mẫu” thu gọn. Hai fixture đã kiểm logic: MSG/Knicks và Chase/Warriors. Không tạo trận NBA có thật hoặc giá mới.
- Chạm ghế mở thông tin khu/hàng/số ghế/giá/trạng thái và thumbnail **Góc nhìn mô phỏng**; chạm thumbnail mở dialog lớn với cùng nhãn. Eye position và độ cao mô phỏng khác theo vị trí/tầng/hàng; CourtRenderData dùng lại art hiện có. Không ảnh chụp, không dữ liệu sightline thật hoặc mức nhìn được đảm bảo.
- Đổi ghế thu panel, giữ ghế cũ tới khi có ghế mới hợp lệ. Hủy/tap trống/ghế khóa không làm mất ghế cũ; ghế đã có trong tập không làm trùng hoặc âm thầm giảm số lượng. Khi hủy quay về thông tin/góc nhìn ghế cũ. Mỗi action cập nhật một nguồn state.
- Camera: Canvas không đổi bounds theo sheet, không fit khi chọn/đổi/hủy/mở/thu chi tiết. Thông báo/legend cố định chiều cao, padding đáy 64dp cố định cho peek bar. Panel mở ở phía đối diện ghế theo nửa màn hình để tránh phủ điểm ghế, không dịch camera để né. Chỉ Vừa khung, đổi arena và list-row focus là hành động chủ động thay góc nhìn; rotation giữ tâm world/zoom ratio rồi clamp theo kích thước mới. Highlight fade 160ms; sheet dùng motion Material, chưa đo độ mượt trên thiết bị.

### File thuộc nhiệm vụ

Tạo:

- `geometry/SeatPerspective.java`.
- `state/ArenaSelection.java`, `ArenaSelectionViewModel.java`, `GameThemeResolver.java`.
- `ui/arena/ArenaFilterController.java`, `SeatSheetController.java`, `SeatPerspectiveView.java`.
- `res/layout/selection_item.xml`.
- `app/src/test/java/com/example/nbatickethub/state/ArenaSelectionTest.java`.
- `app/src/androidTest/java/com/example/nbatickethub/ui/arena/PhaseFourInstrumentedTest.java`.

Các đường dẫn Java main phía trên nằm trong `app/src/main/java/com/example/nbatickethub/`; res nằm trong `app/src/main/res/`.

Sửa `MainActivity.java`, `ArenaRenderData.java`, `ArenaView.java`, `ViewportTransform.java`; hai `activity_main.xml` dọc/ngang, `preview_colors.xml`, `strings.xml`; test Android `ViewportTransformInstrumentedTest.java`; `app/build.gradle.kts`, `gradle/libs.versions.toml` (khai báo ViewModel/LiveData qua catalog, không đổi AGP/SDK/Gradle/Java); runner `tools/test-foundation.ps1`; `docs/DESIGN.md`, `ROADMAP.md`, `PROGRESS.md`, `AI_LOG.md`. Tổng 26 file tạo/sửa. Không sửa assets hoặc HTML Arena Lab/mobile preview; ArenaCatalog được giữ nguyên sau khi tách resolver riêng.

### Kiểm chứng thực tế

- Trước sửa: root Wrapper `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --no-configuration-cache` **BUILD SUCCESSFUL 5s**, 1 executed/75 up-to-date (`.gradle/phase4-before.log`). Không coi cache build là kiểm runtime 3B/3C.
- Source cuối: cùng lệnh **BUILD SUCCESSFUL 1m4s**, 15 executed/61 up-to-date (`.gradle/phase4/final-verification.log`), gồm guard callback filter cũ và padding layout cố định. Checkpoint trước đó đạt 1m4s (`release-check.log`); một lượt chỉ đổi padding đạt 6s, sau đó log final-verification được chạy lại trên source cuối. Không dùng mirror.
- XML xác nhận **65 tests, 0 failures/errors/skipped**. 11 JVM tests mới kiểm toggle/tổng/idempotent remove, 300 lựa chọn không giới hạn 200, giữ ghế cũ khi trống/khóa/hủy, replace hợp lệ/trùng/ghế gốc, lọc không mất tập/tổng, focus ngoài lọc, chuyển tầng xóa khu sai, rebind cùng game/đổi game, 2 home-team themes và perspective thấp/cao khác nhau/finite. Fixture khu đã bán hết kiểm vị trí vẫn tồn tại nhưng available=0. Nhánh “không có vị trí” là dự phòng: các tầng/khu hợp lệ trong dữ liệu hiện tại đều có ghế, chưa có ca UI tạo bộ lọc 0 vị trí.
- Một lượt test trung gian thất bại do fixture thêm tầng không có section, validator từ chối đúng quy tắc. Đã sửa fixture sang section hợp lệ với inventory BOOKED; không sửa hoặc nới validator để làm test đạt. Log trung gian `.gradle/phase4/build-final.log` giữ lỗi đó; kết quả cuối ở log final-verification.
- Fallback runner sau khi thêm state sources/test: **OK (65 tests)**, JUnit 36.579s, `.gradle/phase4/foundation.log`; `./tools/test-foundation.ps1 -JdkPath 'C:/Program Files/Android/Android Studio/jbr'`. Đây là kiểm runner đã sửa, không thay build APK.
- Lint cuối **0 errors, 26 warnings**, gồm version dependency, plurals, legacy resources không dùng, overdraw/button style; không suppress để giả sạch hoặc tự nâng toolchain.
- Test Android mới có 2 ca Phase 4 (production MotionEvent/VM/controller): chọn lúc zoom, sheet hai phía không phủ điểm ghế và camera không đổi, thumbnail/dialog lớn, đổi ghế khóa/trống/hủy/thành công, filter và ActivityScenario.recreate; hai màu header theo game. Thêm 1 ca Matrix snapshot/restore ngữ nghĩa. Test APK đã compile, **chưa chạy**. `adb devices` ngoài sandbox trả danh sách rỗng; không chạy connectedDebugAndroidTest. Không có chứng cứ xoay máy thật/process death, screenshot pixel, FPS/GPU, hoặc khẳng định sửa ANR cũ.
- SHA-256 baseline: **43 file được bảo toàn** gồm 34 assets, CourtRenderData, ArenaCatalog và 7 file mobile preview. Hình học, ghế, giá/trạng thái mock, theme/court/name/logo của 30 đội không đổi. APK embeds đúng 34 assets và có ArenaSelectionViewModel/SeatPerspectiveView/SeatSheetController trong DEX.
- APK **8.537.424 byte**, SHA-256 `30a17adffe7111ec4b00cb43f95103a14dd0add60fecefd96f616b4871bd0ddf`; đường dẫn `app/build/outputs/apk/debug/app-debug.apk`. Không stage/commit/push.

### Checklist Samsung — chưa ghi nhận thực hiện

1. Chọn Knicks/MSG rồi Warriors/Chase trong Trận mẫu: header/nút/court đúng đội chủ nhà; legend trống/đã bán/khóa/đã chọn vẫn dễ phân biệt.
2. Zoom sâu rồi chạm ghế ở cả nửa trên và nửa dưới; mở/thu sheet và mở/đóng preview lớn: ghế và độ zoom không nhảy, panel không phủ điểm ghế đang xem. Thử cả màn ngang và cỡ chữ máy đang dùng.
3. So ghế sát sân với ghế tầng cao: góc nhìn có cảm giác khác, thumbnail/lớn cùng một vị trí, cả hai ghi Góc nhìn mô phỏng. Đây là review trực quan còn thiếu.
4. Đổi ghế: thử ghế mới trống, ghế đã bán/khóa, lối đi và Hủy đổi. Ghế cũ chỉ mất khi thay thành công; hủy giữ ghế cũ, pan/zoom không đổi.
5. Chọn nhiều ghế, bỏ/xóa từng hàng, lọc tầng/khu rồi xóa lọc, định vị hàng ngoài lọc và Vừa khung; kiểm tổng/số lượng. Xoay khi đã chọn/lọc/đang đổi/sheet mở: không mất ID hoặc bộ lọc, camera hợp lệ, nút Đổi ghế dễ thấy.

Khi có thiết bị ADB đã ủy quyền, chạy `./gradlew.bat connectedDebugAndroidTest`. Dừng để review màn sơ đồ/Phase 4; không làm đặt vé hoặc tự chuyển Phase 5. Commit đề xuất: `feat: complete arena seat selection filters and simulated seat views`.

Kiểm tra cuối: XML resources parse đạt; 8 Markdown files có fence cân bằng, 48 link cục bộ tồn tại; `git diff --check` đạt, staged rỗng. 43 protected hashes và 34 assets trong APK tiếp tục khớp; DEX có VM/resolver/sheet/perspective. Không có thêm kết quả Android runtime/Samsung hoặc nghiệm thu người dùng.


## Nâng cấp chọn trận → khu → preview vé → xác nhận ghế (2026-11-25)

**Đã triển khai trong phạm vi người dùng giao đến chọn ghế; chưa có nghiệm thu của người dùng.** Mục này thay trạng thái màn sơ đồ/spinner của các mục lịch sử phía trên. Hợp đồng thiết kế mới ở DESIGN mục 16, không gọi các bổ sung nhiều trận/góc nhìn/theme là yêu cầu nguyên văn của PDF.

### Thực hiện và đối chiếu tiêu chí

| Phạm vi | Kết quả triển khai | Tiêu chí / rubric liên quan |
| --- | --- | --- |
| Chọn trận | 31 card dữ liệu mẫu, gồm BOS @ NYK và MIA @ NYK cùng MSG, LAL @ GSW tại Chase; đủ tên/mã hai đội, giờ/sân/giá từ; không có bộ chọn sân độc lập | Yêu cầu 1; REQ-12/14 |
| Ranh giới dữ liệu | arenaId chọn geometry; homeTeamId chọn theme; immutable inventory một match có giá, trạng thái và loại vé theo matchId. Đổi cùng sân giữ khu/lọc/camera, xóa lựa chọn cũ; đổi sân mở toàn cảnh | Yêu cầu 1; REQ-03/12 |
| Chạm khu ở overview | Polygon + nearest-label hit-test qua inverse Matrix hiện có; highlight và mở sheet ngay, không cần pinch/focusSeat | Yêu cầu 2; REQ-01/04–06 |
| Preview/CTA | Representative seat → tap dòng đổi candidate/ảnh → CTA mới xác nhận. Booked/locked hoặc ngoài lọc không xác nhận được. Đổi ghế giữ ghế cũ đến confirm hợp lệ; ID/tổng không bị đổi khi chỉ xem vé | Yêu cầu 2; REQ-03/10–12 |
| Sheet mobile | Preview 16:9, mở toàn màn hình; vé nền trắng, giá nhấn mạnh, một ListView cuộn và CTA cố định. Dọc preview trên/vé dưới; ngang preview và vé hai cột. Scroll theo khu/lọc giữ trong ViewModel; sheet không gọi fit/zoom | Yêu cầu 2–3; REQ-09–12 |
| Renderer/theme/lọc | Court/logo/30 theme cũ; nền/họa tiết/font nhóm theo homeTeamId. Camera từ ghế, rổ cao 10ft mô phỏng và khán đài đối diện; thấp/cao/side/end khác qua tọa độ và độ cao. Lọc loại/ngân sách đồng bộ vé và mask Canvas; vài nhãn giá cache ngoài onDraw; legend giữ trạng thái | Yêu cầu 2–3; REQ-07/08/13 |

Không sửa JSON/geometry/logo/court art gốc, không dùng ảnh tham khảo làm asset của app, không thêm framework/dependency hoặc thay SDK/AGP/Java. Tất cả lịch/đối thủ ghép/giá/loại/trạng thái là mô phỏng. Tên font tiêu đề là lựa chọn UI của app, không tuyên bố font thương hiệu chính thức.

### File của nhiệm vụ này (27 file nguồn/tài liệu)

- `app/src/main/java/com/example/nbatickethub/MainActivity.java`.
- `app/src/main/java/com/example/nbatickethub/data/mock/MockMatchSchedule.java`.
- `app/src/main/java/com/example/nbatickethub/geometry/SectionHitTester.java`.
- `app/src/main/java/com/example/nbatickethub/geometry/SeatPerspective.java`.
- `app/src/main/java/com/example/nbatickethub/model/GameSeat.java`.
- `app/src/main/java/com/example/nbatickethub/state/ArenaSelection.java`.
- `app/src/main/java/com/example/nbatickethub/state/ArenaSelectionViewModel.java`.
- `app/src/main/java/com/example/nbatickethub/ui/arena/ArenaFilterController.java`.
- `app/src/main/java/com/example/nbatickethub/ui/arena/ArenaPreviewLoader.java`.
- `app/src/main/java/com/example/nbatickethub/ui/arena/ArenaRenderData.java`.
- `app/src/main/java/com/example/nbatickethub/ui/arena/ArenaView.java`.
- `app/src/main/java/com/example/nbatickethub/ui/arena/SeatPerspectiveView.java`.
- `app/src/main/java/com/example/nbatickethub/ui/arena/SeatSheetController.java`.
- `app/src/main/java/com/example/nbatickethub/ui/arena/TeamAppearance.java`.
- `app/src/main/res/layout/activity_main.xml`.
- `app/src/main/res/layout-land/activity_main.xml`.
- `app/src/main/res/layout/section_sheet_header.xml`.
- `app/src/main/res/values/strings.xml`.
- `app/src/test/java/com/example/nbatickethub/state/MatchSeatFlowTest.java`.
- `app/src/test/java/com/example/nbatickethub/geometry/SectionHitTesterTest.java`.
- `app/src/androidTest/java/com/example/nbatickethub/ui/arena/PhaseFourInstrumentedTest.java`.
- `app/src/androidTest/java/com/example/nbatickethub/ArenaPreviewInstrumentedTest.java`.
- `tools/test-foundation.ps1`.
- `docs/DESIGN.md`.
- `docs/ROADMAP.md`.
- `docs/PROGRESS.md`.
- `docs/AI_LOG.md`.

Các scripts/ảnh/log QA trong `tmp/seat-flow/` và `.gradle/seat-flow*.log` là artifact cục bộ, không tự stage. Working tree đã có thay đổi của các nhiệm vụ trước; giữ nguyên các thay đổi không thuộc danh sách trên. Không reset/clean/commit/push.

### Kiểm chứng đã quan sát

- Gradle Wrapper `assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --no-configuration-cache`: BUILD SUCCESSFUL; 72 JVM tests (65 có trước + 5 luồng match/confirmation + 2 section hit-test). Không coi số lượng test là nghiệm thu UX.
- Connected lượt đầu ở cỡ mặc định khoảng 411dp qua ca PhaseFour cũ trước thay đổi pin preview. Lượt 360dp đầu phát hiện lỗi thật: adapter còn ID sân cũ khi thay dataset, gây NPE ở TicketAdapter.getView. Đã xóa adapter và preview ngay khi bắt đầu load, giữ nguyên test đổi sân. Không nới assertion để làm test qua.
- Chạy lại ở **360×640dp** bằng override tạm 945×1680px / 420dpi: `assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.nbatickethub.ui.arena.PhaseFourInstrumentedTest --no-configuration-cache` **BUILD SUCCESSFUL 1m48s**, 77 tasks; **2 Android tests, 0 failures/errors/skipped**. Qua luồng overview/candidate/CTA/blocked replacement/recreate/same-arena/new-arena và kiểm preview 16:9, còn ít nhất 48dp danh sách vé, low/high preview pixels khác. Log `.gradle/seat-flow-360.log`. Cỡ emulator được khôi phục trong finally.
- Lint ở lượt này 0 errors/49 warnings; phần lớn là resource cũ không còn dùng, version dependency và style/overdraw. Không nâng toolchain hoặc suppress để che kết quả. Kết quả bản cuối và ảnh ở phần bổ sung dưới.

### Giới hạn và điểm dừng

Chưa có review của người dùng/Samsung, đo FPS/GPU/heap hoặc kiểm chứng sightline thực tế. Góc nhìn do renderer mô phỏng, không phải ảnh chụp. Một lần System UI của emulator báo ANR khi vừa khởi động; không quy kết đó là crash app hoặc nhận đã chữa ANR. Phần giữ state giới hạn trong configuration change, không nghiệm thu process death/Phase 5. HTML prototype không được thay đổi trong nhiệm vụ Android này.

Đề nghị review: từ card đầu vào toàn sân → chọn khu và vé; so khu sát sân/bên hông/sau rổ/tầng cao; mở lớn; xác nhận/đổi/hủy; kiểm lọc và giữ vị trí cuộn; đổi hai trận MSG rồi Warriors và xoay máy. Người dùng chưa xác nhận đã thực hiện các bước này.

Dừng tại chọn ghế, chờ duyệt. Không có vấn đề phạm vi nào cần xin phép thêm. Commit đề xuất: `feat: add match-scoped section ticket selection`.


### Bản bàn giao cuối — bằng chứng sau sửa lỗi và thu gọn thông tin vé

- **Build/JVM/lint:** `assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest` bằng Wrapper, `--no-configuration-cache`; **72 JVM tests, 0 failures/errors/skipped**. Lint **0 errors/52 warnings**; không suppress hoặc đổi phiên bản công cụ. Log bản cuối `.gradle/seat-flow-release-360.log`.
- **360×640dp:** override tạm 945×1680px với 420dpi, lọc test theo package `com.example.nbatickethub.ui.arena`: **13 tests, 0 failures/errors/skipped**, gồm 3 PhaseFour, 6 ViewportTransform, 2 SeatInspection, 1 ArenaCamera và 1 ArenaTheme. Bao gồm inverse Matrix/pan/pinch/biên, cache giữ khi đổi theme, overview section tap, candidate/CTA, blocked replacement, đổi trận cùng sân/khác sân, recreate, xoay ngang/dọc, ảnh thấp/cao khác và fullscreen không đổi camera. XML: `tmp/seat-flow/results-release-360.xml`.
- **Khoảng 411.4×914.3dp:** kích thước gốc 1080×2400px / 420dpi, chạy lại **3 PhaseFour tests, 0 failures/errors/skipped**, log `.gradle/seat-flow-release-411.log`, XML `tmp/seat-flow/results-release-411.xml`. Cỡ emulator được khôi phục trong finally sau lượt 360dp. Test lần này kiểm **getGlobalVisibleRect** của vé/CTA: không chỉ có chiều cao layout mà nằm trong màn hình; danh sách vẫn còn tối thiểu 48dp sau khi preview vé. CTA chờ có candidate mới hiện; dòng mô tả candidate một dòng để không lấn vùng vé.
- **QA ảnh:** đã lấy 6 PNG cho mỗi cỡ màn: overview, low-section, high-section, ticket-preview, fullscreen và landscape. [Toàn cảnh 360dp](../tmp/seat-flow/qa-360-final/overview.png), [khu thấp](../tmp/seat-flow/qa-360-final/low-section.png), [vé đang xem](../tmp/seat-flow/qa-360-final/ticket-preview.png), [toàn màn hình](../tmp/seat-flow/qa-360-final/fullscreen.png); [khu thấp 411dp](../tmp/seat-flow/qa-411-final/low-section.png), [tầng cao](../tmp/seat-flow/qa-411-final/high-section.png), [ngang](../tmp/seat-flow/qa-411-final/landscape.png). Kiểm tra ảnh để xác nhận khu thấp/cao có phối cảnh/độ cao khác, mặt sân/rổ/khán đài hiện theo khung mô phỏng. Không coi ảnh này là người dùng đã nghiệm thu.
- **Lỗi được sửa trong quá trình nghiệm tra:** adapter giữ ID sân cũ gây NPE khi đổi arena; `layout_gravity=bottom` cộng vị trí với BottomSheetBehavior đẩy vé/CTA ngoài màn hình (đổi sang top|end và tăng assertion vùng nhìn thấy); mất active pointer trong MOVE vẫn cho UP thành tap (hủy cả gesture, giữ nguyên test hồi quy cũ). Lượt rộng trung gian 12/13 qua, lỗi pointer ở `.gradle/seat-flow-360-regression.log`; bản bàn giao cuối 13/13 qua. Lỗi hình học/camera không được che bằng việc bỏ test. File ảnh từ thư mục app bị harness xóa sau uninstall, nên QA sau chuyển sang Download trên emulator rồi pull về workspace; đây là thao tác test, không phải production I/O.
- **Artifact:** [APK debug](../app/build/outputs/apk/debug/app-debug.apk), **8,550,237 byte**, SHA-256 `0f969a21d2c5acf1e3458b4c3800c81ebede8a83982a42881ec7fb2c087c79f8`. Toàn bộ **34 asset files** trong APK khớp byte với source hiện tại; Git không có diff assets. XML resources parse và kiểm Markdown/local links thực hiện sau cập nhật; `git diff --check` đạt. Staged paths: **0**; AI không stage/commit/push.

Các kết quả emulator là bằng chứng kiểm thử do AI thực hiện, chưa thay kiểm tra trên Samsung hoặc xác nhận người dùng. Không có đo FPS/GPU/heap và không nghiệm thu process death. Đã cập nhật PROGRESS/AI_LOG/DESIGN/ROADMAP; giữ điểm dừng để người dùng duyệt. Không làm thêm chức năng sau chọn ghế.


## Đồng bộ HTML preview cho QA — 2026-11-25

Theo yêu cầu mới, tái dùng prototype cũ tại `tools/arena-preview/index.html`, renderer và 30 payload hình học/theme Java đã xuất. Chỉ sửa preview; không sửa Android hoặc assets/export gốc. Đã thêm 31 trận mẫu theo lịch MockMatchSchedule, cùng công thức hash/trạng thái/giá/loại vé; chọn khu từ overview, representative/candidate/CTA xác nhận, vé theo khu, đổi trận cùng sân giữ khu/lọc/camera và xóa lựa chọn, đổi sân fit; preview có rổ/khán đài, 16:9/fullscreen, theme và lọc loại/ngân sách. Đây là HTML mô phỏng phục vụ QA, không phải app Android hoặc booking thật.

File sửa: `tools/arena-preview/index.html`, `mobile.js`, `mobile.css`, `selection-model.js`, `seat-perspective.js`, `arena-renderer.js`, `source-data.js`, `test-preview.cjs`, `README.md`; `docs/PROGRESS.md`, `docs/AI_LOG.md`. Source-data sinh lại từ 30 theme/geometry snapshot và manifests sẵn có, không tạo tọa độ ghế mới.

Kiểm tra: `node --check` các JS thay đổi và `node tools/arena-preview/test-preview.cjs` đạt. Test host dùng dữ liệu thật của prototype + DOM/Canvas doubles, kiểm 31 trận/30 đội, preview chưa chọn, xác nhận/blocked, chạm khu ở overview, danh sách vé, fullscreen, đổi cùng sân giữ lọc/camera và đổi arena reset. Browser host báo unavailable: chưa kiểm pixel/fit trong browser, không lấy test doubles làm nghiệm thu UI. Không chạy lại Gradle vì không sửa Android. Hướng dẫn QA ở `tools/arena-preview/README.md`.

Mở file HTML trực tiếp và Ctrl+F5 để QA ở 360–412px; chờ người dùng review. Không commit/push. Commit đề xuất: `feat: sync HTML seat preview with match and section flow`.

## QA HTML Phase 4 — 2026-11-26

Lượt này tiếp tục phần bị ngắt, chỉ QA preview hiện có; không thay đổi code Android/HTML vì chưa phát hiện lỗi ứng dụng cần sửa. Các thay đổi lịch tương đối và bộ lọc đã có trước lượt QA được giữ nguyên. Kết quả dưới đây thay cho giới hạn browser unavailable của mục HTML trước, không thay bằng chứng Android.

- Mở trực tiếp `tools/arena-preview/index.html` bằng Chrome Guest, DevTools Responsive **390 × 844 CSS px**, múi giờ Asia/Saigon. Browser connector báo host unavailable nhưng điều khiển cửa sổ Chrome bằng Computer Use hoạt động; không cần cài browser automation.
- **Đạt trên Chrome:** mặc định 7 ngày gồm 26/11–2/12, nhóm theo ngày; Hôm nay có BOS@NYK và LAL@GSW; chọn 27/11 bằng lịch chỉ còn MIA@NYK. Chọn Knicks chuyển sang mọi trận sắp tới, có cả sân nhà/khách và trận 6/12 ngoài 7 ngày. Chỉ sân nhà còn đúng ba trận BOS/MIA/LAL tại MSG; kết hợp ngày 27/11 còn một trận. Xóa lọc về 7 ngày/Tất cả đội và ẩn Chỉ sân nhà. Quay lại danh sách giữ bộ lọc.
- **Đạt trên Chrome:** từ toàn cảnh chạm nhãn L05 mở sheet, góc nhìn và vé ngay, không zoom. Cuộn tới R1 ghế 9, chạm để cập nhật góc nhìn rồi bấm Chọn ghế: 1 ghế/86,25 US$. Đổi ghế giữ khu/vị trí cuộn và ghế cũ; chạm R1 ghế 10 chỉ đổi preview, xác nhận mới thay ghế. Thu/mở sheet giữ toàn cảnh, không nhảy bản đồ; CTA nằm trong khung mobile. Chạm U12 ở toàn cảnh cho góc nhìn cao/rộng khác rõ L05.
- **Đạt trên Chrome:** đổi BOS@NYK → MIA@NYK cùng MSG giữ L05 và toàn cảnh, không mang ghế cũ (0 ghế); giá khu/vé đổi **86,25 → 91,50 US$**, đối thủ/giờ đổi đúng; loại R1 ghế 6 đổi VIP sang Tiêu chuẩn, ghế 7 đổi Tiêu chuẩn sang VIP trong danh sách vé trận mới.
- **Kiểm tra host:** `node tools/arena-preview/test-preview.cjs` PASS (33 trận tương đối/30 theme, date/team/home filters, loại trận đã bắt đầu, confirmation/blocked, overview, fullscreen, same-arena camera/filter, new-arena reset). DOM/Canvas doubles chỉ chứng minh logic; kiểm tra hình ảnh/thao tác nêu trên chạy riêng trên Chrome. `node --check tools/arena-preview/mobile.js`, `node --check tools/arena-preview/match-list.js` và `git diff --check` đạt; Git có cảnh báo LF/CRLF ở file cũ, không có lỗi whitespace. Staged paths: 0.
- **Giới hạn:** lượt này chỉ QA HTML ở 390px; không chạy lại Gradle/emulator, xoay Android hoặc nghiệm thu 360/412dp. Loại trận đã bắt đầu được kiểm tra bằng host test, không đợi đồng hồ Chrome qua giờ bắt đầu. Chưa QA thủ công mọi đội, fullscreen hoặc pan/pinch ở mức zoom khác; test host có kiểm tra camera số. Không suy ra người dùng đã nghiệm thu. Những kết quả Android trước chỉ áp dụng đúng phiên bản đã ghi, không chứng minh mọi thay đổi lịch mới đã chạy thiết bị.

Mở lại: Chrome → Ctrl+O → chọn `D:\24tn-fitus\project\nba-tickethub\tools\arena-preview\index.html` → F12, bật Device Toolbar và đặt 390 × 844; Ctrl+F5 nếu đang giữ trang cũ. Không cần local server; giữ nguyên các file JS/CSS và thư mục dữ liệu đi kèm.

Chỉ cập nhật `docs/PROGRESS.md`, `docs/AI_LOG.md` trong lượt QA này. Dừng chờ review, không commit/push. Commit đề xuất cho phần ghi nhận QA: `docs: record Phase 4 mobile preview QA`.


## Yêu cầu xuất bản main sau 6B — 2026-11-26

Người dùng yêu cầu `push len main`, cho phép commit/push gói source/resource/test/HTML/tài liệu 6A+6B (6B phụ thuộc nền 6A còn local). Giữ nguyên lịch sử điểm dừng trước đó; yêu cầu mới không đồng nghĩa nghiệm thu browser/Samsung. Gói 33 file theo allowlist, loại PDF/công cụ cũ/generated output/cache/bí mật. Kết quả kiểm thử cùng source ở mục 6B; remote được kiểm SHA sau khi push. Tiêu đề README preview và DESIGN cập nhật phản ánh 6B.

## 2026-11-27 — Kỹ thuật bản nộp sau khi người dùng chốt UI

Phạm vi hiện hành: người dùng đã duyệt UI và giao hoàn tất kỹ thuật, build/JVM/lint/Android, checklist Samsung/video và rà gói nộp. Chỉ sửa lỗi luồng chấm bài trên code local; giữ nền theo homeTeamId, geometry/decor/seat palettes/Canvas/góc nhìn, không đổi framework/toolchain, không commit/push. Các mục tạm hoãn kiểm thử UI ở trên là lịch sử, được thay bằng kết quả của nhiệm vụ này.

### Lỗi và kiểm chứng trong quá trình sửa

- Lần ép chạy lại Wrapper `assembleDebug testDebugUnitTest lintDebug --rerun-tasks --no-configuration-cache`: assemble và 91 JVM đạt; lint chặn bởi Orientation của match_day_strip (1 error/116 warnings). Sửa bằng khai báo horizontal đúng chiều mặc định, không baseline/suppress.
- AVD ban đầu không kết nối. Khởi động lạnh AVD có sẵn, không wipe; reconnect offline, đọc ANR của com.android.systemui và chọn Wait. Giữ riêng log môi trường, không gán các ANR hệ thống cho app. Log `.gradle/submission-emulator-*.log`, `.gradle/submission-device.log`.
- Lượt thử nhóm method chỉ thực sự chạy ca đầu; runtime log phát hiện vòng lặp requestLayout mỗi frame ở SeatPerspectiveView. SeatSheetController chỉ set LayoutParams ảnh khi kích thước đổi; không đổi kích thước/renderer. Dừng lượt đang treo bằng force-stop app để áp dụng sửa, không coi lượt gián đoạn là lỗi nghiệp vụ đã xác nhận.
- Lượt lọc nhiều class thực tế chỉ chạy ArenaPreviewInstrumentedTest: **4/4 đạt**, gồm 30 sân vẽ dọc/ngang, đổi trận/recreate, worker/stale loads, 30 home teams. Build/JVM/lint cũng đạt: **91/91 JVM, lint 0 error/116 warnings**. Log `.gradle/submission-related.log`. Không nhận lượt này là đủ nhóm 11 ca cũ.
- Toàn suite trung gian không lọc: **32/36 đạt, 4 fail, 0 errors/skipped**, `.gradle/submission-full.log`; XML lưu tại `tmp/submission-validation/full-first/`. Hai ca dùng đường đi/cửa sổ cũ: lịch cần mở Filters rồi picker đội; checkout cần chọn root dialog. Hai ca phát hiện thiếu chiều cao danh sách sheet ngang: PhaseFour rotation và Rubric regular sheet. Giữ các assertion vùng nhìn thấy 48dp, state, selection và dữ liệu.
- Sửa setup test theo Home/Schedule/chi tiết hiện tại; kiểm 30 đội qua cả East/West; giá USD, cuộn tới CTA trước khi kiểm vùng nhìn thấy. Lịch chọn ngày từ dải ngày thật, kiểm bỏ điều kiện home bằng trạng thái switch hiện tại. Checkout dùng matcher dialog. Một lượt compile test lỗi do hai import pressBack; đã gọi rõ Espresso.pressBack, không đụng assertion.
- Sửa chia chiều cao sheet: header gọn ở khung thấp, bỏ footer trống của demo; bảo đảm vé cuộn có chỗ, map còn tương tác phía trên hoặc bên trái sheet. Giới hạn sheet dọc theo vùng Canvas thật (không đếm filter/legend); nhãn Details/Collapse cập nhật kể cả Behavior khôi phục cùng trạng thái và không phát callback. Không đổi camera khi thu/mở sheet.
- Bổ sung **Đến 25 USD** vào spinner hiện có để thao tác lọc rỗng ngay trong demo, giữ selection và Xóa lọc về 200 vị trí. Kiểm qua Espresso/control thật, không chỉ gọi reducer. Thêm kiểm bitmap nền theo homeTeamId và chạm xuyên hierarchy vào Canvas; bổ sung assert camera Reset, cuộn đến ghế cuối, giữ lựa chọn/lọc và bố cục sau xoay.
- Chạy lại nhóm liên quan, loại ArenaPreview đã qua khỏi lượt này: **33/33 đạt, 0 failures/errors/skipped**, `.gradle/submission-fixes-rerun.log`, XML `tmp/submission-validation/related-pass/`. Đây là kết quả trước bổ sung kiểm tra khung 360dp cuối; không cộng số ca giữa các lượt. Ảnh `tmp/submission-validation/qa-411/` cho thấy list cuộn và map còn vùng bên trái ở landscape; không xem ảnh này là Samsung hoặc nghiệm thu người dùng.

### Rà hồ sơ và phạm vi file

8 commit thật phân bố 24–26/11/2026. `git ls-remote --heads origin main` trả về `4dc4e9b73597193dde143357b119c77b8c659bc0`, bằng HEAD. Remote truy cập được trong phiên, chưa kiểm quyền công khai/tài khoản khác và chưa có sửa đổi local trong commit đó. Staged trống; không thêm/sửa lịch sử. Danh sách 367 đường dẫn tracked/untracked để tự review tại `tmp/submission-validation/submission-files.txt`; không phải staged allowlist hoặc xác nhận mọi file đều cần nộp. Không thấy local.properties/khóa ký/APK/.env trong tracked paths được kiểm tra. README/PDF và nhiều Java/resources/scene vẫn untracked cần người dùng review trước khi add, commit và push.

File chỉnh riêng trong nhiệm vụ này: README; PROGRESS; AI_LOG; Java ArenaFilterController/SeatSheetController; resources match_filters/strings; Android tests ArenaPreview/MatchCalendar/PhaseFive/PhaseSix/SeatFinder/PhaseFour/RubricDemo. Không nhận toàn bộ dirty worktree là thay đổi của lượt này. README có kịch bản Samsung/video khoảng 4 phút, nhóm source dự kiến nộp và trách nhiệm tự điền link thật. Người dùng đã chốt UI, chưa xác nhận tự chạy Samsung, hiểu/review các sửa kỹ thuật hoặc quay/đăng video. Commit gợi ý: `fix: stabilize seat sheet layout and submission regression tests`.

Bổ sung trong kiểm tra màn thấp: lượt 360×640dp đầu chạy 19 ca, 15 đạt/4 fail (0 errors/skipped). Hai ca PhaseFour thiếu 48dp danh sách vé, ca sheet demo không còn Canvas đủ cao khi ngang, ThemeStudio chọn nhầm root Activity đang mất focus. Log `.gradle/submission-360.log`, XML `tmp/submission-validation/results-360/`. Giảm footer riêng layout-land từ 112 xuống 72dp (vẫn giữ CTA 52dp), thu khoảng cách và mô tả phụ của preview chỉ khi khung thấp; giữ preview, sân và màu. ThemeStudio test chỉ rõ dialog root; không bỏ assertion Apply/Cancel/persistence/camera/selection. Bổ sung file thay đổi: `res/layout-land/activity_main.xml`, `ui/arena/ThemeStudioInstrumentedTest.java`. Nút thu/mở sheet cũng được đồng bộ nhãn sau restore khi Behavior không phát callback. Override kích thước chỉ trên AVD, khôi phục trong finally; không đổi cấu hình máy phát triển.

### Kiểm chứng cuối — 27/11/2026

Wrapper trên bản code cuối: `./gradlew.bat assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest --no-configuration-cache`.

| Kiểm tra | Kết quả thực tế cuối |
| --- | --- |
| assembleDebug | BUILD SUCCESSFUL; lệnh gộp hoàn tất sau 9m03s, 77 tasks (19 executed, 58 up-to-date) |
| testDebugUnitTest | 91 tests, 0 failures, 0 errors, 0 skipped; report hợp lệ theo inputs Gradle, task lượt cuối UP-TO-DATE |
| lintDebug | 0 errors, 116 warnings; không suppress/baseline hoặc nâng toolchain |
| connectedDebugAndroidTest, toàn suite không lọc | **37 tests, 37 pass, 0 failures, 0 errors, 0 skipped**, AVD API 37 ở **360×640dp**, gồm xoay ngang/dọc |

Log cuối `.gradle/submission-final-all.log`; XML và logcat sao lưu `tmp/submission-validation/final-all/`. Các lượt 32/36, 33/33, 15/19, 18/19 và 19/19 ở trên là lịch sử debug riêng, không cộng thành số ca của bản cuối. Lượt đo riêng chỉ ra Canvas ngang 125px < ngưỡng 48dp = 126px; footer cuối 64dp (CTA vẫn 52dp). Bỏ paddingBottom 64dp riêng ArenaView layout-land vì nó có thể làm viewport không còn chiều cao hợp lệ ở khung nhỏ; assertion cuối kiểm camera.isReady và vùng drawable/touchable thực, không tính padding là Canvas. Giữ nguyên renderer/geometry/decor/palette/court assets/góc nhìn; chỉ điều chỉnh chrome và khoảng cách ở khung thấp. Kích thước AVD đã khôi phục về physical 1080×2400px / 420dpi trong finally; không đổi cấu hình máy phát triển.

APK: `app/build/outputs/apk/debug/app-debug.apk`, 13,604,336 bytes; SHA-256 `150cfcadaf5167271104d01f802b52feeb7d250289ba4853a41834207d41e4ac`. Đối chiếu đủ 65 file assets trong APK với source: 0 mismatch. APK/build/log/ảnh là artifact cục bộ, không đưa vào Git. Lint còn 116 warnings, chủ yếu resource không dùng, style/overdraw, plural và gợi ý version; không coi 0 error là 0 warning.

| Yêu cầu đề | Bằng chứng trên Android cuối / giới hạn |
| --- | --- |
| REQ-01–03, 07: 200 đối tượng, một Canvas, phân khu, trạng thái, legend | RubricDemo test xác nhận mặc định ARENA, 200 ID duy nhất, đủ 3 category, hit-test toàn bộ geometry; chọn/bỏ qua touch và list. ArenaPreview vẽ 30 sân bằng Canvas dọc/ngang; đọc Java/XML xác nhận không dùng 200 View/Button thay ghế. Legend và trạng thái có trên native screen; không giả dữ liệu giao dịch thật. |
| REQ-04–06: pan/pinch/tọa độ/biên | ViewportTransform dùng Matrix Android thật: round-trip, moving midpoint, clamp min/max/pan và reset; ArenaCamera gửi MotionEvent hai ngón, nhấc từng ngón rồi kéo; SeatInspection và demo kiểm tap trong/ngoài biên sau transform, cancel/drag không tạo tap. Đây là input tổng hợp trên emulator; cảm giác hai ngón thật còn cần Samsung. |
| REQ-08–09: lọc/rỗng/xóa lọc/Reset | Espresso chọn Đến 25 USD trên spinner thật → matchingCount 0, đúng thông báo và selection ngoài lọc; Xóa lọc → 200, giữ ID. Reset qua nút thật sau zoom/pan, so camera mặc định, giữ selection/budget qua recreate và xoay. |
| REQ-10–12: sheet/state/dọc-ngang | Canvas cập nhật list; chạm dòng highlight, Xóa cập nhật Canvas. Sheet thường thấy đủ vùng vé tối thiểu 48dp, cuộn tới mục thứ 20, map drawable/touchable tối thiểu 48dp phía trên/bên trái, camera còn ready; giữ IDs/filter và nhãn thu/mở đúng sau xoay. PhaseFour kiểm CTA/vé thực sự nằm trong màn hình, preview thấp/cao khác và 16:9. |
| Bổ sung người dùng: scene đội nhà, decor/góc nhìn | Native test đối chiếu bitmap scene đúng homeTeamId qua đủ 30 đội, scene không clickable/focusable; root dispatch chạm xuyên hierarchy vào Canvas. ThemeStudio giữ render data/camera/selection; không sửa court/stands/seat palettes/assets. Your View vẫn mô phỏng. |
| REQ-13–14: hiệu năng/ổn định/build | Build/JVM/lint và toàn native suite đạt; kiểm tái dùng Path/cache, I/O worker/stale loads, xử lý pointer/rotation/booking conflicts. **Chưa đo FPS/GPU/độ mượt trên Samsung**, không dùng ảnh hoặc thời gian build làm bằng chứng hiệu năng. |
| REQ-15–18: Git/video/README/AI | 8 commit thật và remote HEAD đã rà; README/AI_LOG cập nhật. Còn người dùng tự review mã, commit/push bản local, kiểm truy cập repository bằng người khác, quay/đăng video 01–05 phút và điền link thật. Không ghi nhận thay người dùng đã hiểu/test hoặc nghiệm thu kỹ thuật. |

Đã xem hai ảnh native cuối ở `tmp/submission-validation/qa-final-all/demo-sheet-portrait.png` và `demo-sheet-landscape.png`: list cuộn tới cuối, nút thu/mở và Continue hiện; ở 360dp một số nhãn header/dropdown rút gọn, vùng map khi mở sheet hẹp. Bộ ảnh chỉ là QA emulator ở font/cỡ mặc định; Samsung/độ mượt và thẩm mỹ bản Android thực còn cần người dùng tự kiểm. Không coi host preview hoặc bộ ảnh là video nộp bài.

Danh sách đầy đủ **16 file chỉnh trong nhiệm vụ kỹ thuật này**, ngoài các local changes đã có: `README.md`, `docs/PROGRESS.md`, `docs/AI_LOG.md`; `app/src/main/java/com/example/nbatickethub/ui/arena/ArenaFilterController.java`, `SeatSheetController.java`; `app/src/main/res/layout/match_filters.xml`, `layout-land/activity_main.xml`, `values/strings.xml`; `app/src/androidTest/java/com/example/nbatickethub/ArenaPreviewInstrumentedTest.java`, `MatchCalendarInstrumentedTest.java`, `PhaseFiveInstrumentedTest.java`, `PhaseSixInstrumentedTest.java`, `SeatFinderInstrumentedTest.java`, `ui/arena/PhaseFourInstrumentedTest.java`, `RubricDemoInstrumentedTest.java`, `ThemeStudioInstrumentedTest.java` (ba file cuối cùng thuộc package ui/arena). Không tạo class production, không thêm dependency.

README có checklist Samsung/video khoảng 4 phút, link video để người dùng tự điền và hướng dẫn review nhóm source/untracked. README/PROGRESS/AI_LOG đã cập nhật; chưa stage/commit/push. Các kiểm tra tài liệu và Git cuối được ghi sau phần này nếu có phát sinh; dừng để người dùng review, không chuyển phase. Commit đề xuất: `fix: stabilize seat sheet layout and submission regression tests`.

Kiểm tra bàn giao sau suite: cài APK bằng `adb install -r` thành công; `am start -W` trả Status ok, COLD, TotalTime 31,170ms trên emulator lần này (không coi là benchmark Samsung). Hierarchy sau tải xác nhận `200-position demo`, `200/200 vị trí · 0 lựa chọn ngoài lọc`, contentDescription 20 section/200 ghế; ảnh `tmp/submission-validation/default-final.png` đã xem, thấy toàn cảnh/phân khu/legend/nền Knicks và 0 ghế chọn. Thời gian mở app, chữ/nút và độ mượt cần thử thật trên Samsung. Quét link local trong README/PROGRESS/AI_LOG: 0 đích thiếu; `git diff --check` đạt (chỉ cảnh báo LF/CRLF); staged rỗng. Remote main đọc lại vẫn khớp HEAD 4dc4e9b, không commit/push. Không có kết quả review/test Samsung hoặc link video mới do người dùng cung cấp.


## 2026-11-27 ? Thanh cu?n danh s?ch gh? theo theme

?? ch?nh Android v? CSS ?ang ???c index.html s? d?ng theo ?nh ng??i d?ng: thumb 3dp bo tr?n tr?n track t?i, t? ?n khi kh?ng c?n cu?n, ch?a kho?ng c?nh danh s?ch; tay n?m ngang 44?4dp l?y m?u nh?n ? ?? m? 40%. Android d?ng SeatListView k? th?a ListView, v? indicator t? scroll range/extent/offset n?n d?ng ???c t? minSdk 24; gi? nguy?n x? l? ch?m, adapter, v? tr? cu?n, ch?n gh?, pan/zoom v? h?nh vi Bottom Sheet. setUiPalette truy?n resolved accent n?n theo Your Colors/Follow home team nh? n?t ??t v?. HTML d?ng var(--accent), c? list v? v?ng sheet-body kh?ng c?n scrollbar tr?ng. S?a n?n list tr?ng v? divider ? c? hai XML sau khi th?y ?nh native l??t ??u.

File: SeatListView.java (m?i), SeatSheetController.java, drawable/seat_sheet_handle.xml (m?i), layout/activity_main.xml, layout-land/activity_main.xml, tools/arena-preview/pdf-layout.css; README/PROGRESS/AI_LOG. Kh?ng s?a renderer/geometry/asset s?n ho?c d? li?u v?/l?ch.

Ki?m tra: Node test-preview.cjs v? test-theme-studio.cjs PASS (host doubles); XML hai chi?u parse ???c, git diff --check ??t. Wrapper assembleDebug/testDebugUnitTest/lintDebug/connectedDebugAndroidTest v?i class PhaseFourInstrumentedTest: l??t ??u 99 JVM, 3 Android ??t. Sau ch?nh n?n c?nh list/?? s?ng grip, assembleDebug/lintDebug v? c?ng nh?m Android ch?y l?i: BUILD SUCCESSFUL, 3 pass/0 fail/error/skipped; lint 0 l?i/118 c?nh b?o. JVM ch?y tr??c hai thay ??i resource cu?i, Java kh?ng ??i. Kh?ng ch?y l?i to?n suite 39 trong l??t n?y. Log .gradle/seat-scrollbar-fix.log v? .gradle/seat-scrollbar-final.log. ?? xem ?nh tmp/seat-scrollbar/low-section-final.png: track/thumb m?nh, kh?ng c?n gutter tr?ng. ??y l? ?nh fixture native, kh?ng ph?i b?ng ch?ng pixel HTML ho?c Samsung.

APK output/apk/NBA-TicketHub-2026-27-debug.apk ???c copy l?i, 13,677,594 bytes, SHA-256 207ef0ead1c644f112898af7277a67aac79b0eac8ef890593cb6de3016ab410a; adb install -r th?nh c?ng sau cleanup test. Preview m? tools/arena-preview/index.html, Ctrl+Shift+R. C?n ng??i d?ng duy?t h?nh/m?u tr?n Chrome/Edge v? Samsung. Ch?a commit/push. ?? xu?t: `fix: theme seat list scrollbar and sheet handle`.

Ki?m tra ??ng g?i cu?i: lint ph?t hi?n th?m 2 c?nh b?o RtlSymmetry v? paddingEnd; ?? khai b?o paddingStart="0dp" (gi? nguy?n kho?ng tr?i m?c ??nh), assembleDebug/lintDebug ch?y l?i ??t 0 l?i/118 c?nh b?o; log .gradle/seat-scrollbar-package.log. Kh?ng suppress c?nh b?o. Ba Android tests ch?y ngay tr??c khai b?o resource t??ng ???ng n?y; kh?ng tuy?n b? ch?y l?i to?n suite.


## 2026-11-28 - Main Android app aligned with approved HTML

Scope: main product screens and real NBA booking, following the user's clarification that the 200-position assessment demo is not the visual target. See docs/UI_PARITY.md for screen/file mapping. Android remains Java/Views/XML, with existing Canvas, court assets/scenes, geometry and hit-testing. HTML's approved layout is the reference; only its preceding Filters implementation was changed. Local work preserved, no stage/commit/push.

Implemented: Material Dark instead of system-dependent light surfaces; clear inherited button tint, flat controls; offline Inter/Archivo weights; Home header/hero/upcoming cards; transparent logos; nav icons/labels/active indicator; Games date strip/month card; all 30 team cards (fixed collapsed last rows); compact Your Colors/Account dialogs; My Tickets spacing; Seat Map header/legend; theme-aware Filters and safe footer. Reset waits for pending layout before animation; initial unchanged Spinner callbacks no longer invalidate restored search. No camera transform or seat geometry algorithm was rewritten.

Verification: final Wrapper assembleDebug/testDebugUnitTest/lintDebug + AppUiParityInstrumentedTest SUCCESSFUL (.gradle/android-parity-dark-theme-final.log). JVM 101 pass, 0 failure/error/skipped. Lint 0 errors/169 warnings; fixed RestrictedApi and API-level theme attributes rather than suppressing lint. XML parses and git diff --check passed. Main app test 1/1 covers actual NBA match MIL @ DET, real court, filter apply/clear, selecting two seats, both conferences with 15 measured cards each and screenshots. Filters 2/2, SeatFinder 2/2, RubricDemo reset/rotation 4/4, RealSchedule 2/2 reruns passed. These are 11 distinct related cases; repeating runs does not increase unique case counts.

Initial full Android run: 37/41 pass, four fail. Read logs and fixed the causes: outdated 24h clock assertion updated to the HTML 12h format while preserving the Vietnam time check; restored finder results canceled by initial Spinner events; Reset interrupted by chip-driven relayout; Filters lifecycle/Back reopening stabilized. Groups rerun without removing behavioral assertions. The full 42-case suite was not run again after final visual polish. Per-group XML: tmp/ui-parity/. Final capture run occurs after switching to Material Dark; it is not counted as another unique test.

Chrome headless loaded file:// preview with an isolated QA profile. 360/390/411/430px: no overflow and CTA inside frame; apply/clear draft and two-seat adjacency checked. Main references: Home/Charlotte, MIL @ DET/Detroit with Follow home true. Native emulator 1080x2400 density420, content about411x866dp; paired HTML411x866. Eleven original emulator PNGs, HTML screenshots and compare.html saved under output/ui-review-2026-11-28; validation.json contains counts/hash. Gallery uses CSS to crop OS bars, does not alter original PNGs. Visually reviewed Home, Games/month, Teams, Colors, Seat Map, Filters and selected seat views. Native controls/touch areas and font rasterization retain platform differences; no claim of pixel-identical OS chrome.

Samsung connected and earlier intermediate APKs installed/opened. User hid video overlay, then requested emulator first while using another app; no final Samsung screenshot acceptance claimed. Emulator final APK installed/launched Status ok/COLD (4310ms local observation, not performance benchmark). Samsung final update status recorded below after adb returns. User has not accepted the final native UI or recorded video. Video/report/commit/push remain user's work.

APK: output/apk/NBA-TicketHub-2026-27-debug.apk; 13,721,465 bytes; SHA-256 f67ae19f6ff2e5d809e2359cb55074e8935766b68331cbabf06c7aab4c2950ba. Suggested commit: fix: align native app screens with approved HTML reference. Keep Filters feature as a separate real-change commit if desired.

Final device update: adb install -r of the delivery APK on Samsung SM-A556E returned Success. The app was not brought to foreground because the user chose emulator-first review. No final Samsung screenshot acceptance is claimed.


## 2026-11-28 - Follow-up matching user comparison screenshots

Native Home, Games and Teams corrected against unchanged approved HTML. Details and changed source files are recorded in AI_LOG/UI_PARITY. Final Gradle Wrapper run: assembleDebug, testDebugUnitTest, lintDebug and connectedDebugAndroidTest restricted to AppUiParityInstrumentedTest; log .gradle/ui-format-delivery.log reports BUILD SUCCESSFUL. JVM {'tests': 101, 'failures': 0, 'errors': 0, 'skipped': 0}; Android app UI {'tests': 1, 'failures': 0, 'errors': 0, 'skipped': 0}; lint 0 errors/171 warnings. This Android case covers main-app screen capture, both 15-team conferences, real-game routing, Filters apply/Clear and adjacent pair selection. Entire suite not rerun for this correction.

APK output/apk/NBA-TicketHub-2026-27-debug.apk: 13722209 bytes; SHA-256 2b2f6d69d6636fb867ca584b1c9c88a3187c7a1d01a54e94b47a414ae43167a0. Samsung adb install -r returned Success, without foregrounding the user's device. Final Samsung visual approval remains pending. Updated emulator/HTML gallery and standalone comparison PNGs in output/ui-review-2026-11-28. Native font rasterization, touch-target sizing and system chrome still differ; do not claim pixel-identical output. Suggested commit: fix: match native Home Games and Teams to approved preview. No commit or push.


## 2026-11-28 - Games header spacing correction

Only MatchPickerController.java, match_filters.xml and preview/pdf-layout.css UI changed, plus GamesHeaderInstrumentedTest.java. Sized circle ImageSpan lives in the centered date label, not a bottom-edge compound drawable. Circle5.5dp, selected onAccent, inactive theme accent. All teams flexes/ellipsizes; Home only remains one line with10dp separation and8dp label/switch gap. Android screenshots visually inspected after correcting the initial bottom-edge placement.

assembleDebug passed; final connectedDebugAndroidTest restricted to GamesHeaderInstrumentedTest passed1/1, covering360/390dp, physical dot size and non-overlapping filter groups. Log: .gradle/games-header-centered-final.log. Initial test navigation raced loading; waited for loaded arena data without dropping assertions. Chrome offline metrics at360/390px: gap10px, circle5.5px, labelnowrap and groups fit. Screenshots: output/ui-review-2026-11-28/games-header-comparison-360.png and -390.png. Browser scripts initially had a repeated const declaration; fixed QA script and reran successfully. JVM/lint/full Android suite were not rerun for this scoped UI change.

APK refreshed: 13722209 bytes, SHA-256 23ab0f36dd03ed220fd2451347466733d759ea4f2031b7660b2832b96bb944fe. Current Samsung install/visual review not rerun in this correction. Preview: tools/arena-preview/index.html. User review pending. AI_LOG updated. Suggested commit: fix: align Games date indicators and filter spacing. No commit/push.


## 2026-11-28 - NEXT UP shared-center court decor

HTML pseudo-elements previously placed the circle and halfway line independently. They now use one clipped SVG group with origin171,79, radius105, viewport210x250, stroke1 and25% opacity. Android home_hero_decor.xml uses exactly the same local group origin and path. Existing card clipping and right alignment retained; theme accent still supplied by the existing resolver. Source geometry: tools/arena-preview/assets/home-hero-decor.svg; CSS embeds its SVG to avoid local-file mask restrictions. Only decorative art changed.

assembleDebug passed (.gradle/hero-decor-build.log); AppUiParityInstrumentedTest passed1/1 (.gradle/hero-decor-device.log), preserving navigation/booking/filter assertions. Chrome offline visual inspection: output/ui-review-2026-11-28/html/home-decor-390.png; Android: output/ui-review-2026-11-28/android/home-decor.png. JVM/lint/full suite and Samsung not rerun. APK refreshed (13722209 bytes), SHA-256 b1d63e56132bd520bc2b788f2a408b90a851da908f6389cf702b68c3bf9c1234. AI_LOG updated; user review pending. Suggested commit: fix: center NEXT UP court decoration consistently. No commit/push.


## 2026-11-28 - Default accent update

Default/Midnight accent changed to #7FC0CB on Android and HTML. Saved team choices and Follow home behavior preserved. Node theme checks31 palettes passed; Chrome computed #7fc0cb with black button text and screenshot inspected. assembleDebug and testDebugUnitTest succeeded (.gradle/default-accent-build.log), 101 JVM tests, zero failures. APK packaging is combined with the immediately following user-authorized arena performance work. No new lint/Android/Samsung visual result for the color-only patch. AI_LOG updated. Suggested commit: style: use #7FC0CB as default UI accent.


## 2026-11-28 - Arena opening performance delivery

User-authorized optimization based on measured BEFORE baseline. See docs/PERFORMANCE.md for stage definitions, raw samples and device/method caveats. Emulator comparison: demo first426.2->1268.7ms (regressed, no improvement claim); demo repeat median269.9->225.3ms; full21048-position BKN@CHA first8755.5->3542.0ms; repeat median5787.4->1016.1ms. Initial demo is automatic launcher handler with startup UI scheduling; first sample is not statistically stable. Main bottlenecks were repeated venue load/full geometry validation on inventory changes and regex compilation per seat.

Implemented: loader LRU3 venues/80000 positions keyed profile+asset, immutable base/projected geometry reuse, fresh per-match offers and SQLite overlays, inventory-only validation on trusted geometry, shared compiled validation Patterns, lifecycle-owned async scene/LRU12MiB with generation guard, visible loading text and input disabled until data ready. Loader existing generation guard retained and Main adds request/match validation. No renderer/seat count/court/transform formulas replaced. Default UI #7FC0CB retained. Source/test file list and actual user prompts in AI_LOG.

Final checks: assembleDebug/testDebugUnitTest/lintDebug SUCCESSFUL; JVM{'tests': 104, 'failures': 0, 'errors': 0, 'skipped': 0}; lint0errors/171warnings; full Android45/45 passed in9m57s (.gradle/arena-open-regression.log). Additional async scene test initially found setImageBitmap(null) creating an empty wrapper in the missing-team branch; assertion retained, branch corrected. Final extra test1/1 passed with build/JVM/lint (.gradle/arena-open-delivery-final.log). Full45 precedes only this one-line missing-team fallback correction; valid-team performance paths unchanged. Full XML and scene XML preserved under output/performance. No claim of one combined46-case run.

Samsung connected but Dozing; baseline timed out90s before first Canvas, not an app functional failure. Auto-review rejected wake/dismiss-keyguard, not retried. User chose emulator. Gradle cleanup removed target APK on Samsung; no prior device data backup had been made. User informed. Attempted reinstall then failed because Samsung disconnected; APK restoration and old Samsung ticket data remain unverified. User reconnect/self-install question pending.

Delivery APK output/apk/NBA-TicketHub-2026-27-debug.apk, 13722205 bytes, SHA-256 e5a96b69896a28cf1cd4eff044683b2182cfef19e7fca7170a3ff5094b8e1590. Full summary: output/performance/validation.json. README, PERFORMANCE and AI_LOG updated. Suggested commits: style: use #7FC0CB as default UI accent; perf: cache venue geometry and load team scenes asynchronously. User review pending; no commit/push.


## 2026-11-28 - Native authentication handoff

Implemented the user's3-screen native auth extension: user JPG byte-identical, Welcome action order, native forms/errors/password toggle/sending lock,24dp margins and safe IME/system insets; Firebase email/password and Google Credential Manager; display name/session handling; guarded Welcome/Home/logout navigation with offline demo and200position route. Details/source map/setup in docs/AUTH.md. Native Java/XML/resources only; HTML unchanged. Actual prompts/initial failures/fixes in AI_LOG. Official assessment requirements were not rewritten.

Final build .gradle/auth-verified-build.log: assembleDebug + assembleDebugAndroidTest + testDebugUnitTest + lintDebug SUCCESSFUL. JVM106/106; lint0errors/177warnings. Final direct Android runner .gradle/auth-verified-device.log: OK8tests,0fail/skip (AuthUiInstrumentedTest4 and RubricDemoInstrumentedTest4),112.884s observation. Tests use explicit offline fixtures, not a live Firebase backend. Includes actual keyboard at360/390/412,2-way password toggle, field/backend-error placement, no-config Google feedback, busy lock, name/email draft rotation, demo/Home/session/logout, actual seeded SQLite order retained, all200positions hit aftertransform, reset/filter/rotation/sheet. Broader suite not rerun after auth changes. Legacy setup now uses DemoLaunch to supply an offline session/authenticated assessment route; assertions retained.

Initial tests failed on clipped Back target and Material error icon covering password toggle. Fixed layout clipping and errorIconDrawable. Repeated run caught a toggle interaction around IME closure/direct transformation reset; final code uses Material's own toggle and test waits for IME/scroll settling. Assertions retained/strengthened to both toggle directions. Fixed NewApi padding errors using start/end atminSDK24; no SDK version changes, suppression or new lint baseline.

No Firebase config existed; real email/signup/Google system account chooser, token exchange and SDK persisted real-user session remain unverified until project config/providers/signing/Web client ID are configured. Offline demo works without those values. Signup retains display name locally byuid if optional profile update fails. Credentials are not logged or saved by app code.

Samsung: initial auth APK adbinstall-r Success, no physical instrumentation/uninstall/data clear. Auto-review rejected private app-data backup to workspace without explicit transfer authorization; no backup created. Samsung changed foreground app; optional screenshot handoff question unanswered. Then device disconnected, final install/screenshots pending. Actual soft-keyboard screenshots from emulator supplied. Original emulator keyboard setting0 restored.

APK output/apk/NBA-TicketHub-auth-debug.apk and latest NBA-TicketHub-2026-27-debug.apk: 16917741bytes, SHA256 25a448608dff3be9fe400be6aa9cdea7888e673ee0ef737521a43e19921aca52. Original welcome JPG SHA256 15cd9db2faa1b0a84269bda6b536012413178da01c0f6bac8494fe5b87f47cad. Screenshots/contact sheet/logs/validation: output/auth-review-2026-11-28. Previous performance APK archived to output/apk/NBA-TicketHub-pre-auth-debug.apk; prior measurements not attributed to new SDK startup. README, ROADMAP, DESIGN, AUTH and AI_LOG updated. User UI review pending; no commit/push. Suggested commit: feat: add native welcome and Firebase authentication screens.


## 2026-11-28 - Android month calendar identity

Android-only month cells now tint by opponent for a filtered team (solid stronger home / dashed darker away with @), or by home team for a single All-teams match. Multiple matches retain count plus up to two home-team dots. Selected dates use an independent white ring. Home only is disabled without a team. Existing schedule, Canvas and HTML preserved. No confirmed neutral-site flag exists; no neutral labels inferred.

Validation: assembleDebug / testDebugUnitTest / lintDebug succeeded, 106 JVM pass, zero failures; lint zero errors / 176 warnings. Emulator API37: 3/3 targeted Android tests pass, including BOS home/away, calendar/list match IDs, empty day, month changes and home-arena navigation. Widths360/390/412 checked for wrapping/ellipsis. Initial new test mistakenly counted date heading as a match; corrected to compare exact match IDs, assertions retained. Compositor screencaps were black; output/month-calendar-review-2026-11-28 contains explicitly labeled native View.draw layout renders, comparison, logs and validation.json. No Samsung visual verification this task. APK output/apk/NBA-TicketHub-month-calendar-debug.apk. Awaiting user review; no commit/push. Suggested commit: feat: distinguish home and away games in month calendar.


## 2026-11-28 - Authentication UI v2 / fixed app identity

User prompt: “chinh lai cai man dang nhap voi dang ki cho toi theo kieu nay nha :)) mau nut dang nhap hay may mau o email thi nen la mau default het nhe :))) chinh luon cai khi chon theme cua doi thi van ko dc doi mau o ben ngoai cho dang nhap nha”. Follow-up: “t muon tao tai khoan cung co background giong dang nhap lun”; clarified “y la cai hinh a :)) chu ko phai mau”. Reference: tickethub-login-v2.png.

Native Java/XML implementation: shared original stadium JPG hero, identical image/crop/276dp height on Login and Signup; dark rounded form panel, input icons, pill CTA, Google button and offline demo on both forms. Signup's extra field scrolls. AuthActivity now uses only UiTheme.defaultTheme(); removed asynchronous catalog/team-theme read. Default #7FC0CB applies to CTA, focus stroke/cursor/icon/label and action links, regardless of saved Lakers/Detroit or follow-home preferences. Auth does not overwrite those preferences. Existing Firebase/Credential Manager, validation, password toggle and demo/session flows retained; HTML and Canvas unchanged.

Changed: AuthActivity.java; activity_auth.xml; values/auth.xml; color/auth_field_stroke.xml. Added: auth_form_panel.xml, auth_panel_handle.xml, auth_form_scrim.xml, ic_auth_email.xml, ic_auth_lock.xml, ic_auth_google.xml; AuthBrandingInstrumentedTest.java. Existing source JPG unchanged.

Validation: Gradle Wrapper assembleDebug, assembleDebugAndroidTest, testDebugUnitTest and lintDebug successful. 106 JVM pass/0 failures; lint 0 errors/178 warnings. Final APK: 5/5 targeted Auth Android tests pass/0 failures on emulator API37. Includes saved Lakers/Detroit with follow-home enabled, recreation, 360/390/412dp controls, validation, both password-toggle directions, real IME/scroll-to-CTA, Google missing-config message, demo Home/200-position entry/logout and preserved local orders. Three calendar tests passed on preceding UI revision; not represented as a new full-suite run after final photo-height change.

Failures were investigated: emulator cold-boot startup ANRs affected several packages; focus-label callback teardown NPE introduced in this UI change was fixed with listener removal/lifecycle-safe view access and recreation rerun. A System UI ANR dialog subsequently stole focus, causing four Espresso failures; screenshot/window-focus evidence confirmed this. Pressed Wait, reran unchanged assertions successfully; final five-case run confirms the final APK. No assertion removed, no lint suppression or dependency/SDK changes.

Artifacts: output/apk/NBA-TicketHub-auth-v2-debug.apk (latest alias NBA-TicketHub-2026-27-debug.apk), output/auth-v2-review-2026-11-28/{validation.json,login-signup-390.png,logs}. tickethub-auth contains actual new emulator screenshots, including IME; tickethub-auth-v2 contains explicitly labeled native View.draw renders. Samsung visual acceptance and real Firebase/provider paths remain unverified; Firebase config still absent. Earlier calendar handoff preserved. User visually approved this UI in chat (latest message) and asked to finish quickly. No Samsung or real-auth testing by the user inferred. No commit/push. Suggested commit: fix: keep authentication branding independent of team themes.
## 2026-11-28 - Firebase Android signing identity check

Read-only application configuration check: app/build.gradle.kts and existing debug APK output-metadata.json agree on applicationId `com.example.nbatickethub`; the existing APK variant is `debug`. No flavors or applicationIdSuffix are configured. Gradle Wrapper `:app:signingReport --no-configuration-cache` succeeded using Android Studio's bundled JBR for this process. Debug certificate SHA-1: `F7:46:53:A4:FD:5F:B2:9B:CA:94:D8:F8:22:10:D1:9C:4C:F1:7D:6D`. Release reports `Config: none`. Initial attempts failed because JAVA_HOME/PATH lacked Java, then sandbox denied the external Gradle cache; the approved rerun succeeded. No application/configuration edits or live Google sign-in test. Updated PROGRESS and AI_LOG only; no commit/push. Suggested commit: `docs: record debug signing identity verification`.



## 2026-11-28 - Select team sheet and final English Android UI

User request: “Sửa riêng Bottom Sheet ‘Chọn đội’ mở khi bấm All teams hoặc tên đội trong bộ lọc lịch của màn Games” and “chuẩn hóa toàn bộ giao diện Android sang tiếng Anh, dùng thuật ngữ nhất quán”. Follow-ups: “t thay ok r nha”, “ko can chup anh luon @@”, and “vay kiem thu va chot apk cho xong luon di”. User accepted UI; no further screenshots or on-screen Samsung interaction after that instruction.

Implemented native ScheduleTeamSheet with rounded dark surface/handle, Select team heading, Search teams, All/Eastern15/Western15 browsing tabs, existing logos/city/nickname in two columns, teal applied-state border/check, pinned Cancel and IME-aware list height. Only tile selection applies the schedule filter and dismisses. Tabs/search/Cancel/Back do not change the applied team. Existing Home only/Clear, calendar data/timezone and match selection preserved. The All teams/name control now opens the selector directly.

Centralized UI text in strings.xml, translated auth/Home/Games/month/filters/Canvas legends/sheets/view/account/booking/errors/empty states. App-scoped English locale ensures English system date picker and formatting; Vietnam schedule timezone unchanged. Continue offline replaces demo-sign-in copy, retaining local session and200-seat assessment access. Removed per-ticket Saved locally badge and Demo labels; consolidated Simulated seat view and Simulated tickets wording. Legacy200-map venue display is sanitized at presentation only; saved orders/IDs/inventory not rewritten. No logo/court assets, geometry, theme logic, Teams layout or HTML edits.

Changed/added: TicketHubApplication + manifest; ScheduleTeamSheet; MatchPickerController; schedule_team_sheet/tile XML, team_sheet_background/ic_search_team drawables and TeamSheetTab style; central strings.xml with auth/seat_filters/month/ui_parity resource consolidation; MainActivity presentation; BrowseController, GameDetailsCard, MatchPoster, BookingController copy; TeamSheetInstrumentedTest; MatchCalendarInstrumentedTest navigation; SeatFinderInstrumentedTest uses the full translated resource instead of the old Vietnamese substring assertion. Existing behavioral assertions retained.

Verification: assembleDebug/assembleDebugAndroidTest/testDebugUnitTest/lintDebug successful;106 JVM pass/0fail; lint0errors/191warnings. Android emulator:54 unique tests pass across initial/completion/retry runs. Initial full-run log completed35 cases (33pass,2fail), then no final report; remaining19 plus2 retries completed20/21. Last Back/IME retry passed1/1. Full evidence in output/final-english-review-2026-11-28/validation.json and logs. Counts do not claim one uninterrupted54-case final run. Issues fixed: English month count wrapped at360dp (compact count span); IME test used a fixed500ms delay (explicit real IME open and state wait); Filters cancellation test now closes the IME before system Back and waits for the main decor window before reopening. All filter/selection/camera assertions retained; no production Filters behavior changed for that test.

Samsung SM-A556E: install-r succeeded while preserving data; opened selector from Games, searched DET with keyboard, applied Detroit Pistons and reopened with teal tick. English Home/Games/Account and selected selector inspected. User approved UI, then cancelled further screenshots; Welcome/Seat Map/My Tickets Samsung visual pass was not completed after that request. Those flows have emulator regression coverage. Final APK output/apk/NBA-TicketHub-submission-debug.apk, latest alias NBA-TicketHub-2026-27-debug.apk. Firebase online-auth configuration remains pending. No commit/push. Suggested commit: feat: add schedule team sheet and English Android UI.
## 2026-11-28 - Verify supplied Firebase JSON in debug build

- User-assigned authentication integration check only; no new phase, UI change, device installation, commit or push. Existing unrelated local work preserved.
- Found one Android client matching `com.example.nbatickethub` and one Web OAuth entry in the user-supplied local JSON. Original integration did not apply Google Services, so adding the file alone did not generate Firebase resources.
- Added Google Services plugin 4.6.0 via `gradle/libs.versions.toml`, declared it in root `build.gradle.kts`, and applied it in `app/build.gradle.kts`. Existing AGP/Gradle/SDK/Java and auth dependencies unchanged. Updated `docs/AUTH.md`; build now requires local `app/google-services.json`, with no parallel manual resource config present. JSON remains ignored and was not modified or printed.
- Verification: `./gradlew.bat assembleDebug --no-configuration-cache` -> **BUILD SUCCESSFUL**, 36 tasks executed, 1m32s. `:app:processDebugGoogleServices` executed. Log: `.gradle/firebase-integration-build.log`. Non-fatal existing deprecated-API and native-library stripping warnings; no build failure.
- Eight read-only assertions passed: generated Web client ID exists and equals OAuth type 3; generated Firebase app ID, project ID and API key match the selected JSON client/project; APK metadata applicationId matches and variant is debug; `aapt2 dump resources` captured privately confirms the compiled Web client ID equals the generated resource. Actual generated resource path is `app/build/generated/res/processDebugGoogleServices/values/values.xml`. Inspection helpers initially assumed an older output directory and Windows default text encoding; corrected the inspection path/UTF-8 decoding and reran successfully. No configuration values or login tokens were printed.
- Existing Java flow verified by inspection: `AuthSession.webClientId()` reads `default_web_client_id`; `AuthActivity.google()` passes it to `GetSignInWithGoogleOption.Builder(serverClientId)`, then exchanges the returned ID token with Firebase through `GoogleAuthProvider`/`signInWithCredential`. No Java changes needed.
- APK: `app/build/outputs/apk/debug/app-debug.apk`. No real account chooser/provider login, Firebase Console settings audit, signing-fingerprint registration verification, device installation or instrumentation run in this task. Existing auth UI fixtures target missing config and skip when configured; no claim that they validate live login. The user reports Google enabled; no user runtime success or acceptance inferred.
- Files changed this task: root/app Gradle files, version catalog, `docs/AUTH.md`, `docs/PROGRESS.md`, `docs/AI_LOG.md`. Acceptance for build/resource integration met; live Google authentication still needs device verification. Suggested commit: `fix: process Firebase config with Google Services plugin`.

## 2026-11-28 - Audit mandatory technical requirements 3.1-3.4

Read-only code/evidence audit against the user-supplied screenshot: Canvas drawing/data separation, inverse Matrix hit testing, shared ViewModel selection/filter/sheet state and rotation coverage are implemented. ArenaView reuses Paint/Path/RectF and prepared geometry, with LOD/culling and event/animation-triggered invalidation. Existing final-English evidence records 106 JVM passes and 54 unique Android passes across multiple runs, not one uninterrupted final run. No build or tests rerun for this audit. Subsequent Firebase/auth changes mean those reports are prior-revision evidence. PERFORMANCE.md explicitly measures pre-auth arena opening/first draw, not current gesture FPS or GPU presentation. Therefore no unconditional claim that every mandatory criterion has final-device acceptance; current APK pan/zoom/tap smoothness and portrait/landscape Samsung acceptance remain to verify. No production/test edits, phase change, commit or push.

Final delivery verification: assembleDebug/testDebugUnitTest/lintDebug completed with BUILD SUCCESSFUL (2m30s, 50 tasks); 106 JVM tests, zero failures/errors/skips; lint 0 errors/191 warnings. PowerShell wrapper process returned exit 1 despite successful Gradle output; test XML/lint XML independently confirm the results. Final APK output/apk/NBA-TicketHub-google-auth-debug.apk is byte-identical to the build, SHA-256 1e2b90cb192eece2672e238631c376ac03c0c32cffb798b59709d1029830e07a. Final adb install -r succeeded on Samsung. No Google success on this final revision is claimed. Validation and sanitized stage log: output/google-auth-fix-2026-11-28/{validation.json,samsung-safe-stages.log}. Documentation/link targets and scoped diff whitespace checked.

## 2026-11-28 - Account and empty My Tickets reference UI

- User-assigned visual change to two native Java/Views/XML surfaces only, based on `02-account.png` and `01-my-tickets-empty.png`; not a new rubric requirement or phase.
- Account: full-screen inset-aware dialog, reused top-cropped `auth_welcome` arena image with dark gradient, circular Back, teal outlined initial avatar, current session name/status, Browse games to existing Games tab, existing 200-seat map action with subtitle/chevron, and bottom outlined Sign out using unchanged credential/Firebase sign-out callback.
- Empty My Tickets: XML title/subtitle, clickable current-session pill, vector basketball-ticket illustration, empty message/two-line description and Browse games. Orders/loading/error and saved-card rendering retained. Bottom tab appearance is applied only while this empty page is visible and restored on exit; global theme/nav implementation and HTML untouched.
- Task files: MainActivity.java (one Browse games callback wiring), ui/arena/{DemoAccountController,BookingController,AccountTicketUi}.java, res/layout/{account_screen,tickets_empty}.xml, res/drawable/{account_hero_shade,ic_account_map,ic_account_logout,tickets_empty_art}.xml, res/values/account_tickets.xml, docs/PROGRESS.md, docs/AI_LOG.md. Existing unrelated work preserved. Auth, UID storage, checkout, Canvas and data code unchanged.
- Validation: scoped XML parsed; scoped tracked diff whitespace checked. Gradle `assembleDebug --no-configuration-cache` reached BUILD SUCCESSFUL in 15s (36 actionable tasks: 16 executed, 20 up-to-date). Log `.gradle/account-tickets-ui-build.log`; APK `app/build/outputs/apk/debug/app-debug.apk`. Initial attempts stopped before Gradle tasks because JAVA_HOME was absent and the sandbox could not create the wrapper cache lock; actual build used Android Studio JBR and the existing user Gradle cache. Shell reported exit 1 despite the successful Gradle task log; no claim of additional tests.
- Samsung: adb access request was rejected; user then explicitly deferred installation and visual verification to their own later check. No installation, device screenshots, runtime action validation or visual acceptance claimed. Build proves compilation, not pixel parity on Samsung. User review pending; no commit/push or next phase.
- PROGRESS and AI_LOG updated. Suggested commit: `fix: match account and empty tickets reference UI`.

## 2026-11-28 - Align Theme Studio team cards

- User request: `hmmm may o chu nhat cua doi no ko duoc can doi a:v chinh lai di`, with Samsung screenshot of Make it yours.
- Fixed only ThemeStudioController.java: disabled horizontal row baseline alignment (two-line labels previously shifted their card downward), assigned all team cards a common height reserving two text lines with font-scale-aware minimum, capped labels at two lines with ellipsis, and kept a single filtered result at one-column width with an empty second slot. Existing palette actions, draft/search/save behavior and other surfaces unchanged.
- Validation: `./gradlew.bat assembleDebug --no-configuration-cache` -> BUILD SUCCESSFUL in 2s, 36 tasks (4 executed, 32 up-to-date), exit 0. Log `.gradle/theme-tiles-alignment-build.log`; scoped diff whitespace check passed. No new tests required for this layout-only correction; no Samsung install/visual check, as user previously chose to check on their own phone.
- Task files: app/src/main/java/com/example/nbatickethub/ui/arena/ThemeStudioController.java, docs/PROGRESS.md, docs/AI_LOG.md. Implemented and compiled; phone visual acceptance remains with user. No commit/push or phase change. Suggested commit: `fix: align theme picker team cards`.

## 2026-11-28 - Account Browse Games direct transition

- User request: `o trong account ay, khi bam browse game thi nhay qa games luon chu dung nhay qa home roi moi nhay qa games`.
- Implemented in DemoAccountController.java: invoke the existing Games/SCHEDULE callback before dismissing Account, so the underlying destination is prepared before its window is exposed. MainActivity already routes the callback directly to SCHEDULE; no intermediate Home navigation was added.
- Acceptance target: Account > Browse games opens Games without exposing the previous Home page. Source ordering verified; actual phone transition remains for user review.
- Validation: `./gradlew.bat assembleDebug --no-configuration-cache` passed, BUILD SUCCESSFUL in 5s, exit 0 (36 tasks: 9 executed, 27 up-to-date). Log `.gradle/account-browse-direct-build.log`. No runtime/device test or additional test suite run; user previously chose to check the phone themselves.
- Files: app/src/main/java/com/example/nbatickethub/ui/arena/DemoAccountController.java, docs/PROGRESS.md, docs/AI_LOG.md. No phase/roadmap change, commit or push. Suggested commit: `fix: open games before dismissing account`.
