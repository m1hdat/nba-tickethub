# Android và HTML — đối chiếu giao diện app chính

> Tài liệu đối chiếu lịch sử. Ngày 28/11/2026 người dùng yêu cầu bỏ preview HTML khỏi repo nộp bài. Các đường dẫn HTML/CSS bên dưới mô tả bản tham chiếu cũ đã xóa; giao diện Android đã duyệt vẫn giữ nguyên. Ảnh và log QA chỉ giữ cục bộ trong `output/`, không nộp cùng source.

Ngày làm việc: 28/11/2026. Chuẩn giao diện là `tools/arena-preview/index.html` và các stylesheet được file này thực sự tải (`theme.css`, `pdf-layout.css`, `fonts.css`). Không lấy các CSS cũ không còn được liên kết làm chuẩn.

Người dùng yêu cầu Android Java/XML/resources bám sát HTML đã duyệt và nhấn mạnh: “quan trong o app chinh chu cai 200 @@ ko phai phan core”. Phạm vi đối chiếu là các màn sản phẩm và luồng đặt vé của trận NBA; demo chấm bài 200 vị trí được giữ riêng để kiểm tra hồi quy.

## Các phần được đồng bộ

| Màn/thành phần | Thay đổi Android |
| --- | --- |
| Style chung | Bỏ tint Material mặc định còn phủ lên background tự vẽ; dùng Inter/Archivo offline, màu và kích thước từ HTML. Không đổi framework. |
| Home | Header gọn, avatar nét, Your colors, giữ nút vào demo riêng có khoảng cách; hero, font, logo nền trong suốt, giá/CTA, danh sách Upcoming games và View all. |
| Bottom nav | Một thanh nền tối, bốn icon + nhãn, dấu active và màu theo theme; nội dung nằm trong phần cuộn phía trên thanh. |
| Games/lịch tháng | Không lặp header Home; date strip 54×72dp cách 8dp, trạng thái active theo theme; khung tháng, tên tháng tiếng Anh, ngày/giờ Việt Nam và lọc cũ được giữ. |
| Teams | Ba cột theo từng division như index hiện tại, tab Đông/Tây, logo trong suốt, khoảng cách và tên dài tự xuống dòng. Không đổi danh sách 30 đội. |
| Your Colors | Dialog gọn như HTML; ô tìm kiếm, lưới hai cột, màu mẫu, Follow home và hai nút Cancel/Apply; chọn nháp không lưu trước khi Apply. |
| My Tickets/Account | Bỏ header Home lặp, khoảng cách tiêu đề/thẻ; Account là dialog gọn, CTA chính và các nút phụ theo đúng vai trò. Không sửa order đã lưu. |
| Game details | Giữ cấu trúc thẻ trận, hướng dẫn và CTA cố định đã có; dùng cùng typography/icon/style mới. |
| Seat Map | Header icon gọn, subtitle một dòng, legend tiếng Anh, Reset View 1×; màu UI qua resolver. Giữ scene theo homeTeamId, Canvas và geometry của sân. |
| Filters | Sheet nháp, chip và CTA theo theme; field giá tối đa, tick, stepper và vùng footer chừa navigation bar. Phân biệt không có ghế và có ghế nhưng không có nhóm liền nhau. |
| Your View | Khung dialog và ảnh 16:9 gọn; giữ renderer phối cảnh mô phỏng và thao tác mở/đóng, không thay nguồn ảnh hoặc hình học. |

## Giới hạn thiết kế cần phân biệt

- Dùng Android Views/Java/XML thật; HTML chỉ là chuẩn review, không nhúng WebView.
- Các vùng chạm Android giữ tối thiểu 48dp. Một số nút HTML có phần nền nhỏ hơn vùng chạm này; không giảm khả năng chạm để chạy theo số pixel.
- Font rasterization, font scale và system bars là khác biệt nền tảng; không tuyên bố hai nền tảng có ảnh pixel-identical.
- Không thay họa tiết mặt sân, scene SVG, logo giữa sân, màu/ký hiệu trạng thái ghế, phép biến đổi tọa độ hoặc tồn ghế theo trận.
- C/L/U được ánh xạ từ tên level trong metadata. P có tên `Club band` hoặc `Premier-inspired`, G là `Gallery`; không suy ra quyền Club/lounge và không ghi đè VIP/Standard/Standing gốc.

## Kiểm chứng

- Chrome headless chạy file local offline. Đã chụp Home và Filters ở 360/390/411/430px: không tràn ngang, CTA nằm trong khung. Đã thực hiện bộ lọc nháp, áp dụng, Clear và tìm nhóm hai ghế.
- Ảnh đối chiếu app chính dùng Home với theme Charlotte; đặt vé là MIL @ DET (`nba-2026-27-0065`), Follow home bật nên UI đặt vé theo Detroit và nền sân theo Detroit.
- Emulator có kích thước 1080×2400, density 420; vùng nội dung tương đương khoảng 411×866dp. Gallery chỉ cắt system bars bằng CSS khi trình bày; giữ nguyên file ảnh gốc.
- Đã xác nhận đủ 15 card có chiều cao sử dụng được ở mỗi miền, bao gồm hàng hai đội cuối division. Sửa lỗi `MATCH_PARENT` làm hàng này bị đo thấp khi có spacer.
- Các nhóm Android chạy lại: Filters **2/2**, tìm ghế/khôi phục **2/2**, demo/reset/rotation **4/4**, lịch thật **2/2**, luồng app chính chụp ảnh **1/1**. Đây là 11 ca khác nhau; không cộng các lần chạy lặp thành ca mới.
- Lượt toàn suite trước các chỉnh sửa cuối là **37/41**. Bốn ca fail đã được xử lý và chạy lại trong các nhóm trên: assertion giờ theo định dạng 12h mới của HTML; callback Spinner ban đầu hủy kết quả tìm ghế sau khôi phục; Reset bị layout đổi chiều cao ngắt animation; mở lại Filters sau Back chịu callback cũ. Giữ assertion kiểm tra hành vi.
- Không tuyên bố đã chạy lại toàn bộ 42 ca trên APK cuối. Mốc JVM/lint/APK cuối được chép từ báo cáo thực tế vào README/PROGRESS khi đóng gói.
- Samsung SM-A556E đã cài và mở được các APK trong quá trình sửa. Người dùng chọn tiếp tục bằng emulator khi đang dùng Samsung cho ứng dụng khác; ảnh nghiệm thu cuối trên Samsung còn chờ.

Ảnh và trang so sánh: `output/ui-review-2026-11-28/compare.html`. Không dùng ảnh demo 200 làm đại diện giao diện sản phẩm.

## Nhóm file và commit đề xuất

- UI chung: `UiSurfaces`, `UiShapes`, theme ngày/đêm, `ui_parity.xml`, icon nav/avatar và decor hero.
- Màn sản phẩm: `BrowseController`, `MatchPoster`, `TeamBadgeDrawable`, `MatchPickerController`, `ThemeStudioController`, `DemoAccountController`, `BookingController`; các XML Home/nav, calendar, account, match card và spacing.
- Luồng sân: `MainActivity`, `ArenaFilterController`, `SeatFinderController`, `SeatSheetController`, `SeatListView` và layout dọc/ngang/sheet. Logic tọa độ, hit-testing và hình học sân được giữ nguyên; Reset chỉ được đợi tới sau layout để animation không bị hủy.
- Kiểm tra: `AppUiParityInstrumentedTest`, `SeatFiltersInstrumentedTest`, các bước điều hướng/định dạng giờ trong test liên quan và kiểm thử semantic filter trên JVM.

Người dùng tự review, commit và push. Commit gợi ý: `fix: align native app screens with approved HTML reference`; bộ Filters có thể tách riêng thành `feat: unify seat map filters and adjacent seat search` theo diff thực tế.


## Screenshot correction, 2026-11-28

Home now has the theme dot and a single Your colors pill; the demo shortcut is in Account. Price uses Inter 900, the hero uses the reference tracking, and buttons have no Material letter spacing. Games uses the approved Vietnam-time caption, bright date values, compact filter row and two-line summary. Teams uses one inset conference switch and the rendered division heading size. See updated paired images for the current Android result; OS font rasterization and system bars remain platform-specific. HTML source is unchanged in this correction.
