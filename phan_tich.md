# Phần 1 - Phân tích logic: Tối ưu hóa Refresh Token đa thiết bị

## 1. Hạn chế của hệ thống cũ
Trong cơ chế truyền thống, hệ thống chỉ lưu một chuỗi Token và UserId. Khi người dùng gọi API `/logout` từ ứng dụng di động, server chỉ xóa ngẫu nhiên một token hoặc xóa phiên gần nhất.
* **Rủi ro:** Nếu người dùng đang duy trì đăng nhập trên cả Điện thoại và Laptop cá nhân, việc đăng xuất trên Điện thoại không làm ảnh hưởng đến token trên Laptop. Nếu chiếc Laptop đó bị đánh cắp, kẻ gian vẫn có thể dùng Refresh Token còn sót lại để liên tục lấy Access Token mới, vượt qua mọi lớp bảo mật.

## 2. Giải pháp cải tiến bằng Device ID
Bằng cách thêm trường `deviceId` vào Entity `RefreshToken`, hệ thống đã thiết lập được một "bản đồ định danh" 1-1 giữa Thiết bị và Token.
* **Xử lý đăng xuất đơn lẻ:** Endpoint `/api/auth/logout` sẽ nhận vào `deviceId` để thực hiện câu lệnh xóa chính xác (`deleteByUser_IdAndDeviceId`). Điều này đảm bảo khi người dùng chủ động thoát trên điện thoại, phiên làm việc trên Laptop vẫn an toàn và không bị gián đoạn.
* **Xử lý khóa khẩn cấp:** Cung cấp endpoint `/api/auth/logoutAllDevices`. Nếu người dùng bị mất thiết bị, họ có thể dùng một máy khác để gọi lệnh khóa này. Hệ thống sẽ sử dụng annotation `@Transactional` để quét sạch toàn bộ Refresh Token thuộc về `userId` đó (`deleteByUser_Id`), ép buộc tất cả các máy phải đăng nhập lại từ đầu bằng mật khẩu.

## 3. Cơ chế tự động dọn dẹp (Auto-Cleanup)
Để tránh phình to cơ sở dữ liệu với hàng triệu Refresh Token rác đã hết hạn, hệ thống cần một hàm dọn dẹp ngầm.
* **Thiết kế:** Hàm `cleanupExpiredTokens()` sử dụng `@Transactional` và gọi câu lệnh `deleteByExpiryDateBefore(Instant.now())`.
* **Vận hành:** Hàm này có thể được gắn annotation `@Scheduled(cron = "0 0 0 * * ?")` để tự động chạy ngầm dưới background vào lúc nửa đêm mỗi ngày, dọn sạch tài nguyên hệ thống một cách tối ưu.