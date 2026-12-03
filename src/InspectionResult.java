/**
 * The outcome of one inspection of an {@link Inspectable} object.
 *
 * <p>An inspection produces a small, immutable record: who inspected the object, which
 * object was inspected, whether the object passed, and a short note explaining the result.
 * The object that was inspected keeps its latest record, and the {@link Staff} member who
 * carried out the inspection keeps every record it produced, so both sides of the
 * inspection can be reported.</p>
 *
 * <p>The class is immutable: all fields are {@code private final} and are validated in the
 * constructor, so a record cannot be changed after it has been created.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class InspectionResult {

    /** Name of the staff member who carried out the inspection. */
    private final String inspectorName;

    /** Description of the object that was inspected. */
    private final String targetLabel;

    /** Whether the inspected object passed the inspection. */
    private final boolean passed;

    /** Short human-readable note explaining the result. */
    private final String notes;

    /**
     * Creates an inspection record.
     *
     * @param inspectorName the name of the inspecting staff member, must not be blank
     * @param targetLabel   a description of the inspected object, must not be blank
     * @param passed        {@code true} when the object passed the inspection
     * @param notes         a short note explaining the result, must not be blank
     * @throws IllegalArgumentException when a text argument is null or blank
     */
    public InspectionResult(String inspectorName, String targetLabel, boolean passed, String notes) {
        this.inspectorName = requireText(inspectorName, "Inspector name");
        this.targetLabel = requireText(targetLabel, "Inspection target");
        this.passed = passed;
        this.notes = requireText(notes, "Inspection notes");
    }

    /**
     * Returns the name of the staff member who carried out the inspection.
     *
     * @return the inspector's name
     */
    public String getInspectorName() {
        return inspectorName;
    }

    /**
     * Returns the description of the object that was inspected.
     *
     * @return the inspected object's label
     */
    public String getTargetLabel() {
        return targetLabel;
    }

    /**
     * Tells whether the inspected object passed.
     *
     * @return {@code true} when the object passed the inspection
     */
    public boolean isPassed() {
        return passed;
    }

    /**
     * Returns the note explaining the result.
     *
     * @return the inspection note
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns the result as a short one-line summary, used by the objects that keep their
     * latest inspection record.
     *
     * @return for example {@code "PASSED - restraints checked"}
     */
    public String getShortSummary() {
        return (passed ? "PASSED" : "FAILED") + " - " + notes;
    }

    /**
     * Returns a complete description of this inspection record.
     *
     * @return a readable one-line description of the inspection
     */
    @Override
    public String toString() {
        return "Inspection of " + targetLabel + " by " + inspectorName + " => " + getShortSummary();
    }

    /**
     * Validates and trims a mandatory piece of text of this class.
     *
     * @param value     the value to validate, may be null
     * @param fieldName the field name used in the error message
     * @return the trimmed, non-blank value
     * @throws IllegalArgumentException when the value is null or blank
     */
    private static String requireText(String value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null.");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return trimmed;
    }
}
