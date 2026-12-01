package bookstore.catalog;

import org.salespointframework.catalog.Catalog;

public interface BookCatalog extends Catalog<Book> {
    // Salespoint đã cung cấp sẵn findAll(), findByName(), findByCategory(), save(), delete()...
    // Bạn chưa cần viết thêm phương thức nào ở mức MVP.
}