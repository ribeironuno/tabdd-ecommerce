package isep.tabdd.ecommerce.item.exceptions;

public class BillingLimitExceededException extends RuntimeException {
    public BillingLimitExceededException(String message) {
        super(message);
    }
}
