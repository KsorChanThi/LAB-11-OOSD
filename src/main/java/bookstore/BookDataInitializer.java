package bookstore;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;
import bookstore.customer.Customer;
import bookstore.customer.CustomerRepository;
import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BookDataInitializer implements DataInitializer {

    private final BookCatalog bookCatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final UserAccountManagement userAccountManagement;
    private final CustomerRepository customerRepository;

    public BookDataInitializer(BookCatalog bookCatalog,
                               UniqueInventory<UniqueInventoryItem> inventory,
                               UserAccountManagement userAccountManagement,
                               CustomerRepository customerRepository) {
        this.bookCatalog = bookCatalog;
        this.inventory = inventory;
        this.userAccountManagement = userAccountManagement;
        this.customerRepository = customerRepository;
    }

    @Override
    public void initialize() {
        // 1. Tạo tài khoản mẫu nếu chưa tồn tại
        if (userAccountManagement.findByUsername("boss").isEmpty()) {
            // Tài khoản Quản trị viên (Admin): username = boss, password = 123
            userAccountManagement.create("boss", UnencryptedPassword.of("123"), Role.of("BOSS"));

            // Tài khoản Khách hàng (Customer): username = customer, password = 123
            var customerAccount = userAccountManagement.create(
                    "customer", UnencryptedPassword.of("123"), Role.of("CUSTOMER"));
            customerRepository.save(new Customer(customerAccount, "123 Đường Nguyễn Huệ, TP.HCM"));
        }

        // 2. Tạo danh sách sách mẫu và nhập số lượng tồn kho
        if (bookCatalog.findAll().isEmpty()) {
            List<Book> sampleBooks = List.of(
                    new Book("Clean Code", Money.of(250000, "VND"), "Robert C. Martin", "978-0132350884", "Công nghệ thông tin"),
                    new Book("Design Patterns", Money.of(320000, "VND"), "Erich Gamma", "978-0201633610", "Công nghệ thông tin"),
                    new Book("Nhà Giả Kim", Money.of(85000, "VND"), "Paulo Coelho", "978-0062315007", "Văn học"),
                    new Book("Đắc Nhân Tâm", Money.of(95000, "VND"), "Dale Carnegie", "978-0671027032", "Kỹ năng sống"),
                    new Book("Lập Trình Java Cơ Bản", Money.of(150000, "VND"), "Herbert Schildt", "978-1260440232", "Công nghệ thông tin")
            );

            for (Book book : sampleBooks) {
                Book savedBook = bookCatalog.save(book);
                // Nhập mỗi đầu sách 10 cuốn vào kho UniqueInventory
                inventory.save(new UniqueInventoryItem(savedBook, Quantity.of(10)));
            }
        }
    }
}