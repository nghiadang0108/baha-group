# THUYẾT MINH KỸ THUẬT
**Đề tài:** Website Thiết lập Quảng cáo Trả phí Tự động (BAHA Ads Assistant)

---

## 1. Kiến trúc tổng thể (Spring Boot + ReactJS)

Hệ thống tách biệt rõ ràng giữa **Giao diện người dùng (Frontend)** và **Xử lý nghiệp vụ + Tích hợp ngoài (Backend)**:

- **Frontend (ReactJS 18 + TypeScript + Vite + Tailwind CSS):**
  - Thiết kế theo mô hình **Wizard 8 bước (B1–B8)** với ngôn ngữ đời thường cho chủ cửa hàng (~45 tuổi), loại bỏ hoàn toàn các thuật ngữ kỹ thuật như CPC, CPM, CTR.
  - Có sẵn màn hình **Xem trước quảng cáo (B6)** mô phỏng giao diện Facebook/Instagram Sponsored Post.
  - Giao tiếp với Backend qua REST API (`/api/*`) thông qua Vite proxy (dev) hoặc CORS cấu hình sẵn.

- **Backend (Spring Boot 3.4 + Java 21):**
  - `CampaignController`, `SuggestionController`, `TelegramController`, `HealthController`: Cung cấp REST API chuẩn.
  - `CampaignValidationService`: Tính toán ngân sách ngày/tổng, ước lượng kết quả hiển thị dễ hiểu, kiểm tra dữ liệu thiếu/sai và áp dụng quy tắc **Kiểm soát ngân sách** (vượt ngưỡng cấu hình sẽ chuyển `Chờ phê duyệt`).
  - `SuggestionService`: Bộ gợi ý thông minh theo ngành hàng (rule-based) và hỗ trợ nâng cấp qua Gemini API nếu có `GEMINI_API_KEY`.
  - `StorageService`: Lưu trữ bền vững danh sách chiến dịch và nhật ký Telegram vào tệp JSON (`data/campaigns.json`) với cơ chế khóa đọc/ghi an toàn (`ReentrantReadWriteLock`).
  - `TelegramService`: Gọi trực tiếp **Telegram Bot API (`sendMessage`)** từ phía server để bảo mật tuyệt đối `TELEGRAM_BOT_TOKEN`.

---

## 2. Kiến trúc kết nối Nền tảng Quảng cáo & Hướng mở rộng đa nền tảng

Để đáp ứng yêu cầu mở rộng sang **Zalo Ads, TikTok Ads, Google Ads / YouTube Ads** mà không phải viết lại website (Câu hỏi 08), Backend áp dụng **Adapter Pattern**:

1. **Interface chung `AdPlatformAdapter`:**
   - `buildPayload(CampaignDraft)`: Chuyển đổi dữ liệu chung từ người dùng thành cấu trúc JSON đặc thù của từng nền tảng.
   - `submitCampaign(CampaignDraft)`: Thực hiện gửi chiến dịch (hoặc chạy mô phỏng nếu chưa có quyền API).
   - `hasLiveCredentials()`: Kiểm tra xem hệ thống có token thật của nền tảng đó hay không.

2. **Triển khai `MetaAdsAdapter` (Facebook / Instagram Ads):**
   - **Phương thức xác thực dự kiến:** OAuth 2.0 / Meta System User Access Token (Marketing API v21.0).
   - **Cấu trúc dữ liệu tạo chiến dịch:** Chia thành 3 cấp chuẩn của Meta Marketing API:
     1. `campaign`: `name`, `objective` (`OUTCOME_ENGAGEMENT` / `OUTCOME_TRAFFIC` / `OUTCOME_SALES`), `status: "PAUSED"` (luôn tạo ở trạng thái Tạm dừng để đảm bảo an toàn tài chính).
     2. `adSet`: `daily_budget`, `optimization_goal`, `start_time`, `end_time`, `targeting` (`geo_locations`, `age_min`, `age_max`, `genders`, `flexible_spec_keywords`).
     3. `adCreative`: `page_id`, `link_data` (`message`, `name`, `call_to_action`).
   - **Cách gửi/nhận trạng thái & xử lý lỗi:** Gửi `POST /v21.0/act_{ad_account_id}/campaigns`, đọc `id` trả về từ Meta Graph API. Nếu lỗi HTTP hoặc thiếu quyền, bắt exception, giữ chiến dịch ở trạng thái `Bản nháp`, ghi `lastError` và gửi cảnh báo `INTEGRATION_ERROR` về Telegram.

3. **Mở rộng sang Zalo Ads, TikTok Ads, Google Ads:**
   - Hiện tại `PlatformAdapterRegistry` đã đăng ký sẵn `PlannedPlatformAdapter` cho `zalo`, `tiktok`, `google`.
   - Khi cần tích hợp thật cho Zalo Ads: chỉ cần tạo class `ZaloAdsAdapter implements AdPlatformAdapter` và đăng ký vào `PlatformAdapterRegistry` — toàn bộ giao diện ReactJS 8 bước, validation, phê duyệt và thông báo Telegram **không cần sửa đổi**.

---

## 3. Phân biệt trạng thái & Nguyên tắc an toàn

- **Phân biệt rõ 6 trạng thái:** `Bản nháp`, `Chờ phê duyệt`, `Mô phỏng`, `Đã gửi nền tảng`, `Đang chạy thực tế`, `Đã từ chối`.
- **Không giả mạo tích hợp:** Nếu chưa có `META_ACCESS_TOKEN` và `META_AD_ACCOUNT_ID`, hệ thống luôn gắn nhãn `Mô phỏng` và ghi rõ không phát sinh chi phí.
- **Bảo mật bí mật hệ thống:** Toàn bộ token (`TELEGRAM_BOT_TOKEN`, `META_ACCESS_TOKEN`, `GEMINI_API_KEY`) chỉ nằm trong `.env` (đã đưa vào `.gitignore`), chỉ đọc ở Backend Spring Boot, không bao giờ gửi xuống Frontend ReactJS.
- **Điều kiện chuyển sang vận hành thật:**
  1. Có Business Manager, Tài khoản quảng cáo Meta (đã gắn phương thức thanh toán) và Fanpage hợp lệ.
  2. Xin quyền `ads_management` và `pages_read_engagement` qua quy trình App Review của Meta.
  3. Mở rộng `MetaAdsAdapter.submitCampaign()` để gọi tuần tự 4 endpoint: `/campaigns` -> `/adsets` -> `/adcreatives` -> `/ads` (vẫn giữ `PAUSED` cho tới khi chủ cửa hàng bấm kích hoạt).
