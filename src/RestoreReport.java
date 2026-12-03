/**
 * An immutable report describing the outcome of restoring a park from a backup file.
 *
 * <p>Part 7 of the assignment asks the restore operation to say clearly what happened: how
 * much of the park was rebuilt, how many lines had to be skipped, and a readable message
 * explaining the result. Returning those details through one small value object keeps
 * {@link ParkStorage} free of console-only reporting, lets the caller print or inspect the
 * outcome, and makes the demonstration able to compare a successful restore with a failed
 * one.</p>
 *
 * <p><strong>Why a value object.</strong> A restore has several outcomes - the file was
 * missing, the file could not be read, or the park was rebuilt (possibly with a few bad
 * lines skipped). Instead of a {@code boolean} plus several loose counters passed around,
 * they travel together in one object whose fields can never disagree with each other. The
 * two static factory methods express the two situations the storage layer can be in: a
 * restore that finished, {@link #success(String, int, int, int, int, int)}, and one that
 * failed, {@link #failure(String, String)}.</p>
 *
 * <p><strong>Immutability.</strong> Every field is {@code private final} and is validated in
 * the constructor, which is the only way to create the object. External code can therefore
 * read a report but can never put it into an impossible state such as a successful restore
 * with a negative number of restored attractions.</p>
 *
 * <p>Its {@link #toString()} deliberately prints the counts as an aligned, one-value-per-line
 * block, because the console is the only window into the running system and a restore report
 * is read there.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class RestoreReport {

    /** Width of the left-hand label column used by {@link #toString()}, in characters. */
    private static final int LABEL_WIDTH = 17;

    /** Message carried by a report created through {@link #success}. */
    public static final String SUCCESS_MESSAGE = "Backup restored successfully.";

    /** Platform line separator reused by every line of {@link #toString()}. */
    private static final String LINE_SEPARATOR = System.lineSeparator();

    /** Name of the backup file this report is about. */
    private final String fileName;

    /** Whether the restore completed successfully. */
    private final boolean succeeded;

    /** Human-readable message explaining the outcome. */
    private final String message;

    /** Number of attractions rebuilt from the backup. */
    private final int attractionsRestored;

    /** Number of operators reassigned to their attractions. */
    private final int operatorsRestored;

    /** Number of visitors placed back into waiting lines. */
    private final int queuedVisitorsRestored;

    /** Number of visits recorded back into service histories. */
    private final int historyVisitorsRestored;

    /** Number of file lines that were reported and skipped because they were malformed. */
    private final int linesSkipped;

    /**
     * Creates a restore report.
     *
     * <p>The constructor validates everything, so a report that exists is always internally
     * consistent: the texts are present after trimming and no count is negative. Callers
     * normally use {@link #success} or {@link #failure} instead of this constructor.</p>
     *
     * @param fileName               name of the backup file, must not be null or blank
     * @param succeeded              {@code true} when the restore completed
     * @param message                human-readable explanation of the outcome, must not be
     *                               null or blank
     * @param attractionsRestored    number of attractions rebuilt, must not be negative
     * @param operatorsRestored      number of operators restored, must not be negative
     * @param queuedVisitorsRestored number of waiting visitors restored, must not be
     *                               negative
     * @param historyVisitorsRestored number of history visits restored, must not be negative
     * @param linesSkipped           number of malformed lines skipped, must not be negative
     * @throws IllegalArgumentException when a text argument is null or blank, or when a count
     *                                  is negative
     */
    public RestoreReport(String fileName, boolean succeeded, String message,
            int attractionsRestored, int operatorsRestored, int queuedVisitorsRestored,
            int historyVisitorsRestored, int linesSkipped) {
        // Validate before storing, so the object can never exist in an invalid state.
        this.fileName = ParkValidation.requireText(fileName, "Backup file name");
        this.message = ParkValidation.requireText(message, "Restore message");
        this.succeeded = succeeded;
        this.attractionsRestored = requireCount(attractionsRestored, "Attractions restored");
        this.operatorsRestored = requireCount(operatorsRestored, "Operators restored");
        this.queuedVisitorsRestored = requireCount(queuedVisitorsRestored,
                "Queued visitors restored");
        this.historyVisitorsRestored = requireCount(historyVisitorsRestored,
                "History visitors restored");
        this.linesSkipped = requireCount(linesSkipped, "Skipped lines");
    }

    /**
     * Builds the report of a restore that finished successfully.
     *
     * <p>The message is a fixed sentence, so a successful restore always reports the same
     * wording; only the counts vary with what the file contained.</p>
     *
     * @param fileName                name of the backup file, must not be null or blank
     * @param attractionsRestored     number of attractions rebuilt, must not be negative
     * @param operatorsRestored       number of operators restored, must not be negative
     * @param queuedVisitorsRestored  number of waiting visitors restored, must not be
     *                                negative
     * @param historyVisitorsRestored number of history visits restored, must not be negative
     * @param linesSkipped            number of malformed lines skipped, must not be negative
     * @return the success report
     * @throws IllegalArgumentException when an argument is invalid
     */
    public static RestoreReport success(String fileName, int attractionsRestored,
            int operatorsRestored, int queuedVisitorsRestored, int historyVisitorsRestored,
            int linesSkipped) {
        return new RestoreReport(fileName, true, SUCCESS_MESSAGE, attractionsRestored,
                operatorsRestored, queuedVisitorsRestored, historyVisitorsRestored, linesSkipped);
    }

    /**
     * Builds the report of a restore that failed.
     *
     * <p>Every count is zero because nothing was restored: a failure report is produced
     * before any part of the park has been rebuilt, or reports only the records read so far
     * when the failure happens while reading. Callers that failed part-way pass their
     * partial counts through the full constructor; this convenience method is for the
     * common "the file is missing or cannot be opened" case.</p>
     *
     * @param fileName name of the backup file, must not be null or blank
     * @param message  human-readable explanation of the failure, must not be null or blank
     * @return the failure report
     * @throws IllegalArgumentException when an argument is invalid
     */
    public static RestoreReport failure(String fileName, String message) {
        return new RestoreReport(fileName, false, message, 0, 0, 0, 0, 0);
    }

    /**
     * Returns the name of the backup file this report is about.
     *
     * @return the backup file name
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Tells whether the restore completed successfully.
     *
     * @return {@code true} when the park was rebuilt from the backup
     */
    public boolean isSucceeded() {
        return succeeded;
    }

    /**
     * Returns the human-readable message explaining the outcome.
     *
     * @return the outcome message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns how many attractions were rebuilt from the backup.
     *
     * @return the number of restored attractions
     */
    public int getAttractionsRestored() {
        return attractionsRestored;
    }

    /**
     * Returns how many operators were reassigned to their attractions.
     *
     * @return the number of restored operators
     */
    public int getOperatorsRestored() {
        return operatorsRestored;
    }

    /**
     * Returns how many visitors were placed back into waiting lines.
     *
     * @return the number of restored waiting visitors
     */
    public int getQueuedVisitorsRestored() {
        return queuedVisitorsRestored;
    }

    /**
     * Returns how many visits were recorded back into service histories.
     *
     * @return the number of restored history visits
     */
    public int getHistoryVisitorsRestored() {
        return historyVisitorsRestored;
    }

    /**
     * Returns how many malformed lines were reported and skipped.
     *
     * @return the number of skipped lines
     */
    public int getLinesSkipped() {
        return linesSkipped;
    }

    /**
     * Returns the report as an aligned, one-value-per-line block suitable for the console.
     *
     * <p>The last line carries no trailing separator, so printing the report with
     * {@code System.out.println(report)} produces exactly the expected block without an
     * extra blank line after it.</p>
     *
     * @return a multi-line description of this restore report
     */
    @Override
    public String toString() {
        // The separator is added between the lines, never after the last one, so the report is
        // exactly the block below and printing it adds no extra blank line.
        String report = "Restore report for \"" + fileName + "\":" + LINE_SEPARATOR;
        // The result line spells the outcome out in words; the boolean getter stays available
        // for code that needs to branch on it.
        report = report + detailLine("result", succeeded ? "SUCCESS" : "FAILURE") + LINE_SEPARATOR;
        report = report + detailLine("attractions", Integer.toString(attractionsRestored))
                + LINE_SEPARATOR;
        report = report + detailLine("operators", Integer.toString(operatorsRestored))
                + LINE_SEPARATOR;
        report = report + detailLine("waiting visitors", Integer.toString(queuedVisitorsRestored))
                + LINE_SEPARATOR;
        report = report + detailLine("history visits",
                Integer.toString(historyVisitorsRestored)) + LINE_SEPARATOR;
        report = report + detailLine("skipped lines", Integer.toString(linesSkipped))
                + LINE_SEPARATOR;
        report = report + detailLine("message", message);
        return report;
    }

    /**
     * Builds one aligned line of the printed report.
     *
     * <p>The label is padded on the right by hand rather than with a formatter, because the
     * unit's covered material uses plain {@link String} concatenation. A label that is longer
     * than {@link #LABEL_WIDTH} is left untouched, so an unexpected label widens the line
     * instead of being cut off.</p>
     *
     * @param label the left-hand label of the line
     * @param value the value of the line, never null at the call sites
     * @return the padded line, without a line terminator
     */
    private static String detailLine(String label, String value) {
        return "  " + padRight(label, LABEL_WIDTH) + ": " + value;
    }

    /**
     * Pads a text on the right with spaces until it reaches the requested width.
     *
     * @param text  the text to pad, must not be null
     * @param width the minimum width of the result
     * @return the padded text, or the original text when it is already at least that wide
     */
    private static String padRight(String text, int width) {
        String padded = text;
        while (padded.length() < width) {
            padded = padded + " ";
        }
        return padded;
    }

    /**
     * Validates that a restored record count is not negative.
     *
     * @param value     the count to validate
     * @param fieldName the name of the field, used in the error message
     * @return the validated count
     * @throws IllegalArgumentException when the count is negative
     */
    private static int requireCount(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative, but was: "
                    + value + ".");
        }
        return value;
    }
}
