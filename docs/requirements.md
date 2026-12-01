# Tài liệu yêu cầu vắn tắt

## Mục tiêu

Xây dựng MVP BookStore để khách có thể tra cứu sách và tạo đơn mua; quản trị viên cập nhật catalog và tồn kho. Ứng dụng phải sử dụng SalesPoint Framework cho các mô hình bán hàng phù hợp.

## Tác nhân

- **Khách chưa đăng nhập:** xem danh mục, tìm kiếm và xem chi tiết sách.
- **Khách hàng đã đăng nhập:** thêm/bỏ sách khỏi giỏ và đặt hàng.
- **Quản trị viên (BOSS):** nhập sách mới và số lượng tồn kho.

## Yêu cầu chức năng

1. Hiển thị sách gồm tên, tác giả, ISBN, thể loại, giá và tồn kho.
2. Tìm theo tên, tác giả hoặc thể loại.
3. Quản trị thêm sách và số lượng ban đầu.
4. Duy trì giỏ hàng trong phiên; cho phép bỏ dòng hàng.
5. Khi khách đặt hàng, tạo SalesPoint Order, xác nhận thanh toán demo và hoàn tất đơn để SalesPoint cập nhật tồn kho.
6. Yêu cầu đăng nhập cho checkout; chỉ role BOSS được gọi thao tác quản trị.

## Phạm vi/giả định MVP

- H2 in-memory và sách/tài khoản mẫu phục vụ trình diễn; dữ liệu mất khi ứng dụng dừng.
- Thanh toán chỉ là xác nhận demo qua SalesPoint, không kết nối cổng thanh toán hoặc giao hàng.
- Chưa có đăng ký tài khoản, quản lý lịch sử đơn hàng, sửa/xóa sách, ảnh bìa hay báo cáo.
- Giá dùng VND; ISBN được lưu như thuộc tính sách, chưa kiểm tra checksum hoặc tính duy nhất.

## Tài khoản demo

Tài khoản `boss` (BOSS) và `customer` (CUSTOMER) được tạo bởi `BookDataInitializer` khi khởi chạy. Mật khẩu demo được khai báo tại lớp initializer, không đưa vào tài liệu nộp và không dùng cho môi trường thật.
