# Architecture

## Kiểu kiến trúc

Ứng dụng Spring Boot dạng modular monolith, dùng MVC cho giao diện và domain/repository/service của SalesPoint cho catalog, inventory, account và order. Controller điều phối use case MVP; chưa có application service riêng.

```mermaid
flowchart LR
    Browser[Trình duyệt / Thymeleaf]
    Security[Spring Security 6\nUserAccount + Role]
    Controller[CatalogController\nMVC + use cases]
    Catalog[SalesPoint Catalog\nBook : Product]
    Inventory[SalesPoint Inventory\nUniqueInventory]
    Cart[SalesPoint Cart\nHTTP session]
    Order[SalesPoint OrderManagement]
    Customer[CustomerRepository\nCustomer ↔ UserAccount]
    DB[(H2 in-memory\nJPA / Hibernate)]
    Browser --> Security --> Controller
    Controller --> Catalog
    Controller --> Inventory
    Controller --> Cart --> Order
    Controller --> Customer
    Catalog --> DB
    Inventory --> DB
    Order --> DB
    Customer --> DB
```

## Thành phần chính

- `bookstore.BookStoreApplication`: bootstrap Spring Boot + `@EnableSalespoint`.
- `bookstore.SecurityConfiguration`: `SecurityFilterChain` kiểu Spring Security 6, form login và phân quyền BOSS/đơn hàng.
- `bookstore.catalog`: Book, BookCatalog, CatalogController.
- `bookstore.customer`: Customer và repository Spring Data.
- `BookDataInitializer`: seed tài khoản, sách và stock qua SalesPoint API.
- `templates/` và `static/css/`: giao diện Thymeleaf/CSS.
- `application.properties`: cổng 8080, H2 memory, Hibernate `ddl-auto=update`, H2 console.

## Luồng đặt hàng

1. Người dùng thêm Product vào SalesPoint Cart; lượng thêm được giới hạn theo stock hiện tại.
2. Checkout yêu cầu đăng nhập. Cart được chuyển thành SalesPoint Order gắn với UserAccountIdentifier.
3. `OrderManagement` lưu đơn, đánh dấu thanh toán demo và hoàn tất đơn.
4. Inventory listener của SalesPoint cập nhật stock theo các dòng đơn. Nếu hoàn tất thất bại vì stock, controller báo lỗi và không xóa giỏ.

## Bảo mật

- Trang catalog/chi tiết/cart xem được công khai.
- `/admin/**` yêu cầu role `BOSS`; phương thức thêm sách còn có `@PreAuthorize`.
- `/orders/**` yêu cầu xác thực; checkout có thêm `@PreAuthorize`.
- CSRF được bật theo mặc định; các form Thymeleaf POST dùng `th:action`.
- Tài khoản demo/mật khẩu seed chỉ dành cho trình diễn, không dùng môi trường thật.

## Môi trường

Maven, Java source 17 (có thể chạy JDK 21), Spring Boot 3.2.5, SalesPoint 9.0.1, Spring Security do Boot quản lý (6.2.x), Thymeleaf, H2.
