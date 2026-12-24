/**
 * Allowed stock movement directions in the warehouse input data.
 */
public enum Direction {
    IN,
    OUT;

    public static Direction fromText(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Direction must not be blank");
        }

        String normalized = value.trim().toUpperCase();
        if (normalized.equals("IN")) {
            return IN;
        }
        if (normalized.equals("OUT")) {
            return OUT;
        }

        throw new IllegalArgumentException(
            "Invalid direction '" + value.trim() + "'. Expected 'in' or 'out'"
        );
    }
}
