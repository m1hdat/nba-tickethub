# Android asset tools

Các file này là mã nguồn tạo/nhập tài nguyên Android; không cần chạy khi build hoặc mở app. Tài nguyên cần dùng đã có trong `app/src/main/`.

| Tool | Công dụng |
| --- | --- |
| `generate-arena-assets.py` | Tạo catalog, hình học khán đài và court mock; dùng `arena_layouts.py` và `court_designs.py`. Chạy lại sẽ ghi đè JSON mô phỏng. |
| `import-nba-schedule.py` | Nhập snapshot lịch từ ba PDF; `--check` kiểm nhập lại mà không ghi đè dữ liệu. Xem [NBA_SCHEDULE](../docs/NBA_SCHEDULE.md). |
| `download-team-logos.py` | Tải logo dùng nhận diện và ghi nguồn/hash; không cần tải lại để build. |
| `prepare-team-scenes.py` | Chuyển SVG người dùng cung cấp sang WebP Android; cần Pillow và resvg-py. |

SVG nền đội và nguồn tương ứng nằm trong [assets/team-scenes](assets/team-scenes/README.md). Giấy phép font được giữ trong `app/src/main/res/raw/font_licenses.txt`.

Preview HTML, bộ export Java/PowerShell, test Node và bộ vẽ ảnh QA từ preview đã được xóa theo yêu cầu người dùng. Kiểm thử ứng dụng bằng Gradle Wrapper tại repo root; không còn yêu cầu Node/browser để chạy dự án.
