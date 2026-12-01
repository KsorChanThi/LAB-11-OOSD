package bookstore.catalog;

import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

@Entity
public class Book extends Product {

    private String author;
    private String isbn;
    private String genre;

    // Constructor mặc định bắt buộc phải có cho JPA / Hibernate
    @SuppressWarnings("unused")
    private Book() {}

    public Book(String name, Money price, String author, String isbn, String genre) {
        // Gọi constructor của lớp cha Product (đã quản lý sẵn tên, giá tiền và thể loại)
        super(name, price);
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.addCategory(genre); // Thêm luôn thể loại vào bộ lọc Category có sẵn của Salespoint
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }
}