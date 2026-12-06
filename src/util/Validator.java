package util;

import exception.InvalidDateRangeException;
import java.time.LocalDate;
//Shahina - input validation helpers
public class Validator {
    private Validator() { }

    //throws if the text is null or only spaces
    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }

    public static void validateEmail(String email) {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
    }

    public static void validatePhone(String phone) {
        // optional +, then 7-15 digits
        if (phone == null || !phone.matches("^\\+?\\d{7,15}$")) {
            throw new IllegalArgumentException("Phone must contain 7-15 digits (optional leading +).");
        }
    }

    //Check-out must be strictly after check-in
    public static void validateDateRange(LocalDate checkIn, LocalDate checkOut) throws InvalidDateRangeException {
        if (checkIn == null || checkOut == null) {
            throw new InvalidDateRangeException("Both dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidDateRangeException("Check-out must be after check-in.");
        }
    }
}
