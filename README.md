# BAHA Ads Assistant — Hệ thống Thiết lập & Vận hành Quảng cáo Trả phí

Sản phẩm thực tế cho người dùng cuối (chủ cửa hàng, doanh nghiệp SME) thiết lập, phê duyệt và vận hành chiến dịch quảng cáo trả phí trên nền tảng **Spring Boot 3.4 (Java 21) + ReactJS 18 + PostgreSQL/H2 + Telegram Bot API + Meta Marketing API v21.0**.

---

## 1. Tính năng thực tế cho người dùng

- **Đăng ký & Đăng nhập tài khoản (JWT + BCrypt):** Phân tách dữ liệu theo từng chủ cửa hàng (`OWNER`) và quản lý phê duyệt (`ADMIN`).
- **Quy trình 8 bước dễ hiểu (B1–B8):** Giao diện tiếng Việt đời thường, loại bỏ thuật ngữ CPC/CPM/CTR, hỗ trợ tải ảnh/video xem trước và hiển thị mẫu quảng cáo Facebook/Instagram.
- **Kết nối Meta Marketing API v21.0 toàn trình:**
  - Tạo đủ 4 cấp: `Campaign` (trạng thái `PAUSED` an toàn) → `AdSet` → `AdCreative` → `Ad`.
  - Hỗ trợ **Kích hoạt chạy thật (`ACTIVE`) / Tạm dừng (`PAUSED`)** ngay trên giao diện.
  - Hỗ trợ **Đồng bộ số liệu hiệu quả thực tế** (`Reach`, `Impressions`, `Spend`, `Results`) từ Meta Insights API.
  - Tự động chuyển sang chế độ **Mô phỏng an toàn** nếu chưa gắn `META_ACCESS_TOKEN`.
- **Kiểm soát ngân sách & Phê duyệt:** Ngân sách vượt ngưỡng (`2.000.000 đ/ngày`) tự động chuyển `Chờ phê duyệt` và báo Telegram cho quản lý duyệt.
- **Thông báo Telegram THẬT:** Gửi trực tiếp từ Spring Boot Backend về Telegram Bot khi tạo chiến dịch, chờ duyệt, phê duyệt/từ chối, bật/tắt chạy thật hoặc khi có lỗi API.

---

## 2. Cấu hình môi trường (`.env`) & Kết nối Supabase

```bash
cd /Users/lehaiau/.gemini/antigravity/scratch/baha-ads-platform
cp .env.example .env
```
- **Telegram thật:** Điền `TELEGRAM_BOT_TOKEN` và `TELEGRAM_CHAT_ID`.
- **Supabase PostgreSQL:** Vào **Supabase Dashboard → Project Settings → Database → Connect → Session pooler**, lấy host/user/password và bỏ dấu `#` ở 4 dòng `DB_URL`, `DB_USER`, `DB_PASSWORD`, `DB_DRIVER` trong `.env`. Khi khởi động `mvn spring-boot:run`, Spring Boot sẽ tự động tạo 3 bảng (`users`, `campaigns`, `telegram_logs`) trên Supabase.
- **Meta Ads thật (tùy chọn):** Điền `META_ACCESS_TOKEN`, `META_AD_ACCOUNT_ID`, `META_PAGE_ID`.

---

## 3. Cách chạy

### Cách 1: Deploy Production bằng Docker Compose (PostgreSQL + Spring Boot + Nginx)
```bash
docker compose up -d --build
```
Truy cập website tại: `http://localhost`

### Cách 2: Chạy trực tiếp trên máy (H2 File DB + Vite Dev)
1. **Backend Spring Boot (port 8080):**
   ```bash
   cd backend
   mvn test
   mvn spring-boot:run
   ```
2. **Frontend ReactJS (port 5173):**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Truy cập website tại: `http://localhost:5173`

*(Tài khoản khởi tạo sẵn nếu muốn dùng thử nhanh: `owner@bahagroup.vn` / `123456` và `admin@bahagroup.vn` / `123456`; hoặc bấm **Tạo tài khoản mới** ngay trên màn hình đăng nhập).*
