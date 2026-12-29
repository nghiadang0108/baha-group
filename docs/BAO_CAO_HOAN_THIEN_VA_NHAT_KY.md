# BÁO CÁO MỨC ĐỘ HOÀN THIỆN, NHẬT KÝ & GỢI Ý TRẢ LỜI PHẢN BIỆN

---

## 1. Báo cáo mức độ hoàn thiện (Mục 08.06)

| Hạng mục | Trạng thái | Chi tiết |
|---|---|---|
| Luồng 8 bước (B1–B8) trên ReactJS | **Chạy thật** | Nhập thông tin, upload ảnh/video xem trước, chọn mục tiêu, đối tượng, ngân sách, nội dung, xem trước Facebook card, xác nhận, quản lý. |
| Backend REST API Spring Boot | **Chạy thật** | Lưu trữ bền vững vào `data/campaigns.json`, validation, tính ngân sách, cơ chế phê duyệt vượt ngưỡng. |
| Gửi thông báo Telegram | **Chạy thật** | Gọi `https://api.telegram.org/bot<TOKEN>/sendMessage` từ Spring Boot, gửi đủ tên chiến dịch, nền tảng, ngân sách, thời gian, trạng thái. |
| Kiểm soát ngân sách & Phê duyệt | **Chạy thật** | Ngân sách ngày >= `2.000.000 đ` tự động chuyển `Chờ phê duyệt`, yêu cầu quản lý bấm Phê duyệt / Từ chối ở B8. |
| Gợi ý nội dung & đối tượng | **Chạy thật** | Rule-based theo ngành hàng (Làm đẹp/Spa, Ẩm thực, Thời trang, Chung) + tùy chọn Gemini API. |
| Kết nối Meta Marketing API | **Mô phỏng (có sẵn nhánh Live `PAUSED`)** | Sinh payload chuẩn Meta API v21.0; chạy mô phỏng an toàn khi chưa gắn `META_ACCESS_TOKEN`. |
| Kết nối Zalo / TikTok / Google Ads | **Kiến trúc mở rộng** | Đã có `AdPlatformAdapter` interface và `PlannedPlatformAdapter` trong `PlatformAdapterRegistry`. |
| Kiểm thử tự động (JUnit 5) | **Chạy thật** | Kiểm thử tính ngân sách, validation, Meta payload builder, format tin nhắn Telegram. |

---

## 2. Minh bạch nguồn lực & Kế thừa (Mục 06)

- **Phần tự xây dựng:** Kiến trúc Spring Boot + ReactJS, luồng UX 8 bước cho chủ cửa hàng 45 tuổi, `AdPlatformAdapter` & `MetaAdsAdapter`, logic tính toán/validation/phê duyệt ngân sách, tích hợp Telegram Bot API, bộ test JUnit 5.
- **Thư viện mã nguồn mở sử dụng:** Spring Boot 3.4, Jackson, JUnit 5, React 18, Vite, Tailwind CSS, Lucide React Icons.
- **Phần AI hỗ trợ:** Hỗ trợ thiết kế cấu trúc dự án, sinh boilerplate React/Spring Boot và rà soát tài liệu kỹ thuật; toàn bộ luồng nghiệp vụ và kiểm thử được kiểm tra thực tế trên máy.

---

## 3. Nhật ký thực hiện (Mẫu để bạn cập nhật giờ làm thực tế)

- **Thời gian bắt đầu – kết thúc:** *(Điền thời gian thực tế của bạn)*
- **Khó khăn gặp phải:**
  1. Thiết kế giao diện sao cho người 45 tuổi chưa biết quảng cáo dùng được ngay -> *Giải pháp:* Bỏ thuật ngữ CPC/CPM/CTR, thay bằng "Số người dự kiến nhìn thấy" và "Lượt nhắn tin/liên hệ", thêm nút điền mẫu.
  2. Chưa có tài khoản quảng cáo Meta cấp quyền `ads_management` -> *Giải pháp:* Xây dựng `MetaAdsAdapter` sinh payload chuẩn v21.0 ở chế độ `Mô phỏng` an toàn, tách riêng trạng thái để không giả mạo.
  3. Bảo mật Token Telegram & Meta -> *Giải pháp:* Chỉ gọi API từ Spring Boot Backend, đọc qua `.env` và đưa `.env` vào `.gitignore`.

---

## 4. Gợi ý trả lời 12 câu hỏi khi bảo vệ sản phẩm (Mục 11)

1. **Trước bài kiểm tra, bạn đã từng xây dựng phần mềm quảng cáo hoặc tích hợp API quảng cáo chưa?**
   - Trả lời trung thực: Chưa từng làm trực tiếp hệ thống quảng cáo trả phí, nhưng đã tự nghiên cứu tài liệu Meta Marketing API v21.0 và Telegram Bot API để triển khai đúng luồng.
2. **Bước đầu tiên bạn làm khi gặp một bài toán hoàn toàn mới là gì?**
   - Phân tích đúng bản chất bài toán (phân biệt quảng cáo trả phí vs đăng bài tự động), xác định đối tượng người dùng (chủ cửa hàng 45 tuổi), chia nhỏ thành luồng B1–B8 và chọn kiến trúc Spring Boot + ReactJS.
3. **Bạn tự học kiến thức nào trong quá trình làm? Nguồn tài liệu nào hữu ích nhất?**
   - Tìm hiểu cấu trúc Campaign / AdSet / AdCreative của Meta Marketing API, đơn vị tiền tệ VNĐ trên Meta, và Telegram Bot API `sendMessage`.
4. **Bạn đã kế thừa mã nguồn, thư viện hoặc sản phẩm có sẵn nào? Vì sao chọn chúng?**
   - Dùng Spring Boot 3.4 (Java 21) để làm REST API ổn định, dễ mở rộng Adapter; ReactJS + Tailwind CSS + Lucide Icons để dựng giao diện 8 bước nhanh, trực quan.
5. **Khó khăn kỹ thuật lớn nhất là gì? Bạn xác định nguyên nhân và xử lý thế nào?**
   - Làm sao vừa chứng minh được khả năng tích hợp Meta Ads thật, vừa không làm phát sinh chi phí hoặc giả mạo trạng thái khi chưa có token. Cách xử lý: dùng `Adapter Pattern`, sinh payload chuẩn Meta v21.0 với `status: "PAUSED"` và phân biệt rõ nhãn `Mô phỏng` vs `Đã gửi nền tảng`.
6. **Hãy giải thích luồng gửi tin nhắn Telegram thật, cách xác thực và xử lý lỗi.**
   - ReactJS gửi yêu cầu tới Spring Boot (`POST /api/campaigns`). Spring Boot lưu chiến dịch, format tin nhắn đủ 5 thông tin bắt buộc (tên, nền tảng, ngân sách, thời gian, trạng thái), lấy `TELEGRAM_BOT_TOKEN` và `TELEGRAM_CHAT_ID` từ `.env` (chỉ ở backend) gọi `POST https://api.telegram.org/bot<TOKEN>/sendMessage`. Nếu lỗi mạng hoặc sai token, bắt exception, ghi vào `TelegramLogEntry` và hiển thị rõ lỗi trên UI.
7. **Bạn sẽ làm gì để thay bộ kết nối quảng cáo mô phỏng bằng API quảng cáo thật?**
   - Điền `META_ACCESS_TOKEN`, `META_AD_ACCOUNT_ID`, `META_PAGE_ID` vào `.env`, và trong `MetaAdsAdapter.submitCampaign()` gọi tuần tự 4 endpoint của Meta Graph API v21.0 (`/campaigns` -> `/adsets` -> `/adcreatives` -> `/ads`) với trạng thái khởi tạo `PAUSED`.
8. **Nếu thêm Zalo Ads, TikTok Ads và YouTube Ads, làm sao để không phải viết lại website?**
   - Nhờ `AdPlatformAdapter` interface ở Spring Boot Backend: mỗi nền tảng mới chỉ cần thêm 1 class implement `AdPlatformAdapter` và đăng ký vào `PlatformAdapterRegistry`. Toàn bộ ReactJS UI 8 bước, validation, phê duyệt và Telegram giữ nguyên.
9. **Nếu xây dựng lại để hoàn thành nhanh hơn, bạn sẽ thay đổi cách làm ở đâu?**
   - Dùng sẵn component library hoặc template form wizard ngay từ đầu để rút ngắn thời gian dựng UI, tập trung nhiều hơn vào kiểm thử tích hợp API.
10. **Làm thế nào để tránh vượt ngân sách hoặc tự chạy quảng cáo khi chưa phê duyệt?**
    - 3 lớp bảo vệ: (1) Checkbox xác nhận ở Bước 7 trên UI; (2) Ngưỡng kiểm soát `BUDGET_APPROVAL_THRESHOLD_VND` ở Backend tự chuyển sang `Chờ phê duyệt` và báo Telegram quản lý; (3) Payload gửi sang Meta luôn đặt `status: "PAUSED"`.
11. **Nếu BAHA giao một dự án khác bạn chưa biết gì, bạn sẽ tổ chức việc nghiên cứu và triển khai ra sao?**
    - Đọc kỹ yêu cầu & ràng buộc an toàn -> Khảo sát tài liệu/API chính thức -> Thiết kế kiến trúc tách lớp (UI / Service / Adapter) -> Làm bản chạy được end-to-end sớm nhất (MVP) -> Viết test & tài liệu minh bạch.
12. **Nếu đưa sản phẩm ra thị trường phục vụ nhiều doanh nghiệp, bạn sẽ ưu tiên ba hạng mục nào?**
    - (1) Chuyển lưu trữ từ file JSON sang PostgreSQL/MySQL kèm phân quyền người dùng (Multi-tenant); (2) Tích hợp OAuth 2.0 để từng chủ cửa hàng tự liên kết Fanpage/Tài khoản quảng cáo của họ; (3) Đồng bộ báo cáo hiệu quả thực tế (lượt nhắn tin, chi phí đã tiêu) từ API về hiển thị bằng ngôn ngữ đơn giản.
