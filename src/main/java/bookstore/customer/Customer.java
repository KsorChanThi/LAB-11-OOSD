package bookstore.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import org.salespointframework.useraccount.UserAccount;

@Entity
public class Customer {

    @Id
    @GeneratedValue
    private Long id;

    private String address;

    // Liên kết 1-1 với tài khoản đăng nhập của Salespoint
    @OneToOne
    private UserAccount userAccount;

    @SuppressWarnings("unused")
    private Customer() {}

    public Customer(UserAccount userAccount, String address) {
        this.userAccount = userAccount;
        this.address = address;
    }

    public Long getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }
}