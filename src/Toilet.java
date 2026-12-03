/**
 * A toilet: a park facility that can be inspected but is not an attraction.
 *
 * <p>A toilet demonstrates why the inspection contract has to be an interface. It shares
 * no ancestor with {@link Attraction} and has no waiting line, service history, operator or
 * cycle; all it has in common with a {@link Ride} is that staff must be able to inspect it.
 * Implementing {@link Inspectable} makes exactly that common behaviour available, so
 * {@code staff.performInspection(toilet)} and {@code staff.performInspection(ride)} use the
 * same method.</p>
 *
 * <p>Like a ride, a toilet is closed while an inspection is in progress and reopened when
 * the inspection finishes. Its status report says which state it is in.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class Toilet implements Inspectable {

    /** Smallest accepted number of cubicles. */
    public static final int MIN_CUBICLES = 1;

    /** Largest accepted number of cubicles. */
    public static final int MAX_CUBICLES = 40;

    /** Cubic count used when a caller does not supply one. */
    private static final int DEFAULT_CUBICLES = 4;

    /** Numeric-only identifier of this toilet. */
    private final String id;

    /** Where in the park this toilet is, for example {@code "Main Plaza Restroom"}. */
    private final String location;

    /** Number of cubicles this toilet has. */
    private final int cubicles;

    /** The inspection lifecycle state of this toilet: closed flag and latest result. */
    private final InspectionState inspectionState = new InspectionState();

    /**
     * Convenience constructor for a toilet with the default number of cubicles.
     *
     * @param id       numeric-only identifier, must not be null or blank
     * @param location where the toilet is, must not be null or blank
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Toilet(String id, String location) {
        this(id, location, DEFAULT_CUBICLES);
    }

    /**
     * Full constructor.
     *
     * @param id       numeric-only identifier, must not be null or blank
     * @param location where the toilet is, must not be null or blank
     * @param cubicles number of cubicles
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Toilet(String id, String location, int cubicles) {
        this.id = ParkValidation.requireNumericId(id, "Toilet ID");
        this.location = ParkValidation.requireText(location, "Toilet location");
        this.cubicles = ParkValidation.requireRange(cubicles, MIN_CUBICLES, MAX_CUBICLES,
                "Cubicles");
    }

    /**
     * Returns the numeric-only identifier of this toilet.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns where in the park this toilet is.
     *
     * @return the location description
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns the number of cubicles this toilet has.
     *
     * @return the cubicle count
     */
    public int getCubicles() {
        return cubicles;
    }

    /**
     * Returns the description used in inspection records and logs.
     *
     * @return for example {@code "Toilet \"Main Plaza Restroom\" (ID 501)"}
     */
    @Override
    public String getInspectionLabel() {
        return "Toilet \"" + location + "\" (ID " + id + ")";
    }

    /**
     * Tells whether the toilet is closed because an inspection is underway.
     *
     * @return {@code true} while the toilet is closed for inspection
     */
    @Override
    public boolean isClosedForInspection() {
        return inspectionState.isClosed();
    }

    /**
     * Closes the toilet while an inspection begins.
     *
     * @param inspectorName the name of the inspecting staff member
     */
    @Override
    public void beginInspection(String inspectorName) {
        inspectionState.begin(getInspectionLabel(), inspectorName);
    }

    /**
     * Records the inspection result and reopens the toilet.
     *
     * @param result the completed inspection record, must not be null
     * @throws IllegalArgumentException when the result is null
     */
    @Override
    public void completeInspection(InspectionResult result) {
        inspectionState.complete(getInspectionLabel(), result);
    }

    /**
     * Returns the most recent inspection record.
     *
     * @return the latest record, or {@code null} when the toilet was never inspected
     */
    @Override
    public InspectionResult getLastInspectionResult() {
        return inspectionState.getLastResult();
    }

    /**
     * Reports the current status of the toilet, including whether it is closed.
     *
     * @return a one-line status report
     */
    @Override
    public String reportStatus() {
        return inspectionState.reportStatus(getInspectionLabel());
    }

    /**
     * Returns a complete, readable description of this toilet.
     *
     * @return a multi-line description of the facility
     */
    @Override
    public String toString() {
        String description = "[Toilet] " + location + " (ID " + id + ")"
                + System.lineSeparator();
        description = description + ParkText.detailLine("Cubicles", Integer.valueOf(cubicles));
        description = description + ParkText.detailLine("Inspection state",
                isClosedForInspection() ? "CLOSED for inspection" : "open");
        description = description + ParkText.detailLine("Last inspection",
                getLastInspectionResult() == null
                        ? "never inspected" : getLastInspectionResult().getShortSummary());
        // Drop the final line separator so println does not add an empty line after the object.
        return ParkText.trimTrailingLineSeparator(description);
    }
}
