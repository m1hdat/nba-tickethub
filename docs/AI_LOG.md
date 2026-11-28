# Nhật ký sử dụng AI Agent

**Dự án:** NBA TicketHub · **Agent:** Codex · **Thời gian:** 24–28/11/2026

Bản này tóm tắt theo mục 5.5 của đề thi. Prompt và diễn biến chi tiết được giữ nguyên trong [nhật ký đầy đủ](AI_LOG_HISTORY.md).

## 1. Nhiệm vụ, mã hỗ trợ và kiểm chứng

| Thời gian | Nhiệm vụ giao cho Agent | Mã/tài liệu AI tạo hoặc chỉnh sửa | Lỗi, hạn chế | Kiểm tra và điều chỉnh đã ghi nhận |
| --- | --- | --- | --- | --- |
| 24/11 | Phân tích đề, thiết kế kiến trúc và dữ liệu. | `model/`, `data/`, compiler hình học; REQUIREMENTS, DESIGN. | Phạm vi sân đầy đủ lớn hơn khoảng số đối tượng của rubric. | Đối chiếu PDF gốc; tách dữ liệu mock và yêu cầu mở rộng, bổ sung demo riêng 200 vị trí ở giai đoạn sau. |
| 25–27/11 | Vẽ Canvas, pan/zoom, hit-testing; chọn/lọc ghế và Bottom Sheet. | `ArenaView`, `ViewportTransform`, `SeatHitTester`, `ArenaSelection`, ViewModel, `SeatSheetController`, `RubricDemo`. | Có lỗi sheet trên màn thấp, trạng thái khi xoay và test giả định luồng mở app cũ; emulator từng mất focus do lỗi hệ thống. | Agent kiểm tra transform/tap sát biên, filter/reset/sheet/rotation; sửa layout và setup test, giữ các assertion nghiệp vụ. |
| 26–28/11 | Khám phá trận, nhập lịch và chỉnh giao diện/theme. | `BrowseController`, `MatchPickerController`, `NbaScheduleRepository`, `ThemeStudioController`, Java/XML và asset lịch. | Lịch là snapshot, không cập nhật live; một số card chưa cân đối. | Đối chiếu 1.200 trận với 2.400 dòng lịch theo đội; sinh viên gửi ảnh/phản hồi UI, Agent chỉnh card, bố cục và nhãn. |
| 26–28/11 | Gợi ý ghế và lưu đặt vé mô phỏng. | `SeatFinder`, `BookingStore`, `BookingController` và test. | Vé/giá/tồn kho mô phỏng, lưu cục bộ; nhóm ghế cần tránh ghép qua lối đi. | Agent kiểm tra nhóm cùng hàng/khu, transaction SQLite và xung đột ghế; tách inventory theo trận. |
| 28/11 | Firebase/Google Sign-In và dữ liệu theo tài khoản. | `AuthActivity`, `AuthViewModel`, `AuthSession`, `AccountScope`, `ThemePreferences`, Gradle và test. | Google credential từng trả `TYPE_USER_CANCELED`; chưa xác minh đăng nhập Google thành công trên bản cuối. | Sinh viên báo lỗi và cung cấp cấu hình Firebase; Agent kiểm tra package/SHA/resource, sửa callback/lifecycle và kiểm thử lưu trữ theo UID. Test UID giả lập không thay thế Google E2E. |
| 28/11 | Hoàn thiện UI, kiểm tra yêu cầu, dọn repo và tài liệu nộp. | Layout Account/My Tickets, `.gitignore`, README, PROGRESS, AI log; bỏ HTML preview. | Có 3 lỗi lint về tint; video chưa có link thật. | Sinh viên cung cấp ảnh, yêu cầu giữ Firebase và phản hồi UI; Agent sửa `app:tint`, kiểm tra file nộp/liên kết. Mốc kiểm chứng sau dọn repo: build đạt, 108 JVM test đạt, lint 0 lỗi/200 cảnh báo. |

Các kết quả test trên do **Agent chạy** và được ghi theo từng phiên bản trong [PROGRESS.md](PROGRESS.md), không phải tuyên bố sinh viên đã tự chạy toàn bộ kiểm thử.

## 2. Cách sinh viên kiểm tra và yêu cầu điều chỉnh

- Cung cấp đề bài, dữ liệu và ảnh tham chiếu; yêu cầu giữ Java/Views/XML, Canvas và decor sân của 30 đội.
- Gửi ảnh Samsung để chỉ ra card đội lệch, báo lỗi sau khi chọn Gmail và yêu cầu sửa chuyển trang Account → Games; Agent điều chỉnh mã theo các phản hồi đó.
- Xác nhận thấy giao diện ổn, yêu cầu dọn preview nhưng giữ Firebase. Chưa có xác nhận đã đọc/hiểu toàn bộ mã hoặc tự kiểm tra hết các ca; không ghi nhận các việc này là đã hoàn thành.

Sinh viên chịu trách nhiệm mã nguồn nộp, tự kiểm tra/điều chỉnh kết quả AI và tuân thủ quy định học thuật. Kiểm tra Google Sign-In thực tế, độ mượt bản cuối và video cần bằng chứng riêng.

## 3. Lượt biên tập nhật ký này — 28/11/2026

- **Yêu cầu:** “hmmm ai log hien tai dang hoi dai qa va thua mua :)) viet gon lai theo nhung tieu chi nay cho toi”, kèm ảnh mục 5.5.
- **AI hỗ trợ:** gom các lượt theo nhiệm vụ, bỏ lặp ở bản tóm tắt; lưu nguyên bản lịch sử, cập nhật liên kết README và PROGRESS.
- **Kiểm tra:** đối chiếu với nhật ký cũ, kiểm tra hash bản lưu, Markdown/liên kết và diff; chỉ sửa tài liệu, không chạy lại build/test hoặc thay đổi code.
- **Công bố:** sinh viên yêu cầu “hmm push lai AI log va readme len”; Agent kiểm tra bốn file tài liệu, commit và push thường lên `origin/main`, đối chiếu remote sau khi thực hiện. Không sửa code hoặc bản lịch sử.
