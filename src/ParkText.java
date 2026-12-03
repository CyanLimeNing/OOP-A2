/**
 * Text-formatting helpers shared by the printable classes of the theme park model.
 *
 * <p>Three unrelated classes - {@link ParkPerson}, {@link Attraction} and {@link Toilet} -
 * all print their state as a heading followed by aligned {@code label : value} detail lines,
 * and each of them has to avoid leaving a trailing blank line when the object is printed with
 * {@code System.out.println}. Keeping that layout in one place means the look of the output
 * can only change in one place, and a new printable class gets the same formatting for free.</p>
 *
 * <p>This class is a pure utility: it is {@code final}, has a private constructor and only
 * static methods, so it is never instantiated.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class ParkText {

    /** Width of the left-hand label column used by {@link #detailLine(String, Object)}. */
    public static final int DETAIL_LABEL_WIDTH = 20;

    /**
     * Private constructor: a utility class must never be instantiated.
     */
    private ParkText() {
        // Utility class.
    }

    /**
     * Builds one alignment-consistent detail line.
     *
     * @param label the left-hand label of the line
     * @param value the value of the line, may be null (printed as {@code "null"})
     * @return the formatted line, indented and terminated with the platform line separator
     */
    public static String detailLine(String label, Object value) {
        return String.format("  %-" + DETAIL_LABEL_WIDTH + "s: %s%n", label, value);
    }

    /**
     * Removes one trailing platform line separator from a text, if it has one.
     *
     * <p>The detail lines each end with a line separator. Removing the final one means
     * printing an object with {@code System.out.println} does not leave an empty line after
     * it, which keeps the console report compact and readable.</p>
     *
     * @param text the text to trim, must not be null
     * @return the text without a trailing line separator
     */
    public static String trimTrailingLineSeparator(String text) {
        String separator = System.lineSeparator();
        if (text.endsWith(separator)) {
            return text.substring(0, text.length() - separator.length());
        }
        return text;
    }
}
