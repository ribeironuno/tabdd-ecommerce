package isep.taabd.ecommerce.customer.exceptions;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException() {
        super("AccountId does not match any customer");
    }
}
