package vn.rikkei.cinemabox.customer;

public class CustomerAlreadyExistsException extends RuntimeException {

    public CustomerAlreadyExistsException(String email) {
        super("Email đã được sử dụng: " + email);
    }
}
