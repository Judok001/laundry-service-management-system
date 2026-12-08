package exception;

/** Thrown when user input is empty or in a wrong format. */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
