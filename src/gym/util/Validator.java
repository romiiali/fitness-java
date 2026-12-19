package gym.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Input checks shared by the services. Throws IllegalArgumentException with a message the UI can show. */
public final class Validator {
    private Validator() { }

    public static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    public static String email(String value) {
        String v = required(value, "Email");
        if (!v.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new IllegalArgumentException("Email is not valid.");
        return v;
    }

    public static String phone(String value) {
        String v = required(value, "Phone");
        if (!v.matches("\\+?[0-9 ]{7,15}")) throw new IllegalArgumentException("Phone must be 7-15 digits.");
        return v;
    }

    /** Parses yyyy-MM-dd. */
    public static LocalDate date(String value, String field) {
        try {
            return LocalDate.parse(required(value, field));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(field + " must be in the format yyyy-MM-dd.");
        }
    }

    public static LocalDate pastDate(String value, String field) {
        LocalDate d = date(value, field);
        if (d.isAfter(LocalDate.now())) throw new IllegalArgumentException(field + " cannot be in the future.");
        return d;
    }

    public static int positiveInt(String value, String field) {
        try {
            int n = Integer.parseInt(required(value, field));
            if (n <= 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a positive whole number.");
        }
    }

    public static int nonNegativeInt(String value, String field) {
        try {
            int n = Integer.parseInt(required(value, field));
            if (n < 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be 0 or more.");
        }
    }

    public static double nonNegativeDouble(String value, String field) {
        try {
            double n = Double.parseDouble(required(value, field));
            if (n < 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a number of 0 or more.");
        }
    }
}
