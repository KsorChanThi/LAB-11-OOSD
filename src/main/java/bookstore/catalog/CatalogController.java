package bookstore.catalog;

import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@SessionAttributes("cart")
public class CatalogController {

    private final BookCatalog bookCatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final OrderManagement<Order> orderManagement;

    public CatalogController(BookCatalog bookCatalog, UniqueInventory<UniqueInventoryItem> inventory,
                             OrderManagement<Order> orderManagement) {
        this.bookCatalog = bookCatalog;
        this.inventory = inventory;
        this.orderManagement = orderManagement;
    }

    @ModelAttribute("cart")
    public Cart initializeCart() {
        return new Cart();
    }

    @GetMapping("/books/{id}")
    public String bookDetails(@PathVariable String id, Model model) {
        Book book = findBook(id);
        model.addAttribute("book", book);
        model.addAttribute("stock", inventory.findByProduct(book)
                .map(UniqueInventoryItem::getQuantity).orElse(Quantity.of(0)));
        return "book-details";
    }

    @GetMapping("/cart")
    public String cart(@ModelAttribute("cart") Cart cart, Model model) {
        model.addAttribute("cart", cart);
        model.addAttribute("items", cart.toList());
        return "cart";
    }

    @PostMapping("/cart/items")
    public String addToCart(@RequestParam String bookId, @ModelAttribute("cart") Cart cart,
                            RedirectAttributes redirectAttributes) {
        Book book = findBook(bookId);
        Quantity stock = inventory.findByProduct(book)
                .map(UniqueInventoryItem::getQuantity).orElse(Quantity.of(0));
        Quantity inCart = cart.getQuantity(book);
        if (stock.isZeroOrNegative() || !inCart.isLessThan(stock)) {
            redirectAttributes.addFlashAttribute("message", "Sách hiện đã hết hàng hoặc đã đủ số lượng trong giỏ.");
            return "redirect:/catalog";
        }
        cart.addOrUpdateItem(book, 1);
        redirectAttributes.addFlashAttribute("message", "Đã thêm sách vào giỏ hàng.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/items/remove")
    public String removeFromCart(@RequestParam String itemId, @ModelAttribute("cart") Cart cart) {
        cart.removeItem(itemId);
        return "redirect:/cart";
    }

    @PostMapping("/orders/checkout")
    @PreAuthorize("isAuthenticated()")
    public String checkout(@ModelAttribute("cart") Cart cart,
                           @org.salespointframework.useraccount.web.LoggedIn UserAccount user,
                           RedirectAttributes redirectAttributes) {
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Giỏ hàng đang trống.");
            return "redirect:/cart";
        }

        Order order = new Order(user.getId(), Cash.CASH);
        cart.addItemsTo(order);
        // SalesPoint totals the order lines and charge lines separately; keep both totals in the book currency.
        order.addChargeLine(Money.of(0, "VND"), "BookStore VND order");
        try {
            orderManagement.payOrder(order);
            orderManagement.completeOrder(order);
            cart.clear();
            redirectAttributes.addFlashAttribute("message", "Đặt hàng thành công. Mã đơn: " + order.getId());
        } catch (OrderCompletionFailure failure) {
            redirectAttributes.addFlashAttribute("message", "Không thể hoàn tất đơn hàng do tồn kho không đủ.");
        }
        return "redirect:/catalog";
    }

    // 1. Trang chủ hiển thị danh mục sách & tìm kiếm
    @GetMapping({"/", "/catalog"})
    public String catalog(@RequestParam(required = false) String keyword, Model model) {
        List<Book> books;
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.toLowerCase();
            books = bookCatalog.findAll().stream()
                    .filter(b -> b.getName().toLowerCase().contains(kw)
                            || b.getAuthor().toLowerCase().contains(kw)
                            || b.getGenre().toLowerCase().contains(kw))
                    .toList();
        } else {
            books = bookCatalog.findAll().toList();
        }

        // Lấy số lượng tồn kho tương ứng cho từng cuốn sách
        Map<Book, Quantity> stockMap = new HashMap<>();
        for (Book book : books) {
            Quantity qty = inventory.findByProduct(book)
                    .map(UniqueInventoryItem::getQuantity)
                    .orElse(Quantity.of(0));
            stockMap.put(book, qty);
        }

        model.addAttribute("books", books);
        model.addAttribute("stockMap", stockMap);
        model.addAttribute("keyword", keyword);
        return "catalog";
    }

    // 2. Thêm sách mới + nhập kho (Chỉ dành cho Admin / BOSS)
    @PostMapping("/admin/books/add")
    @PreAuthorize("hasRole('BOSS')")
    public String addBook(@RequestParam String name,
                          @RequestParam String author,
                          @RequestParam String isbn,
                          @RequestParam String genre,
                          @RequestParam double price,
                          @RequestParam int quantity,
                          RedirectAttributes redirectAttributes) {

        if (name.isBlank() || author.isBlank() || isbn.isBlank() || genre.isBlank() || price < 0 || quantity < 0) {
            redirectAttributes.addFlashAttribute("message", "Vui lòng nhập thông tin hợp lệ; giá và số lượng không được âm.");
            return "redirect:/catalog";
        }

        Book newBook = new Book(name, Money.of(price, "VND"), author, isbn, genre);
        Book savedBook = bookCatalog.save(newBook);
        inventory.save(new UniqueInventoryItem(savedBook, Quantity.of(quantity)));

        redirectAttributes.addFlashAttribute("message", "Đã thêm sách và cập nhật tồn kho.");
        return "redirect:/catalog";
    }

    private Book findBook(String id) {
        return bookCatalog.findAll().stream()
                .filter(book -> book.getId().toString().equals(id))
                .findFirst()
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Không tìm thấy sách"));
    }
}
