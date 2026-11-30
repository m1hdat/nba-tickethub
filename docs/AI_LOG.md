# Nhật ký sử dụng AI Agent

## 2026-11-24 — Phase 1: thiết kế hệ thống

- **Công cụ:** Codex; bản gốc không xác định biến thể model.
- **Prompt (trích):**

  > Đọc AGENTS.md, docs/REQUIREMENTS.md và đề bài chính thức
  > trong docs/sources/.

- **Mục đích:** Phân tích rubric và thiết kế hệ thống; chưa triển khai app.
- **AI hỗ trợ / mã sinh, sửa:** Đối chiếu đủ 5 trang PDF; tạo REQ-01–18, kiến trúc Canvas/Matrix/inverse, model, UI/state, test plan và quyết định D-01–07. Đề xuất 200 vị trí cho khác biệt 50–250/150–250 trong đề.
- **File:** DESIGN, REQUIREMENTS, ROADMAP, PROGRESS, AI_LOG.
- **Người dùng:** Giao thiết kế và yêu cầu dừng review; chưa duyệt các quyết định hoặc xác nhận tự kiểm thử.
- **Kiểm chứng:** Đọc text và ảnh 5 trang PDF; 6 Markdown/15 link hợp lệ, đủ REQ-01–18; 40 file ngoài phạm vi giữ hash. Ví dụ tọa độ Python đạt, chỉ là kiểm tra số học.
- **Lỗi / hạn chế:** Thiếu công cụ PDF/mạng/WSL bị chặn: chuyển sang Python chuẩn và Windows.Data.Pdf. Sửa lỗi checker Unicode. Không chạy Gradle/runtime; đề xuất 200 sau đó được thay bằng thiết kế toàn arena. AI không init Git; cuối lượt thấy No commits yet.

## 2026-11-24 — đối chiếu DESIGN với quy định mới

- **Công cụ:** Codex; bản gốc không xác định biến thể model.
- **Prompt (trích):**

  > Đối chiếu lại DESIGN.md với các quy định mới, đặc biệt là phần ArenaView và Canvas.

- **Mục đích:** Đối chiếu DESIGN với quy định ArenaView/Canvas mới.
- **AI hỗ trợ / mã sinh, sửa:** Bổ sung DESIGN §6.0: View/onDraw/Canvas/Paint, Matrix/inverse, phân trách nhiệm state/hit-test, palette và bảng đối chiếu 12 quy định.
- **File:** DESIGN, PROGRESS, AI_LOG.
- **Người dùng:** Yêu cầu đối chiếu; chưa duyệt thiết kế hoặc kiểm thử app.
- **Kiểm chứng:** 6 Markdown/16 link hợp lệ; 42 file ngoài phạm vi giữ hash. Đọc MainActivity template, không render lại PDF.
- **Lỗi / hạn chế:** Chỉ kiểm tra mô tả, chưa có implementation/runtime. Kết luận phù hợp Canvas không chứng minh khả năng toàn arena lớn; phần giới hạn quy mô đã được đính chính ở lượt sau.

## 2026-11-24 — làm rõ phạm vi toàn arena và kiến trúc quy mô lớn

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Làm rõ phạm vi thiết kế ArenaView:

- **Mục đích:** Thiết kế toàn arena có thể mở rộng hàng nghìn đến hàng chục nghìn ghế.
- **AI hỗ trợ / mã sinh, sửa:** Đổi hierarchy Arena→Level→Section→Row→Seat; đề xuất LOD/culling/grid/exact hit-test, JSON generator có seed, worker/cache và ngân sách lưu state.
- **File:** DESIGN, ROADMAP, PROGRESS, AI_LOG; bổ sung đính chính lượt đối chiếu trước.
- **Người dùng:** Chốt phạm vi toàn arena, fixture nhỏ chỉ để kiểm thử; chưa duyệt toàn bộ thuật toán, profile, ngưỡng LOD hoặc cách nộp.
- **Kiểm chứng:** 6 Markdown/16 link, REQ-01–18/D-01–09 hợp lệ; 41 file ngoài phạm vi giữ hash; rà bỏ giới hạn thiết kế 200.
- **Lỗi / hạn chế:** 200/1k/10k/30k/50k là profile mock đề xuất, chưa benchmark hay đo FPS/heap. Chưa có code/build/runtime; cần làm rõ cách nộp full-arena so với rubric 150–250 đối tượng.

## 2026-11-24 — Phase 2: Project Foundation & Data Model

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Đọc AGENTS.md và các tài liệu REQUIREMENTS.md, DESIGN.md,
  > ROADMAP.md, PROGRESS.md trước khi thực hiện.

- **Mục đích:** Triển khai foundation, model, mock JSON, validator và geometry.
- **AI hỗ trợ / mã sinh, sửa:** Tạo 16 model bất biến, repository/parser StrictJson/compiler/validator; tách ghế vật lý với GameSeat; tạo 3 profile 200/10k/30k và 30 unit test mới.
- **File:** 25 Java production trong model/data/geometry, 3 JSON assets, 5 test/helper, tools/test-foundation.ps1; ROADMAP, PROGRESS, AI_LOG.
- **Người dùng:** Giao Phase 2, giữ Java/XML/Gradle; chưa xác nhận review, hiểu mã hoặc tự kiểm thử.
- **Kiểm chứng:** Runner JVM biên dịch Java 11 và đạt 31 test (30 mới + 1 mẫu), gồm profile 50k sinh trong test. Kiểm Markdown/link/JSON/hash/diff đạt.
- **Lỗi / hạn chế:** Gradle bị lỗi cache/Android home, thiếu AAPT2 rồi AccessDenied SDK android.jar dù đã dùng cache/override cục bộ. Build Android/test/lint chưa hoàn tất, chưa có APK/runtime đạt. JVM dữ liệu không chứng minh rendering 50k.

## 2026-11-25 — review Phase 2 và khảo sát nguồn tham khảo

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Review kết quả Phase 2 vừa triển khai.

- **Mục đích:** Review Phase 2 và khảo sát thư viện/dataset có nguồn, giấy phép.
- **AI hỗ trợ / mã sinh, sửa:** Review validator/compiler; tạo probe tái hiện cạnh quad đi vào lỗ annulus dù 4 đỉnh hợp lệ; lập SOURCES với 17 mục tham khảo, chưa tích hợp dependency.
- **File:** SOURCES, PROGRESS, AI_LOG; probe cục bộ trong .gradle/phase2-review/.
- **Người dùng:** Yêu cầu review/tìm nguồn và giữ Canvas tự viết; chưa chọn thư viện/dataset hoặc xác nhận nghiệm thu.
- **Kiểm chứng:** Chạy lại 31 JVM đạt; probe xác nhận validatorAccepted=true với cạnh lọt inner radius. 7 Markdown/26 link hợp lệ, 73 file bảo vệ không đổi.
- **Lỗi / hạn chế:** Lỗi containment mới được phát hiện, chưa sửa trong lượt này. Sửa BOM của probe; một số URL 404/không truy cập được. Không chạy lại Gradle/runtime; chưa có dataset ghế NBA mở đầy đủ. License client không đồng nghĩa license dữ liệu/logo.

## 2026-11-25 — Phase 3A: multi-arena data và Canvas preview

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Đọc AGENTS.md, docs/REQUIREMENTS.md, docs/DESIGN.md,
  > docs/ROADMAP.md, docs/PROGRESS.md và docs/SOURCES.md.

- **Mục đích:** Triển khai Phase 3A: ba sân mô phỏng khác hình học và Canvas preview.
- **AI hỗ trợ / mã sinh, sửa:** Sửa containment bằng kiểm tra cạnh/biên; tạo catalog/profile/scene compiler, ArenaView và loader worker; vẽ court/stands/ghế/trạng thái, launcher dọc/ngang.
- **File:** MainActivity, validator, ArenaProfile/Catalog/Reader, ArenaScene/Compiler, ArenaView/RenderData/Loader; catalog/3 JSON, resources/tests/generator/runner; DESIGN, ROADMAP, PROGRESS, SOURCES, AI_LOG.
- **Người dùng:** Giao 3A cho MSG/Chase/Crypto, tách camera 3B và hit-test 3C; chưa duyệt hình học/UI mới.
- **Kiểm chứng:** JVM từ 31 lên 36 đạt; Wrapper mirror build APK/app-test và 36 unit test đạt, lượt cuối 53s. Instrumentation mới chỉ biên dịch.
- **Lỗi / hạn chế:** Đã sửa gọi WorldRect.width/height không tồn tại. Root bị quyền SDK/cache nên dùng mirror, không nhận là build root. Lint thiếu dependency/mạng chặn; ADB lỗi quyền, chưa runtime/FPS. Geometry, sức chứa và section SIM đều mock.



## 2026-11-25 — Chỉnh geometry và rendering theo review HTML Phase 3A

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Tôi đã xem HTML Preview của Phase 3A.

- **Mục đích:** Cải thiện tỷ lệ, khoảng trống, section, màu/nhãn sau review HTML.
- **AI hỗ trợ / mã sinh, sửa:** Hoàn thiện ray/superellipse projection, court/gap v3, palette/cuts, kiểu nét/nhãn dùng chung; thêm legend tầng và zoom HTML 600; sinh lại assets/ảnh QA.
- **File:** Geometry/compiler, generator/assets, renderer/resources, exporter/HTML/tests/QA; DESIGN, SOURCES, PROGRESS, AI_LOG, preview README; danh sách chi tiết ở PROGRESS.
- **Người dùng:** Xác nhận đã xem HTML và nêu điểm cần sửa; chưa xác nhận duyệt bản mới hoặc review source.
- **Kiểm chứng:** 41 JVM đạt; Wrapper mirror build/unit/test-APK đạt, unit chạy lại sau assertion mới đạt. Node geometry/hash/palette/zoom đạt; xem 3 ảnh Pillow; 79 app/9 build files root–mirror khớp.
- **Lỗi / hạn chế:** Court-clearance từ chối oval mới: đã chỉnh court hợp lệ và export lại. Browser bị chặn xác định URL; ảnh Pillow không là screenshot browser. Chưa lint/runtime/FPS hoặc xác minh lỗi hệ thống.


## 2026-11-25 — Phase 3A.1: 30 court concepts và review ẩn tên

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Chỉnh Phase 3A.1 của NBA TicketHub dựa trên tham chiếu thị giác sau:
  > https://www.behance.net/gallery/69718075/NBA-Court-Concepts-%28All-30-Teams%29

- **Mục đích:** Tạo 30 court concepts khác bố cục và chế độ review ẩn tên.
- **AI hỗ trợ / mã sinh, sửa:** Tự author vector gỗ/decor, ít nhất 2 đặc điểm mỗi đội; tách ArenaStands theo arenaId; CourtDesign/Logo/Markings/RenderData; HTML court-only/blind-neutral và 30 card.
- **File:** CourtDesign, ArenaStands, CourtMarkings, CourtRenderData, model/reader/View/loader, catalog/generator/exporter/tests, tools/court_designs.py và QA; DESIGN, ROADMAP, SOURCES, PROGRESS, AI_LOG, preview README.
- **Người dùng:** Giao 30 thiết kế, cho dùng mã đội khi thiếu logo; chưa review/duyệt bản mới.
- **Kiểm chứng:** 47 JVM đạt; Wrapper mirror build/unit/test-APK đạt (55s). Node kiểm 30 wood/decor signatures và 90 tổ hợp, geometry giữ hash; xem ảnh QA Pillow đủ 30 court.
- **Lỗi / hạn chế:** Behance 403/CDN cache miss, chỉ có thông tin chỉ mục; không nhận đã xem/chép 30 ảnh. Bàn giao 30 court/3 geometry/0 logo asset, dùng 30 mã fallback. Sửa 22 references test sau migration; browser unavailable, chưa connected/lint/FPS.


## 2026-11-25 — Phase 3B Android ArenaView

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Tôi vừa duyệt xong Phase 3A. Đọc AGENTS.md và triển khai Phase 3B
  > trên Android ArenaView. Giữ nguyên hình học, màu ghế, logo, tên đội

- **Mục đích:** Phase 3B: camera Matrix, pan/pinch có biên, reset, LOD/culling.
- **AI hỗ trợ / mã sinh, sửa:** Tạo ViewportTransform với fit/inverse/anchor/clamp/resize; xử lý pointer ID/rebase/CANCEL, reset 250ms; chuẩn bị bounds/batches trên worker, LOD hysteresis và culling.
- **File:** ViewportTransform và 2 Android test camera/transform; ArenaView/RenderData, MainActivity, 2 layout, strings, ArenaPreviewInstrumentedTest; ROADMAP, PROGRESS, AI_LOG.
- **Người dùng:** Xác nhận đã duyệt 3A và chỉ giao 3B; chưa review/test 3B hoặc thử Samsung.
- **Kiểm chứng:** Wrapper root build/48 JVM/lint/test-APK đạt; lint 0 lỗi/7 cảnh báo. Viết/compile 5 Matrix test + 1 gesture/LOD/culling test; 35 hash assets/CourtRenderData giữ nguyên.
- **Lỗi / hạn chế:** Xử lý lỗi cache, thiếu dependency lint và Unicode bằng chạy lại phù hợp. ADB trả rỗng, Android test chưa thực thi; chưa có gesture/FPS/GPU/heap hoặc bằng chứng sửa ANR. Checklist Samsung là việc còn chờ.

## 2026-11-25 — Phase 3C Android hit-testing

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Đọc AGENTS.md và triển khai Phase 3C cho Android ArenaView.
  > Kiểm tra build hiện tại trước để phát hiện lỗi còn sót từ 3B.

- **Mục đích:** Phase 3C: inverse Matrix hit-testing và highlight một ghế để kiểm tra.
- **AI hỗ trợ / mã sinh, sửa:** Tạo SeatHitTester dùng section AABB/sparse grid và exact convex quad world; tap eligibility hủy sau drag/pinch/long-press, chỉ query frame đang vẽ ghế; nối debug metadata/highlight.
- **File:** SeatHitTester, SeatHitTesterTest, SeatInspectionInstrumentedTest; ArenaView/RenderData/MainActivity/strings/preview_colors, runner; ROADMAP, PROGRESS, AI_LOG.
- **Người dùng:** Giao 3C, yêu cầu dừng để thử chung 3B/3C trên Samsung; chưa xác nhận đã thử.
- **Kiểm chứng:** Build 3B trước sửa đạt (phần lớn cache); bản cuối Wrapper root build/54 JVM/lint/test-APK đạt, lint 0 lỗi/7 cảnh báo. 6 test hit-test mới gồm 626.904 tâm ghế, cạnh/lối đi và oracle random; fallback 54 đạt.
- **Lỗi / hạn chế:** JVM world-space không chứng minh inverse Matrix/MotionEvent Android. Android tests chưa chạy, chưa Samsung; highlight chỉ là debug, chưa selection/booking.

## 2026-11-25 — nâng cấp màn sơ đồ và Phase 4 Android

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Đọc AGENTS.md, REQUIREMENTS và roadmap. Nâng cấp màn sơ đồ sân
  > Phase 3 và hoàn thiện Phase 4 trên Android NBA TicketHub. Dùng lại

- **Mục đích:** Hoàn thiện Phase 4: chọn/lọc/đổi ghế, sheet và góc nhìn mô phỏng.
- **AI hỗ trợ / mã sinh, sửa:** Tạo ArenaSelection/ViewModel giữ ID/filter/camera/sheet; chỉ chọn AVAILABLE, tổng minor units, đổi ghế giữ lựa chọn cũ tới khi hợp lệ; sheet overlay, SeatPerspective/View từ geometry và court hiện có.
- **File:** ArenaSelection/ViewModel, home-team resolver, ArenaFilterController, SeatSheetController, SeatPerspective/View, MainActivity/resources/tests/runner; DESIGN, ROADMAP, PROGRESS, AI_LOG; chi tiết tại PROGRESS.
- **Người dùng:** Giao Phase 4, góc nhìn mô phỏng và giữ camera/state; chưa xác nhận review/test Samsung.
- **Kiểm chứng:** Wrapper root build/65 JVM/lint/test-APK đạt, lint 0 lỗi/26 cảnh báo. 11 JVM mới gồm selection/filter/tổng/replacement/perspective; fallback 65 đạt. 43 file bảo vệ giữ hash, 34 assets khớp APK.
- **Lỗi / hạn chế:** Fixture test sai tầng không có section bị validator từ chối: đã sửa fixture hợp lệ, giữ assertion. Android tests chỉ viết/compile do ADB rỗng; chưa empty-filter UI, rotation/ảnh thực/FPS/process death. Góc nhìn là mô phỏng, không sightline thật.


## 2026-11-26 — Phase 5 khám phá trận và nối chọn ghế

- **Công cụ:** Codex; bản gốc không xác định biến thể model.
- **Prompt (trích):**

  > Đọc AGENTS.md, REQUIREMENTS và ROADMAP. Triển khai Phase 5
  > cho NBA TicketHub trên Android bằng Java và Views/XML.

- **Mục đích:** Triển khai Trang chủ, Lịch đấu, 30 đội, chi tiết trận và nối chọn ghế Phase 4.
- **AI hỗ trợ / mã sinh, sửa:** Tạo browse shell/poster/navigation; giữ origin, scroll và state qua recreate; nhập 30 logo ESPN có provenance. Sửa mất scroll 280px bằng pre-draw và không refresh lịch ẩn.
- **File:** BrowseController, MatchPickerController, MatchPoster, state/layout/styles, logo assets/SOURCES.json, downloader, tests, HTML; DESIGN, ROADMAP, PROGRESS, AI_LOG.
- **Người dùng:** Giao Phase 5; chưa xác nhận tự review/test hoặc duyệt kết quả.
- **Kiểm chứng:** Build, 81 JVM đạt; lint 0 lỗi/68 cảnh báo. Mỗi cỡ 360/411dp: 2 PhaseFive đạt; 3 PhaseFour ở 360dp và calendar ở cả hai cỡ đạt. Chrome 390×844 kiểm luồng MSG/Chase; 65 assets khớp APK.
- **Lỗi / hạn chế:** NBA CDN trả 403, dùng ESPN và không nhận logo có giấy phép mở. Đã sửa resource, Unicode, API26/min24, giá cents, layout/scroll và contract logo. Node dùng doubles; chưa thử Samsung, không coi System UI ANR là lỗi đã sửa.


## 2026-11-26 — Phase 6B: một bảng Gợi ý ghế cho đơn/nhóm

- **Công cụ:** Codex, GPT-6 theo thông tin phiên đã ghi; không xác định model build cụ thể.
- **Prompt (trích):**

  > Đọc AGENTS.md, kiểm tra git status và triển khai Phase 6B cho
  > NBA TicketHub. Tái sử dụng dữ liệu ghế, ArenaView, bộ lọc và luồng

- **Mục đích:** Phase 6B: một bảng gợi ý chung cho khách lẻ/nhóm, tối đa 3 kết quả.
- **AI hỗ trợ / mã sinh, sửa:** Tạo SeatFinder Java thuần và controller; kiểm ngân sách/tầng/khu/đoạn liền hàng, recheck SQLite cả nhóm trên worker, guard match/lifecycle và giữ truy vấn qua recreate; nối focus/perspective/checkout.
- **File:** SeatFinder, SeatFinderController và JVM/Android tests; MainActivity, ArenaSelection/ViewModel, filter/sheet controllers, 2 layout, strings; HTML seat-finder.js/mobile/tests/README; DESIGN, ROADMAP, PROGRESS, AI_LOG.
- **Người dùng:** Chốt dùng chung bảng cho N=1/N>1; chưa xác nhận review/test hoặc trả lời yêu cầu browser tùy chọn.
- **Kiểm chứng:** Wrapper build/88 JVM/2 UI 6B đạt; lint 0 lỗi/68 cảnh báo. Chạy riêng 3 PhaseFour + 2 PhaseSix + 6 BookingStore, tổng 13 Android distinct; Node 4–6B đạt. Xem ảnh emulator sau sửa bảng còn 42% và giá đủ cents.
- **Lỗi / hạn chế:** Đã sửa import trùng, quote tham số Gradle và format USD. Lệnh nhiều class ban đầu chỉ chạy 2 test nên không tính thành 13. Auto-review chặn Edge có trang cá nhân, không vượt chặn; chưa browser 6B/Samsung/360dp-ngang-font lớn/FPS/process death.

## 2026-11-27 — Tiếp quản, demo rubric 200 và Theme Studio

- **Công cụ:** Codex; bản gốc không xác định biến thể model.
- **Prompt (trích):**

  > Bạn đang tiếp quản NBA TicketHub, dự án Android cá nhân cho môn Phát triển phần mềm cho thiết bị di động. Đề tài là sơ đồ chỗ ngồi sân vận động tương tác, dùng dữ liệu giả lập. Stack hiện tại là Java, Android Views/XML và Custom View vẽ sơ đồ trên một Canvas.

- **Mục đích:** Ưu tiên rubric trên demo 200 vị trí, sau đó thêm Theme Studio.
- **AI hỗ trợ / mã sinh, sửa:** Tạo RubricDemo dùng fixture riêng, chọn/bỏ trực tiếp và sheet đồng bộ; tạo UiTheme/ThemePreferences/ThemeStudioController/UiSurfaces, giữ sân lớn và decor 30 đội.
- **File:** RubricDemo, MainActivity, ArenaSelectionViewModel và các controller; resources/tests; README, REQUIREMENTS, DESIGN, ROADMAP, PROGRESS, AI_LOG; HTML preview.
- **Người dùng:** Chốt demo riêng, giữ decor sân, tự review/commit/push; chưa xác nhận hiểu mã, tự kiểm thử hoặc nghiệm thu.
- **Kiểm chứng:** P0 trước Theme Studio: build/unit/lint đạt, RubricDemoInstrumentedTest 2/2. Trung gian Theme Studio: 91 JVM đạt, lint 0 lỗi/73 cảnh báo; Node đạt bằng test doubles. Chi tiết tại PROGRESS.
- **Lỗi / hạn chế:** Đã xử lý lỗi cache, Unicode/AAPT, import test và PACKAGE_CHANGED bằng chạy lại tuần tự. Không tính lượt XML 0 test là đạt; System UI ANR chọn Wait. Chưa có Samsung/video; số liệu trung gian không thay kết quả cuối.

## 2026-11-27 — UI Android và HTML theo PDF đích 

- **Công cụ:** Codex; bản gốc không xác định biến thể model.
- **Prompt (trích):**

  > Đính chính: PDF là mẫu giao diện đích. Hãy triển khai UI sát từng màn trong PDF ở khung 390px, gồm thứ tự nội dung, kích thước card, khoảng cách, kiểu chữ, bo góc, thanh điều hướng, Bottom Sheet và vị trí nút. Dùng theme.css để lấy các giá trị giao diện. Ở 360px và 430px, điều chỉnh vừa đủ để chữ và nút không bị cắt. Dùng hai ảnh Games trong PDF cho hai trạng thái tương ứng: màn danh sách và màn mở Filters.

- **Mục đích:** Áp UI theo PDF đích trên Android và HTML, giữ renderer/luồng đặt vé.
- **AI hỗ trợ / mã sinh, sửa:** Chỉnh Home/Games/Filters/Teams/sheet/Your View/tickets/Theme Studio; dùng font Archivo/Inter offline kèm OFL và token PDF; giữ logo, home-team resolver, state/booking/Canvas.
- **File:** MainActivity/ViewModel, UiTheme/Browse/MatchPicker/MatchPoster/Booking/SeatSheet/ThemeStudio/UiSurfaces/UiShapes/TeamDirectory; layouts/styles/fonts/icons/strings, HTML/CSS/JS/tests; README, PROGRESS, AI_LOG.
- **Người dùng:** Chỉ định PDF là mẫu đích, ngoại lệ giữ sân và góc nhìn; yêu cầu hoãn Gradle/emulator tới khi chốt UI. Chưa duyệt bản mới.
- **Kiểm chứng:** Node preview và 31 palette/contrast checks đạt bằng doubles; parse 76 Java/30 XML, resource/HTML/CSS checks và 69 hash bảo vệ đạt; diff check đạt.
- **Lỗi / hạn chế:** Checker ban đầu đọc nhầm màu trong XML comments, đã sửa checker. Computer Use lỗi native pipe os error 2, chưa so pixel 390/360/430. Chưa compile/typecheck Android hoặc runtime; một số control/icon còn kiểu nền, không thêm QR/hold timer.




