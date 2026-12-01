# Domain model

```mermaid
classDiagram
    class Product_SalesPoint {
        <<SalesPoint>>
        ProductIdentifier id
        String name
        MonetaryAmount price
        categories
    }
    class Book {
        String author
        String isbn
        String genre
    }
    class UniqueInventoryItem_SalesPoint {
        <<SalesPoint>>
        Quantity quantity
    }
    class UserAccount_SalesPoint {
        <<SalesPoint>>
        UserAccountIdentifier id
        String username
        roles
    }
    class Customer {
        Long id
        String address
    }
    class Cart_SalesPoint {
        <<session scoped>>
    }
    class Order_SalesPoint {
        <<SalesPoint>>
        OrderIdentifier id
        OrderStatus status
        Date dateCreated
    }
    class OrderLine_SalesPoint {
        <<SalesPoint>>
        Quantity quantity
    }
    Product_SalesPoint <|-- Book
    Book "1" --> "1" UniqueInventoryItem_SalesPoint : stock
    Customer "0..1" --> "1" UserAccount_SalesPoint : account
    Cart_SalesPoint "1" o-- "0..*" Product_SalesPoint : cart items
    Order_SalesPoint "1" o-- "1..*" OrderLine_SalesPoint
    OrderLine_SalesPoint "*" --> "1" Product_SalesPoint : product
    Order_SalesPoint "*" --> "1" UserAccount_SalesPoint : placed by
```

`Book` là entity ứng dụng mở rộng SalesPoint `Product`. `BookCatalog` là repository SalesPoint `Catalog<Book>`. Tồn kho không có entity tự viết: dùng `UniqueInventory<UniqueInventoryItem>` (một mặt hàng tồn kho trên mỗi Product). `Customer` bổ sung địa chỉ và liên kết 1-1 với `UserAccount`.

Đặt hàng sử dụng SalesPoint `Cart`, `Order`, `OrderLine` và `OrderManagement`; không tạo các lớp Order riêng cho ứng dụng. Cart giữ trạng thái theo phiên; Order và các dòng hàng được SalesPoint persist.
