package exception;
/** Shahina
thrown when dates are missing, in the past, or check-out is not after check-in. */
public class InvalidDateRangeException extends Exception {
    public InvalidDateRangeException(String message) { 
    super(message); }
}
