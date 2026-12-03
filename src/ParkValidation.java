/**
 * Validation helpers shared by the classes of the theme park model.
 *
 * <p>Several unrelated classes have to enforce the same rules: identifiers are numeric
 * only, names and labels must not be blank, and a few numeric values have a sensible
 * range. Writing those checks once in a utility class keeps every class consistent and
 * means a rule can be fixed in one place instead of five.</p>
 *
 * <p>This class is a pure utility: it is {@code final}, has a private constructor and
 * only static methods, so it is never instantiated.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class ParkValidation {

    /**
     * Private constructor: a utility class must never be instantiated.
     */
    private ParkValidation() {
        // Utility class.
    }

    /**
     * Validates that a mandatory piece of text is present and returns it trimmed.
     *
     * <p>Trimming is important: a caller who passes {@code "  "} would otherwise create
     * an object whose name looks blank on the console.</p>
     *
     * @param value     the value to validate, may be null
     * @param fieldName the name of the field, used in the error message
     * @return the trimmed, non-blank value
     * @throws IllegalArgumentException when the value is null or blank
     */
    public static String requireText(String value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null.");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return trimmed;
    }

    /**
     * Validates that an identifier consists of digits only and returns it trimmed.
     *
     * <p>The check is a simple character loop rather than a regular expression, which
     * keeps the class inside the language basics covered by the unit. Only the ASCII digits
     * {@code 0} to {@code 9} are accepted: {@link Character#isDigit(char)} would also accept
     * other Unicode digit characters, which would print inconsistently on the console and
     * could not be compared with the digits used everywhere else. A numeric identifier is
     * required by the assignment, so an identifier such as {@code "V-2001"} must be rejected
     * when the object is created.</p>
     *
     * @param value     the identifier to validate, may be null
     * @param fieldName the name of the field, used in the error message
     * @return the trimmed identifier
     * @throws IllegalArgumentException when the identifier is missing or contains a
     *                                  character that is not an ASCII digit
     */
    public static String requireNumericId(String value, String fieldName) {
        String trimmed = requireText(value, fieldName);
        for (int index = 0; index < trimmed.length(); index++) {
            char character = trimmed.charAt(index);
            if (character < '0' || character > '9') {
                throw new IllegalArgumentException(fieldName
                        + " must contain digits only, but was: \"" + trimmed + "\".");
            }
        }
        return trimmed;
    }

    /**
     * Validates that an integer lies inside an inclusive range.
     *
     * @param value     the value to validate
     * @param minimum   the smallest allowed value, inclusive
     * @param maximum   the largest allowed value, inclusive
     * @param fieldName the name of the field, used in the error message
     * @return the validated value
     * @throws IllegalArgumentException when the value is outside the range
     */
    public static int requireRange(int value, int minimum, int maximum, String fieldName) {
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(fieldName + " must be between " + minimum
                    + " and " + maximum + ", but was: " + value + ".");
        }
        return value;
    }
}
