package exception;

/** Thrown when a customer ID already exists. */
public class DuplicateCustomerException extends Exception {
    public DuplicateCustomerException(String id) {
        super("Customer ID already exists: " + id);
    }
}
