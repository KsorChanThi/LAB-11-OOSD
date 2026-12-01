# BookStore MVP

Ứng dụng web bán sách dùng Java 17, Spring Boot 3.2.5, SalesPoint Framework 9.0.1, Spring Security, Thymeleaf và H2.

## Chạy ứng dụng

Yêu cầu JDK 17 trở lên và Maven. Trong thư mục dự án:

```bash
mvn spring-boot:run
```

Mở <http://localhost:8080/>. Cơ sở dữ liệu H2 dùng bộ nhớ, dữ liệu mẫu được khởi tạo lại sau mỗi lần khởi động.

Tài khoản demo:

| Vai trò | Tên đăng nhập |
|---|---|
| Quản trị (BOSS) | `boss` |
| Khách hàng (CUSTOMER) | `customer` |

Tài khoản mẫu được tạo bởi `BookDataInitializer`. Mật khẩu demo được khai báo trong mã nguồn lớp này; không dùng các credential mẫu cho môi trường thật.

Đăng nhập qua nút **Đăng nhập** của Spring Security. Sau đăng nhập, quản trị viên có thể nhập sách ở cuối trang danh mục. Khách hàng thêm sách vào giỏ và đặt hàng; đơn hàng được ghi bằng SalesPoint Order, thanh toán demo được xác nhận bằng API SalesPoint và tồn kho được trừ khi hoàn tất.

## Tính năng MVP

- Danh mục, tìm kiếm theo tên/tác giả/thể loại, chi tiết sách và tồn kho.
- Quản trị thêm sách và số lượng nhập kho.
- Giỏ hàng theo phiên đăng nhập/phiên web và đặt hàng.
- Đăng nhập, đăng xuất; endpoint quản trị được giới hạn cho role `BOSS`.
- H2 Console: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:bookstoredb`, user `sa`, mật khẩu trống).

Xem tài liệu bài tập trong [`docs/`](docs/).

## Ảnh giao diện

![Trang danh mục BookStore](docs/screenshots/catalog.png)

### Toàn bộ ảnh chụp màn hình

- [catalog.png](docs/screenshots/catalog.png)
- [Screenshot 2026-12-01 224521.png](<docs/screenshots/Screenshot 2026-12-01 224521.png>)
- [Screenshot 2026-12-01 224532.png](<docs/screenshots/Screenshot 2026-12-01 224532.png>)
- [Screenshot 2026-12-01 224543.png](<docs/screenshots/Screenshot 2026-12-01 224543.png>)
- [Screenshot 2026-12-01 224558.png](<docs/screenshots/Screenshot 2026-12-01 224558.png>)
- [Screenshot 2026-12-01 224610.png](<docs/screenshots/Screenshot 2026-12-01 224610.png>)
- [Screenshot 2026-12-01 224753.png](<docs/screenshots/Screenshot 2026-12-01 224753.png>)
- [Screenshot 2026-12-01 225013.png](<docs/screenshots/Screenshot 2026-12-01 225013.png>)
- [Screenshot 2026-12-01 225542.png](<docs/screenshots/Screenshot 2026-12-01 225542.png>)
