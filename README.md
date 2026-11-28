# NBA TicketHub

Bài cá nhân môn Phát triển phần mềm cho thiết bị di động, đề tài sơ đồ chỗ ngồi sân vận động tương tác. Ứng dụng dùng **Java, Android Views/XML và Custom View vẽ bằng Canvas**.

Demo chấm bài có **200 vị trí**, chia VIP, Standard và Standing. Lịch NBA 2026–27 là snapshot từ PDF; sơ đồ, giá, tồn kho, góc nhìn và đặt vé là mô phỏng. Đăng nhập Firebase, lịch đấu, gợi ý ghế, theme và My Tickets là phần mở rộng.

## Cài đặt và chạy

1. Mở thư mục repo bằng Android Studio. Dùng JDK tương thích với Gradle/AGP hiện có và cài Android SDK 37 theo cấu hình dự án; thiết bị chạy Android 7.0/API 24 trở lên.
2. Cấu hình Firebase theo [AUTH.md](docs/AUTH.md): đăng ký applicationId `com.example.nbatickethub`, bật Email/Password và Google, thêm SHA của máy build rồi đặt cấu hình tải từ Firebase vào `app/google-services.json`.
3. Sync Gradle, chọn module `app` và Run. File Firebase là cấu hình riêng, được Git bỏ qua; **build hiện tại yêu cầu file này**, kể cả khi chỉ thử chế độ offline. Không đưa tài khoản dịch vụ hoặc OAuth client secret vào repo.
4. Welcome → đăng nhập hoặc **Continue offline** → Home. Mở **Account → 200-seat map** để vào demo 200 vị trí. Lịch đấu và các sân đầy đủ nằm trong phần khám phá trận.

Trong PowerShell tại repo root, dùng Gradle Wrapper:

```powershell
./gradlew.bat assembleDebug
./gradlew.bat testDebugUnitTest
./gradlew.bat lintDebug
# Chỉ chạy khi có emulator hoặc thiết bị kiểm thử:
./gradlew.bat connectedDebugAndroidTest
```

APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`. Không cần chạy script Python, Node hoặc trình duyệt để build/mở app. Các tool tùy chọn tạo lại tài nguyên được mô tả trong [tools/README.md](tools/README.md).

## Chức năng chính

- Pan một ngón có giới hạn biên; pinch hai ngón quanh tâm chạm, có zoom min/max; tap chọn/bỏ vị trí trong demo.
- Bốn trạng thái trống/đã đặt/khóa/đang chọn; có legend, nhãn phân khu và khoảng cách giữa các khu.
- Lọc theo loại/ngân sách và các tiêu chí đang có; vị trí không khớp được làm mờ hoặc ẩn. Hiển thị điều kiện, số lựa chọn ngoài lọc, thông báo rỗng và nút xóa lọc.
- Bottom Sheet thu/mở, tóm tắt, danh sách cuộn, chạm dòng highlight và xóa từng vị trí; đồng bộ với Canvas. Sheet thường chừa vùng bản đồ; fullscreen là chức năng bổ sung.
- Reset View có animation và chỉ đặt lại camera. Lựa chọn, bộ lọc, sheet và camera được giữ qua xoay màn hình bằng ViewModel; không cam kết khôi phục draft sau process death.
- Booking mô phỏng lưu bằng SQLite; profile, theme và My Tickets tách theo Firebase UID. Dữ liệu demo có vùng lưu riêng. Xem [ACCOUNT_DATA.md](docs/ACCOUNT_DATA.md).

## Cấu trúc và dữ liệu

| Đường dẫn | Trách nhiệm |
| --- | --- |
| `app/src/main/java/com/example/nbatickethub/model/` | Model và giá trị nghiệp vụ |
| `app/src/main/java/com/example/nbatickethub/data/` | Repository, đọc assets, Firebase session và SQLite |
| `app/src/main/java/com/example/nbatickethub/geometry/` | Compile hình học, chỉ mục không gian và hit-testing |
| `app/src/main/java/com/example/nbatickethub/state/` | Selection, bộ lọc, navigation và ViewModel |
| `app/src/main/java/com/example/nbatickethub/ui/arena/` | Canvas, camera và các controller giao diện |
| `app/src/main/res/` | Layout, drawable, font, chuỗi và theme Android |
| `app/src/main/assets/` | Catalog, sơ đồ mock, logo và snapshot lịch offline |
| `app/src/test/`, `app/src/androidTest/` | JVM tests và kiểm thử Android |
| `docs/`, `tools/` | Yêu cầu/thiết kế/nhật ký và mã tạo tài nguyên |

Fixture `mock/arena-small.json` khai báo 20 khu × 2 hàng × 5 vị trí = 200. ID và geometry độc lập lớp vẽ. Các sân lớn dùng cùng pipeline; không tính chúng thay cho fixture trong khoảng số lượng của đề. `matchId` tách tồn kho từng trận và demo.

Snapshot lịch có 1.200 trận/30 đội, được nhập và đối chiếu từ PDF ngày 13/08/2026; không đồng bộ live. Lưu UTC, hiển thị theo giờ Việt Nam. Nguồn, hash và giới hạn ở [NBA_SCHEDULE.md](docs/NBA_SCHEDULE.md) và [SOURCES.md](docs/SOURCES.md). Logo/font giữ thông tin nguồn và giấy phép; SVG nguồn nền đội được giữ tại `tools/assets/team-scenes/`.

## Tọa độ, hit-testing và trạng thái

`ViewportTransform` quản lý camera bằng Matrix. Với tọa độ world đã chiếu:

```text
screenX = scale * worldX + tx
screenY = scale * worldY + ty
worldPoint = inverseMatrix * screenPoint
```

Cùng một Matrix được dùng khi vẽ và chuyển touch về world; không trừ pan/chia zoom lần thứ hai. `SeatHitTester` tìm ứng viên qua chỉ mục rồi kiểm tra quad, kể cả gần biên. Pinch giữ điểm world dưới tâm hai ngón; pan và scale được giới hạn.

`ArenaSelection` là nguồn lựa chọn chung, dùng tập ID không trùng. `ArenaSelectionViewModel` giữ lựa chọn, bộ lọc, trạng thái sheet và snapshot camera qua configuration change. Canvas và sheet nhận cùng state; thao tác chọn/xóa phát cập nhật chung. Model/geometry không phụ thuộc lớp vẽ.

`ArenaView` và dữ liệu render tái sử dụng Paint/Path/RectF, cache geometry/batches, culling vùng nhìn và LOD cho sân lớn. Đọc dữ liệu, dựng geometry/index và decode nền chạy trên worker. Redraw theo thay đổi state, gesture hoặc animation. [PERFORMANCE.md](docs/PERFORMANCE.md) ghi phép đo mở sân ở phiên bản cũ; không coi đó là FPS/GPU hoặc bằng chứng độ mượt bản cuối.

## Kiểm chứng và video

Kết quả thực tế, lệnh đã chạy và giới hạn theo từng phiên bản ở [PROGRESS.md](docs/PROGRESS.md). Test tự động không thay thế việc sinh viên tự kiểm tra và hiểu mã. Người dùng đã phản hồi thấy ổn sau lượt audit; không suy diễn thành việc đã chạy từng ca trên thiết bị.

Lượt dọn repo ngày 28/11/2026: `assembleDebug testDebugUnitTest lintDebug --no-configuration-cache` thành công; **108 JVM test đạt, lint 0 lỗi/200 cảnh báo**. Không chạy lại instrumentation hoặc kiểm tra điện thoại trong lượt này.

**Link video: chưa có.** Sinh viên tự quay video Android 01–05 phút, điền link thật và kiểm quyền truy cập. Nội dung cần thể hiện:

1. Demo 200 vị trí, phân khu và legend; nói rõ dữ liệu mô phỏng.
2. Pan tới biên, pinch hai ngón, tap sau pan/zoom và sát biên; chọn/bỏ nhiều vị trí.
3. Lọc, kết quả rỗng, xóa lọc; lựa chọn cũ vẫn nhất quán.
4. Sheet thu/mở, cuộn, highlight/xóa và đồng bộ Canvas.
5. Reset giữ selection/filter; xoay ngang/dọc giữ trạng thái và kiểm tra vùng tương tác.

## Nhật ký sử dụng AI Agent

Đã sử dụng Codex để phân tích đề, đề xuất kiến trúc, sinh/sửa Java/XML, dữ liệu mô phỏng, debug, viết test và tài liệu. [AI_LOG.md](docs/AI_LOG.md) ghi prompt, phần việc, file thay đổi, lỗi, kết quả và hạn chế; phân biệt hỗ trợ AI với việc người dùng đã xác nhận. Sinh viên chịu trách nhiệm mã nộp, tự đọc/kiểm tra/điều chỉnh và ghi nhận kết quả thực tế; nhật ký không chứng minh thay việc hiểu mã hoặc tuân thủ học thuật.

## Phạm vi repo nộp bài

Giữ source Android, test, Gradle Wrapper/cấu hình, tài nguyên runtime, tài liệu và tool tạo tài nguyên. Preview HTML, dữ liệu xuất cho browser và tool QA/export riêng của preview đã được xóa theo yêu cầu người dùng.

`output/`, `tmp/`, `.gradle/`, `build/`, `app/build/`, `.idea/`, APK, cache Python, `local.properties`, cấu hình Firebase cục bộ và khóa ký được Git bỏ qua. Log/ảnh/APK cũ giữ cục bộ để tra cứu; nếu nộp ZIP, đóng gói danh sách source cần thiết thay vì nén toàn bộ thư mục làm việc. Không tự tạo commit/push trong lượt dọn repo; người dùng review các file mới/thay đổi/xóa trước khi commit.

Đề gốc và tiêu chí: [REQUIREMENTS.md](docs/REQUIREMENTS.md), [PDF đề thi](docs/sources/De_thi_giua_ky_CNTN2024.pdf). Thiết kế: [DESIGN.md](docs/DESIGN.md); kế hoạch: [ROADMAP.md](docs/ROADMAP.md).
