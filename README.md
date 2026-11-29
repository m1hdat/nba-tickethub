<div align="center">

# NBA TicketHub

### Sơ đồ sân vận động tương tác trên Android

Khám phá trận đấu · Chọn vị trí trên Canvas · Quản lý vé mô phỏng

**Java · Android Views/XML · Canvas & Matrix · Firebase Authentication · SQLite**

[Giới thiệu](#1-gioi-thieu) · [Chạy dự án](#2-cai-dat-va-chay) · [Kiến trúc](#3-kien-truc-ma-nguon) · [Video](#10-video-minh-hoa) · [Nhật ký AI](#11-nhat-ky-su-dung-ai-agent)

</div>

---

> **Phạm vi bài làm:** Bài cá nhân môn *Phát triển phần mềm cho thiết bị di động*, đề tài sơ đồ chỗ ngồi sân vận động thuộc chủ đề **Interactive Spatial Map**. Demo chấm bài gồm **200 vị trí** trên một Canvas, chia thành VIP, Standard và Standing.
>
> Lịch NBA là **snapshot từ PDF**. Sơ đồ chỗ ngồi, giá, tồn kho, góc nhìn và đặt vé là **dữ liệu mô phỏng**; ứng dụng không thực hiện giao dịch vé thật.

## Mục lục

1. [Giới thiệu](#1-gioi-thieu)
2. [Cài đặt và chạy](#2-cai-dat-va-chay)
3. [Kiến trúc mã nguồn](#3-kien-truc-ma-nguon)
4. [Tổ chức dữ liệu](#4-to-chuc-du-lieu)
5. [Chuyển đổi tọa độ](#5-chuyen-doi-toa-do)
6. [Phương pháp hit-testing](#6-phuong-phap-hit-testing)
7. [Quản lý trạng thái](#7-quan-ly-trang-thai)
8. [Tối ưu hiệu năng](#8-toi-uu-hieu-nang)
9. [Kiểm thử và kết quả](#9-kiem-thu-va-ket-qua)
10. [Video minh họa](#10-video-minh-hoa)
11. [Nhật ký sử dụng AI Agent](#11-nhat-ky-su-dung-ai-agent)
12. [Tài liệu tham khảo trong dự án](#12-tai-lieu-du-an)

<a id="1-gioi-thieu"></a>

## 1. Giới thiệu

NBA TicketHub mô phỏng trải nghiệm khám phá trận bóng rổ và chọn vị trí trong sân vận động. Trọng tâm của bài làm là một **Android Custom View** tự vẽ sân, khán đài, từng vị trí và trạng thái bằng `Canvas`, `Paint`, `Path`; dữ liệu và trạng thái lựa chọn được quản lý độc lập với lớp vẽ.

### Chức năng đáp ứng đề bài

| Nhóm chức năng | Hành vi trong ứng dụng |
| --- | --- |
| **Sơ đồ** | 200 vị trí, phân khu VIP/Standard/Standing, có nhãn và khoảng phân cách; nhìn được tổng thể ở mức mặc định. |
| **Tương tác** | Pan một ngón có giới hạn; pinch hai ngón quanh tâm chạm và có zoom min/max; tap chọn/bỏ vị trí trong demo. |
| **Trạng thái** | Phân biệt trống, đã đặt, bị khóa và đang chọn; có legend giải thích. |
| **Bộ lọc** | Lọc theo loại/ngân sách và các tiêu chí trên màn hình; làm mờ hoặc ẩn phần không khớp, hiển thị điều kiện và kết quả rỗng, cho phép xóa lọc. |
| **Reset View** | Chuyển động về camera mặc định; giữ danh sách lựa chọn và bộ lọc. |
| **Bottom Sheet** | Thu/mở, xem tóm tắt, cuộn danh sách, chạm dòng để highlight và xóa từng mục; đồng bộ hai chiều với Canvas. |
| **Xoay màn hình** | Giữ lựa chọn, bộ lọc, trạng thái sheet và camera qua thay đổi cấu hình; có bố cục dọc/ngang. |

### Chức năng mở rộng

Lịch NBA 2026–27 và bộ lọc đội/ngày; các sân đầy đủ theo 30 đội; gợi ý ghế đơn/nhóm; góc nhìn mô phỏng; tùy chỉnh màu giao diện; xác nhận đặt vé và My Tickets bằng SQLite. Firebase hỗ trợ Email/Password và Google Sign-In; dữ liệu cá nhân cục bộ được tách theo UID. Các phần này bổ sung trải nghiệm, không thay thế demo Canvas 200 vị trí.

<a id="2-cai-dat-va-chay"></a>

## 2. Cài đặt và chạy

### Môi trường

| Thành phần | Cấu hình trong repository |
| --- | --- |
| Ngôn ngữ ứng dụng | Java, source/target compatibility **11** |
| Giao diện | Android Views/XML, Custom View/Canvas |
| Android SDK | `compileSdk` **37**, `targetSdk` **37**, `minSdk` **24** |
| Build | Android Gradle Plugin **9.4.1**, Gradle Wrapper **9.6.0** |
| Xác thực | Firebase Authentication, Google Credential Manager |
| Lưu cục bộ | SQLite và SharedPreferences |

Mở dự án bằng Android Studio, dùng Gradle JDK tương thích với cấu hình hiện có và cài SDK 37. Các lượt build được ghi nhận trong dự án dùng JBR đi kèm Android Studio. Source/target Java 11 là cấu hình biên dịch mã ứng dụng, không phải chỉ dẫn dùng JDK 11 để chạy Gradle.

### Bước 1 — Lấy mã nguồn

```powershell
git clone https://github.com/m1hdat/nba-tickethub.git
cd nba-tickethub
```

Mở thư mục vừa clone trong Android Studio.

### Bước 2 — Cấu hình Firebase

1. Tạo hoặc chọn Firebase project, đăng ký Android app với applicationId **`com.example.nbatickethub`**.
2. Bật provider **Email/Password** và **Google** trong Firebase Authentication.
3. Lấy SHA của khóa ký dùng trên máy, đăng ký với Firebase và kiểm tra cấu hình OAuth tương ứng:

   ```powershell
   ./gradlew.bat signingReport
   ```

4. Tải file cấu hình Android từ Firebase và đặt tại **`app/google-services.json`**.
5. Sync Gradle. Hướng dẫn cấu hình và chẩn đoán Google Sign-In nằm trong [AUTH.md](docs/AUTH.md).

> **Cần cấu hình trước khi build:** Google Services plugin hiện yêu cầu `app/google-services.json`, kể cả khi chỉ định thử luồng offline. File này được Git bỏ qua và không đi kèm repository. Không thêm đồng thời bộ resource Firebase thủ công nếu chúng trùng tên với resource plugin sinh ra.

### Bước 3 — Build và mở ứng dụng

Trong PowerShell, tại thư mục gốc dự án:

```powershell
./gradlew.bat assembleDebug
```

Chọn module `app`, thiết bị hoặc emulator Android **API 24+**, rồi **Run** trong Android Studio. Để thử Google Sign-In, dùng thiết bị có Google Play services và tài khoản Google.

APK debug được tạo tại:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Bước 4 — Vào demo chấm bài

```text
Welcome → Continue offline hoặc đăng nhập → Home → Account → 200-seat map
```

Ở demo, chạm trực tiếp vị trí để chọn/bỏ; mở sheet để xem danh sách, highlight hoặc xóa từng mục. Các sân đầy đủ nằm trong luồng khám phá trận, dùng cùng nền tảng Canvas nhưng có bước xem khu/preview vé trước khi xác nhận lựa chọn.

Tài nguyên Android đã có sẵn. Không cần chạy Python, Node hoặc trình duyệt để build và sử dụng ứng dụng; các tool tạo lại tài nguyên được ghi tại [tools/README.md](tools/README.md).

<a id="3-kien-truc-ma-nguon"></a>

## 3. Kiến trúc mã nguồn

Dự án tách **dữ liệu**, **hình học**, **trạng thái** và **giao diện**. Activity/controller nối sự kiện và cập nhật màn hình; phép biến đổi tọa độ, kiểm tra hình học và lựa chọn có lớp chịu trách nhiệm riêng.

```mermaid
flowchart LR
    A["JSON assets"] --> B["Loader worker: đọc, kiểm tra, compile"]
    B --> C["Dataset và render snapshot"]
    C --> D["ArenaSelection / ViewModel"]
    C --> E["ArenaView: Canvas"]
    D -->|state| E
    E -->|tap action| D
    D <-->|action / state| F["Bộ lọc và Bottom Sheet"]
```

```text
nba-tickethub/
├── app/src/
│   ├── main/
│   │   ├── java/com/example/nbatickethub/
│   │   │   ├── data/          # Repository, đọc assets, auth, SQLite
│   │   │   ├── geometry/      # Compile hình học, spatial index, hit-testing
│   │   │   ├── model/         # Arena, khu, hàng, vị trí, trận và giá
│   │   │   ├── state/         # Selection, filter, navigation, ViewModel
│   │   │   └── ui/arena/      # Canvas, camera, controller giao diện
│   │   ├── assets/            # Catalog, sơ đồ mock, lịch, logo
│   │   └── res/               # Layout XML, drawable, chuỗi, font, theme
│   ├── test/                  # Unit test trên JVM
│   └── androidTest/           # Test trên Android
├── docs/                      # Yêu cầu, thiết kế, nguồn và AI log
├── tools/                     # Mã tạo/nhập tài nguyên Android
└── gradle/                    # Wrapper và version catalog
```

| Thành phần tiêu biểu | Trách nhiệm |
| --- | --- |
| `ArenaDataset` | Snapshot dữ liệu đã kiểm tra; tách geometry khỏi inventory theo trận. |
| `ArenaPreviewLoader` | Đọc/chuẩn bị dữ liệu Android trên worker, quản lý cache và kết quả tải. |
| `ArenaSceneCompiler`, `SeatHitTester` | Tạo hình học hiển thị và tìm vị trí tại điểm world. |
| `ArenaSelection`, `ArenaSelectionViewModel` | Nguồn lựa chọn chung và trạng thái cần giữ khi xoay. |
| `ArenaView`, `ViewportTransform` | Vẽ Canvas, nhận gesture và quản lý camera/Matrix. |
| `SeatSheetController`, `ArenaFilterController` | Nối thao tác sheet/bộ lọc với state chung. |
| `AuthSession`, `AccountScope`, `BookingStore` | Phiên xác thực, phạm vi tài khoản và lưu booking mô phỏng. |

<a id="4-to-chuc-du-lieu"></a>

## 4. Tổ chức dữ liệu

### Sơ đồ và tồn kho

Hierarchy của sơ đồ: **Arena → Level → Section → Row → Seat**. Mỗi vị trí có ID và chỉ số hình học; `GameSeat` mô tả giá/trạng thái của vị trí trong một trận. Geometry không bị viết lại khi pan/zoom hoặc chọn ghế.

| Nguồn | Nội dung | Tính chất |
| --- | --- | --- |
| `assets/mock/arena-small.json` | **20 khu × 2 hàng × 5 vị trí = 200 vị trí** | Fixture demo độc lập, mô phỏng. |
| `assets/mock/`, `assets/venues/catalog.json` | Cấu hình sân, geometry, theme và mapping đội/sân | Hình học, số ghế và màu khán đài do dự án mô phỏng. |
| `assets/schedules/nba-2026-27.json` | 1.200 trận, 30 đội, snapshot PDF ngày 13/08/2026 | Dữ liệu lịch theo bản công bố; không đồng bộ live. |
| `assets/logos/`, `res/font/`, `res/drawable-nodpi/` | Logo, font và nền giao diện | Giữ thông tin nguồn/giấy phép tương ứng. |

`matchId` tách inventory từng trận; demo có ID riêng `rubric-demo-200`. Standing là vị trí đứng có ID, được tính trong 200 vị trí. Nhãn, đường kẻ và trang trí không tính vào số đối tượng.

Lịch lưu thời gian UTC và hiển thị theo **Asia/Ho_Chi_Minh**. Các lượt NBA Cup chưa có đối thủ/giờ trong snapshot được ghi chờ công bố; không tạo trận giả. Xem quy trình nhập, hash nguồn và giới hạn tại [NBA_SCHEDULE.md](docs/NBA_SCHEDULE.md).

### Dữ liệu người dùng

Firebase quản lý xác thực. `AccountScope` xác định vùng lưu cục bộ theo **Firebase UID**; SharedPreferences lưu profile/theme và SQLite lưu booking mô phỏng. Tài khoản mới có vùng dữ liệu riêng; dữ liệu demo cũ giữ trong vùng offline. Đây là lưu trữ trên thiết bị, không phải đồng bộ vé lên cloud. Chi tiết ở [ACCOUNT_DATA.md](docs/ACCOUNT_DATA.md).

<a id="5-chuyen-doi-toa-do"></a>

## 5. Chuyển đổi tọa độ

`ViewportTransform` quản lý phép biến đổi từ **world** — tọa độ hình học đã chiếu của sơ đồ — sang **screen** — tọa độ cục bộ trong `ArenaView`. Camera dùng tỷ lệ đồng nhất `s` và độ dịch `tx`, `ty`:

```text
screenX = s × worldX + tx
screenY = s × worldY + ty

        ┌ s  0  tx ┐
M   =   │ 0  s  ty │
        └ 0  0   1 ┘

screenPoint = M × worldPoint
worldPoint  = inverse(M) × screenPoint

worldX = (screenX − tx) / s
worldY = (screenY − ty) / s
```

`tx`, `ty` đã bao gồm dịch chuyển để fit/căn giữa và pan; padding xác định vùng viewport. Ví dụ `world = (100, 200)`, `s = 2`, `tx = 30`, `ty = −10` cho `screen = (230, 390)`; phép nghịch đảo trả lại `(100, 200)`.

- **Vẽ:** `canvas.concat(matrix)` áp dụng camera lên hình học.
- **Chạm:** `matrix.invert(inverse)` và `inverse.mapPoints(...)` đưa touch về world trước hit-testing.
- **Pinch:** lấy điểm world dưới tâm hai ngón cũ rồi tính lại độ dịch để neo điểm đó dưới tâm mới; giới hạn tỷ lệ min/max.
- **Pan:** giới hạn độ dịch theo bounds của sơ đồ và viewport; khi sơ đồ nhỏ hơn viewport thì căn giữa.

Mã tương ứng: [ViewportTransform.java](app/src/main/java/com/example/nbatickethub/ui/arena/ViewportTransform.java).

<a id="6-phuong-phap-hit-testing"></a>

## 6. Phương pháp hit-testing

Một tap được xử lý theo chuỗi sau:

1. **Phân biệt gesture:** kiểm tra độ dịch touch, thời gian và pointer để tránh biến thao tác kéo/pinch thành tap.
2. **Đổi tọa độ:** đưa điểm screen về world bằng inverse Matrix đang dùng để vẽ.
3. **Tìm ứng viên:** tra spatial grid theo khu vực, loại nhanh điểm ngoài bounding box.
4. **Kiểm tra chính xác:** kiểm tra điểm nằm trong tứ giác của vị trí bằng dấu tích có hướng trên bốn cạnh.
5. **Áp dụng state:** kiểm tra visibility, bộ lọc và trạng thái khả dụng, rồi chuyển action cho nguồn lựa chọn chung.

Điểm trong lối đi, sân hoặc ngoài sơ đồ trả về **không có vị trí**. Thuật toán không tự hút điểm chạm vào ghế gần nhất. Với cạnh chung, kết quả được phân xử cố định theo chỉ số hình học nhỏ nhất.

Ở sân lớn, thao tác tại mức tổng thể còn dùng `SectionHitTester` để mở khu; demo 200 hiển thị từng vị trí ngay ở mức fit và hỗ trợ chọn/bỏ trực tiếp.

Mã tương ứng: [SeatHitTester.java](app/src/main/java/com/example/nbatickethub/geometry/SeatHitTester.java), [ArenaView.java](app/src/main/java/com/example/nbatickethub/ui/arena/ArenaView.java).

<a id="7-quan-ly-trang-thai"></a>

## 7. Quản lý trạng thái

`ArenaSelection` giữ tập ID bằng `LinkedHashSet`, trạng thái focus/preview/đổi ghế, điều kiện lọc và tổng tiền mô phỏng. Canvas, bộ lọc và Bottom Sheet đọc cùng nguồn; action chọn/xóa cập nhật state rồi thông báo qua `LiveData` revision trong ViewModel.

| Thao tác | Cách giữ tính nhất quán |
| --- | --- |
| Chọn/bỏ trên Canvas | Cập nhật ID và tổng; sheet/render nhận lại state chung. |
| Xóa một dòng trong sheet | Xóa đúng ID; Canvas bỏ viền lựa chọn tương ứng. |
| Áp dụng bộ lọc | Giữ lựa chọn cũ; hiển thị số mục ngoài lọc và thông báo khi không có kết quả. |
| Chạm một dòng đã chọn | Highlight vị trí; khi mục nằm ngoài lọc, thao tác focus xóa lọc để hiện lại mục đó. |
| Reset View | Chỉ đưa camera về mặc định; không xóa selection hoặc filter. |
| Xoay màn hình | MainActivity giữ nguyên màn và map đang mở, chỉ cập nhật bố cục/viewport; giữ ID/filter/sheet, bản nháp và tâm world + tỷ lệ zoom so với fit. ViewModel vẫn giữ state cho các trường hợp recreation khác. |
| Đổi tài khoản | Hủy hiệu lực phiên cũ, bỏ callback cũ và tạo lại state đúng chủ sở hữu. |

ViewModel không giữ Activity, View hoặc bitmap. Draft lựa chọn được giữ qua **configuration change**; không cam kết khôi phục draft sau khi tiến trình bị hệ điều hành kết thúc. Booking đã xác nhận được lưu riêng trong SQLite.

Mã tương ứng: [ArenaSelection.java](app/src/main/java/com/example/nbatickethub/state/ArenaSelection.java), [ArenaSelectionViewModel.java](app/src/main/java/com/example/nbatickethub/state/ArenaSelectionViewModel.java).

<a id="8-toi-uu-hieu-nang"></a>

## 8. Tối ưu hiệu năng

| Biện pháp | Cách triển khai |
| --- | --- |
| **Tái sử dụng đồ họa** | Cache `Paint`, `Path`, `RectF`, hình học và nhóm path vẽ; tránh dựng đối tượng đồ họa nặng lặp lại trong `onDraw()`. |
| **Giới hạn phần cần vẽ** | Culling ngoài vùng nhìn; LOD chuyển giữa mức khu/hàng/ghế cho sân lớn. Demo 200 giữ chi tiết vị trí ở mức fit. |
| **Giảm tải main thread** | Đọc assets, validate, compile geometry/index và decode nền chạy trên worker. |
| **Cache có giới hạn** | Cache venue/hình học theo LRU; inventory và lựa chọn vẫn được cập nhật theo trận/phiên. |
| **Redraw theo sự kiện** | Invalidate khi dữ liệu, state, gesture hoặc animation thay đổi; không chạy vòng vẽ liên tục khi màn hình đứng yên. |
| **Chặn kết quả tải cũ** | Kiểm generation/lifecycle/session trước khi publish để kết quả worker cũ không ghi đè màn đang xem. |

[PERFORMANCE.md](docs/PERFORMANCE.md) ghi phép đo mở sân và CPU của lần vẽ đầu ở một phiên bản trước. Các số đó không phải FPS/GPU và không được dùng để khẳng định độ mượt trên mọi thiết bị hoặc phiên bản hiện tại.

<a id="9-kiem-thu-va-ket-qua"></a>

## 9. Kiểm thử và kết quả

Chạy từ repository root:

```powershell
./gradlew.bat assembleDebug
./gradlew.bat testDebugUnitTest
./gradlew.bat lintDebug

# Chỉ khi có emulator hoặc thiết bị kiểm thử:
./gradlew.bat connectedDebugAndroidTest
```

**Mốc kiểm chứng ngày 28/11/2026, sau khi dọn repository:**

| Kiểm tra | Kết quả đã ghi nhận |
| --- | --- |
| Build debug | Thành công |
| Unit test JVM | **108 đạt**, 0 failure/error/skipped |
| Android Lint | **0 lỗi**, 200 cảnh báo |
| Instrumentation / điện thoại | Không chạy lại trong lượt dọn repo; các lượt trước có phạm vi và phiên bản riêng. |

Test bao phủ model/JSON, geometry, selection/filter, tọa độ, tap sát biên sau transform, đồng bộ sheet, reset, rotation và lưu trữ theo tài khoản. Không coi mỗi dòng trong bảng là bằng chứng đã kiểm tra toàn bộ app trên thiết bị thật. Các lượt Android và giới hạn theo phiên bản được ghi tại [PROGRESS.md](docs/PROGRESS.md).

Google Sign-In thành công trên thiết bị thật, độ mượt thao tác và kiểm tra toàn bộ giao diện trên bản cuối vẫn cần được xác nhận riêng; test storage với UID giả lập không thay thế đăng nhập Google thực tế.

<a id="10-video-minh-hoa"></a>

## 10. Video minh họa

> **Đường dẫn video: CHƯA BỔ SUNG.**
>
> Sau khi quay và đăng, thay dòng trên bằng link thật, kiểm tra quyền xem và giữ thời lượng **01–05 phút**.

| Đoạn demo gợi ý | Nội dung cần thể hiện |
| --- | --- |
| **00:00–00:25** | Mở demo 200 vị trí; giới thiệu phân khu, trạng thái và legend; nêu rõ mô phỏng. |
| **00:25–01:15** | Pan tới biên, pinch hai ngón, tap sau pan/zoom và gần biên; chọn/bỏ vị trí. |
| **01:15–02:00** | Lọc, xem kết quả rỗng, xóa lọc; kiểm tra lựa chọn đang có. |
| **02:00–02:50** | Sheet thu/mở, cuộn, highlight/xóa từng mục và quan sát đồng bộ Canvas. |
| **02:50–03:40** | Reset về góc nhìn mặc định; xoay ngang/dọc và kiểm tra selection/filter còn giữ. |

Quay ứng dụng Android đang chạy. Các phần mở rộng chỉ nên thêm sau khi video đã thể hiện đủ các thao tác bắt buộc.

<a id="11-nhat-ky-su-dung-ai-agent"></a>

## 11. Nhật ký sử dụng AI Agent

Dự án có sử dụng **Codex — AI Agent** để hỗ trợ phát triển. **[Nhật ký AI](docs/AI_LOG.md)** ghi theo từng lượt: prompt thực tế, nhiệm vụ giao, phần mã được tạo/chỉnh sửa, lỗi/hạn chế và cách kiểm tra/điều chỉnh theo mục 5.5. Dưới đây là phần tóm tắt quá trình sử dụng.

| Phạm vi giao cho Agent | Kết quả AI hỗ trợ | Cách kiểm tra và điều chỉnh được ghi nhận |
| --- | --- | --- |
| Phân tích đề, kiến trúc | Đối chiếu rubric, đề xuất model, hierarchy, camera và state. | Rà PDF gốc, so với yêu cầu; tách bắt buộc và mở rộng trong tài liệu. |
| Canvas và tương tác | Sinh/sửa renderer, Matrix, spatial index, selection, filter và sheet. | JVM/Android tests; sửa vấn đề touch, sheet và xoay màn hình theo kết quả thực tế. |
| Tính năng mở rộng | Lịch snapshot, UI, theme, auth, UID-scoped storage và booking mô phỏng. | Kiểm tra nguồn lịch, cấu hình build, hồi quy và kiểm thử lưu trữ; giữ giới hạn về Google E2E. |
| Debug và chất lượng | Phân tích log, bổ sung test, xử lý lỗi lint và callback/lifecycle. | Chạy Gradle, đọc report, phân biệt lỗi app/test/môi trường; không che lỗi bằng cách bỏ assertion. |
| Tài liệu và bàn giao | Viết hướng dẫn, nhật ký, audit yêu cầu, dọn preview và trình bày lại README. | Đối chiếu code, kiểm tra liên kết, diff và file đưa vào Git; giữ video ở trạng thái chưa có. |

**Lỗi và giới hạn:** test cũ từng giả định luồng khởi động không còn đúng; một số lượt emulator gặp lỗi hệ thống; đo thời gian mở sân không chứng minh FPS; Google credential cancellation không đồng nghĩa đăng nhập Firebase thành công. Các lần xử lý và phần chưa kiểm chứng được giữ trong AI log, không thay bằng tuyên bố hoàn thành chung.

**Vai trò sinh viên:** xác định yêu cầu, cung cấp dữ liệu/tham chiếu và phản hồi để điều chỉnh. Sinh viên chịu trách nhiệm toàn bộ mã nộp, tự đọc/hiểu, chạy kiểm tra và điều chỉnh kết quả AI, đồng thời tuân thủ quy định học thuật. Các test do Agent chạy được phân biệt với xác nhận trực tiếp của sinh viên; chỉ ghi nhận việc review/kiểm thử của sinh viên khi có bằng chứng hoặc xác nhận thực tế.

<a id="12-tai-lieu-du-an"></a>

## 12. Tài liệu dự án

| Tài liệu | Nội dung |
| --- | --- |
| [Đề thi gốc](docs/sources/De_thi_giua_ky_CNTN2024.pdf) · [REQUIREMENTS](docs/REQUIREMENTS.md) | Yêu cầu chính thức và truy vết tiêu chí. |
| [DESIGN](docs/DESIGN.md) · [ROADMAP](docs/ROADMAP.md) | Thiết kế và các giai đoạn triển khai. |
| [PROGRESS](docs/PROGRESS.md) | Kết quả thực tế và giới hạn theo từng lượt kiểm chứng. |
| [SOURCES](docs/SOURCES.md) · [NBA_SCHEDULE](docs/NBA_SCHEDULE.md) | Nguồn tài nguyên và dữ liệu lịch. |
| [AUTH](docs/AUTH.md) · [ACCOUNT_DATA](docs/ACCOUNT_DATA.md) | Firebase, Google Sign-In và dữ liệu theo tài khoản. |
| [PERFORMANCE](docs/PERFORMANCE.md) | Phương pháp, kết quả và giới hạn phép đo hiệu năng. |
| [AI_LOG](docs/AI_LOG.md) · [Asset tools](tools/README.md) | Nhật ký AI và công cụ tạo tài nguyên Android. |

Repository giữ source, test, Gradle Wrapper, tài nguyên runtime và tài liệu. Preview HTML đã được loại bỏ. APK, log, ảnh QA, cache/build output, `local.properties` và cấu hình Firebase riêng được Git bỏ qua; không nén toàn bộ thư mục làm việc nếu nộp thêm gói source ZIP.
