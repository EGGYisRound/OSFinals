package scheduler.util;

/** Input parsing with clear messages. Never throws anything but {@link ValidationException}. */
public final class Validation {
    public static final int MAX_PROCESSES = 50;
    public static final int MAX_TIME_VALUE = 9999;
    public static final int MAX_PRIORITY = 999;

    private Validation() { }

    /** Parses a whole number in [min, max]; {@code label} names the field in messages. */
    public static int parseInt(String label, String text, int min, int max) throws ValidationException {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) throw new ValidationException(label + " is required (it cannot be empty).");
        if (!t.matches("[+-]?\\d+"))
            throw new ValidationException(label + " must be a whole number (got \"" + shorten(t) + "\").");
        long value;
        try {
            value = Long.parseLong(t.startsWith("+") ? t.substring(1) : t);
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " is out of range (allowed " + min + " to " + max + ").");
        }
        if (value < min || value > max)
            throw new ValidationException(label + " must be between " + min + " and " + max + " (got " + value + ").");
        return (int) value;
    }

    private static String shorten(String s) {
        return s.length() > 20 ? s.substring(0, 20) + "..." : s;
    }
}
