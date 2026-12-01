# Docker frontend

Chạy lệnh trong thư mục `Web-FE`:

```powershell
Copy-Item .env.example .env
docker compose up --build -d
```

Mở http://localhost:3000. FE thuộc project `agripulse-fe`, độc lập với Compose của BE.

Trong `.env`:

- `WEB_PORT=3000`: cổng truy cập FE.
- `BACKEND_URL=http://host.docker.internal:8080`: BE trên cùng máy, có thể chạy Docker hoặc chạy Java trực tiếp.
- Nếu BE ở máy khác: `BACKEND_URL=http://<dia-chi-be>:8080`.
- Không thêm `/api` hoặc dấu `/` cuối URL. URL này được Nginx sử dụng bên trong container; không dùng `localhost` để trỏ tới máy chủ.

Nginx đọc URL khi khởi động qua template, giữ nguyên đường dẫn `/api/...`, query string và các biến Nginx. Không cần chung network hoặc tạo project BE trước; khi BE chưa sẵn sàng, FE vẫn hiển thị nhưng API có thể trả 502/504.

```powershell
docker compose logs -f frontend
docker compose restart frontend
# Sau khi đổi .env, tạo lại container để áp dụng biến mới:
docker compose up -d --force-recreate frontend
docker compose down
```

Các lệnh trên chỉ quản lý frontend. Cấu hình hostname tới host theo [Docker networking](https://docs.docker.com/compose/how-tos/networking/).
