/**
 * The inspection lifecycle state shared by the park's inspectable objects.
 *
 * <p>{@link Ride} and {@link Toilet} both have to remember exactly the same two things: whether
 * an inspection is currently under way (so the object is closed) and what the most recent
 * inspection result was. Neither of them can inherit that behaviour from a common superclass -
 * a ride already extends {@link Attraction}, while a toilet is not an attraction at all - so the
 * state and the three transitions are composed instead of copied. That keeps the two
 * implementations from drifting apart and leaves the classes responsible for their own
 * type-specific printing and cycle rules.</p>
 *
 * <p>The helper logs every state change, because closing an object for an inspection and
 * reopening it afterwards are state changes the console must show. The messages are generic on
 * purpose: the object supplies its own label, so a ride and a toilet are described correctly
 * without this class knowing what kind of object it belongs to.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class InspectionState {

    /** Whether the owning object is currently closed because an inspection is under way. */
    private boolean closed;

    /** The most recent inspection result, or {@code null} before the first inspection. */
    private InspectionResult lastResult;

    /**
     * Creates the initial state: open, never inspected.
     */
    public InspectionState() {
        // The object starts open and has no inspection record yet.
    }

    /**
     * Tells whether the owning object is currently closed for an inspection.
     *
     * @return {@code true} while an inspection is under way
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Returns the most recent inspection result.
     *
     * @return the latest record, or {@code null} when the object was never inspected
     */
    public InspectionResult getLastResult() {
        return lastResult;
    }

    /**
     * Closes the owning object while an inspection begins.
     *
     * <p>If an inspection is already under way the state does not change and the method says so,
     * because closing an already closed object again would be misleading.</p>
     *
     * @param objectLabel   the readable label of the owning object, must not be blank
     * @param inspectorName the name of the staff member carrying out the inspection, must not be
     *                      blank
     * @throws IllegalArgumentException when a text argument is null or blank
     */
    public void begin(String objectLabel, String inspectorName) {
        String label = ParkValidation.requireText(objectLabel, "Inspection object label");
        String inspector = ParkValidation.requireText(inspectorName, "Inspector name");
        if (closed) {
            System.out.println("[inspection] " + label + " is already closed for an inspection; "
                    + "the existing inspection continues.");
            return;
        }
        closed = true;
        System.out.println("[inspection] " + label + " is CLOSED while " + inspector
                + " inspects it; it cannot be used until the inspection finishes.");
    }

    /**
     * Records the inspection result and reopens the owning object.
     *
     * @param objectLabel the readable label of the owning object, must not be blank
     * @param result      the completed inspection record, must not be null
     * @throws IllegalArgumentException when the label is blank or the result is null
     */
    public void complete(String objectLabel, InspectionResult result) {
        String label = ParkValidation.requireText(objectLabel, "Inspection object label");
        if (result == null) {
            throw new IllegalArgumentException("An inspection result is required.");
        }
        lastResult = result;
        closed = false;
        System.out.println("[inspection] " + label + " recorded the inspection result and is "
                + "REOPENED.");
    }

    /**
     * Builds the one-line status report used by the owning object.
     *
     * @param objectLabel the readable label of the owning object, must not be blank
     * @return for example {@code "Ride \"Rainbow Chaser\" (ID 101) status: OPEN | last inspection: none"}
     * @throws IllegalArgumentException when the label is null or blank
     */
    public String reportStatus(String objectLabel) {
        String label = ParkValidation.requireText(objectLabel, "Inspection object label");
        String state = closed ? "CLOSED for inspection" : "OPEN";
        String inspection = lastResult == null ? "none" : lastResult.getShortSummary();
        return label + " status: " + state + " | last inspection: " + inspection;
    }
}
