package exception;

/** Thrown when a customer ID does not exist. */
public class CustomerNotFoundException extends Exception {
    public CustomerNotFoundException(String id) {
        super("Customer not found: " + id);
    }
}
