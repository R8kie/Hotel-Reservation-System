package util;

import exception.InvalidDateRangeException;
import java.time.LocalDate;
//Shahina - input validation helpers
public class Validator {
    private static final String MAX_PRICE_ERROR =
            "Enter 0 for any price, or a non-negative amount with up to two decimal places (for example, 120.50).";

    private Validator() { }

    public static double parseMaxPrice(String input) {
        String amount = input == null ? "" : input.strip();
        if (!amount.matches("[0-9]+(?:[.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException(MAX_PRICE_ERROR);
        }

        double price = Double.parseDouble(amount.replace(',', '.'));
        validateMaxPrice(price);
        return price;
    }

    public static void validateMaxPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(MAX_PRICE_ERROR);
        }
    }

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
