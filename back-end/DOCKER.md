# Docker backend

Chạy lệnh trong thư mục `Server-BE`:

```powershell
# Chỉ tạo nếu bạn chưa có envs/.env; giữ nguyên file đã cấu hình.
if (!(Test-Path envs/.env)) { Copy-Item envs/.env.template envs/.env }
# Sửa cấu hình trong envs/.env
docker compose --env-file envs/.env up --build -d
docker compose --env-file envs/.env ps
```

Project `agripulse-be` chỉ chạy backend, kết nối PostgreSQL trên **Supabase** theo cấu hình có sẵn trong `envs/.env`. Không khởi tạo PostgreSQL nội bộ hoặc volume database. Backend tự chạy Flyway, mở cổng `BACKEND_PORT` (mặc định `8080`). Readiness: http://localhost:8080/api/health.

File cấu hình là **`envs/.env`**, mẫu là **`envs/.env.template`**. Docker Compose không tự tìm file trong thư mục con: dùng `--env-file envs/.env` để nạp biến vào cấu hình Compose. Service backend cũng đọc file này qua `env_file`; `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` giữ đúng giá trị Supabase của bạn. Không cần di chuyển file env hoặc nhúng bí mật vào image. Dùng thông tin kết nối database trong Supabase Dashboard, không dùng API key thay cho mật khẩu database.

`ADAFRUIT_ENABLED=true` cùng `ADAFRUIT_USERNAME`/`ADAFRUIT_KEY` cho phép gửi lệnh tới thiết bị thật. Đặt `ALLOWED_ORIGINS` theo địa chỉ frontend. Mỗi giá trị còn lại có ví dụ trong `envs/.env.template`.

```powershell
docker compose --env-file envs/.env logs -f backend
docker compose --env-file envs/.env restart backend
docker compose --env-file envs/.env up --build -d backend
# Sau khi đổi .env:
docker compose --env-file envs/.env up -d --force-recreate backend
docker compose --env-file envs/.env down
```

Các lệnh này không tác động container FE hoặc dữ liệu Supabase. Nếu từng chạy PostgreSQL nội bộ theo Compose cũ, chuyển sang cấu hình mới bằng:

```powershell
docker compose --env-file envs/.env up -d --remove-orphans backend
```

Lệnh này tạo lại backend với cấu hình Supabase và dọn container database cũ khỏi project. Volume PostgreSQL cũ vẫn được giữ; không cần xóa volume để dùng Supabase. Dữ liệu cũ trong PostgreSQL nội bộ không tự chuyển sang Supabase.

Nếu thấy `Driver org.postgresql.Driver claims to not accept jdbcUrl` và URL còn `${DB_PORT}`, container chưa nhận đủ biến môi trường; đây không phải lỗi thiếu driver. Chạy lại lệnh Compose với `--env-file` như trên, không chạy riêng image backend không kèm cấu hình. `restart` không nạp lại biến env đã thay đổi; dùng `up -d --force-recreate backend`.
