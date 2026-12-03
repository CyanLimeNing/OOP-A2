/**
 * A ride: an attraction that dispatches a batch of visitors and only when somebody is
 * waiting.
 *
 * <p>A ride is the inspectable kind of attraction. It implements {@link Inspectable}, which
 * is why a {@link Staff} member can inspect a ride through exactly the same method that
 * inspects a {@link Toilet}. While an inspection is underway the ride is closed, so
 * {@link #refusalReason()} refuses cycles even when an operator and visitors are present;
 * completing the inspection reopens it.</p>
 *
 * <p>Compared with a {@link Show}, a ride adds the physical constraints that guests care
 * about: a minimum height for safety and how long one ride lasts.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class Ride extends Attraction implements Inspectable {

    /** Minimum height accepted by the ride, in centimetres. */
    public static final int MIN_HEIGHT_MIN_CM = 80;

    /** Maximum height accepted by the ride, in centimetres. */
    public static final int MIN_HEIGHT_MAX_CM = 250;

    /** Minimum accepted ride duration, in seconds. */
    public static final int MIN_DURATION_SECONDS = 30;

    /** Maximum accepted ride duration, in seconds. */
    public static final int MAX_DURATION_SECONDS = 600;

    /** Minimum height used when a caller does not supply one. */
    private static final int DEFAULT_MIN_HEIGHT_CM = 120;

    /** Ride duration used when a caller does not supply one. */
    private static final int DEFAULT_DURATION_SECONDS = 90;

    /** Minimum height of a visitor, in centimetres. */
    private final int minimumHeightCm;

    /** How long one ride lasts, in seconds. */
    private final int durationSeconds;

    /** Whether the ride is currently closed because an inspection is underway. */
    private boolean closedForInspection;

    /** The most recent inspection record, or {@code null} before the first inspection. */
    private InspectionResult lastInspectionResult;

    /**
     * Convenience constructor for a ride with the default height requirement and duration.
     *
     * @param id               numeric-only identifier, must not be null or blank
     * @param name             name of the ride, must not be null or blank
     * @param visitorsPerCycle visitors dispatched in one cycle
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Ride(String id, String name, int visitorsPerCycle) {
        this(id, name, visitorsPerCycle, DEFAULT_MIN_HEIGHT_CM, DEFAULT_DURATION_SECONDS);
    }

    /**
     * Full constructor.
     *
     * @param id               numeric-only identifier, must not be null or blank
     * @param name             name of the ride, must not be null or blank
     * @param visitorsPerCycle visitors dispatched in one cycle
     * @param minimumHeightCm  minimum visitor height in centimetres
     * @param durationSeconds  duration of one ride in seconds
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Ride(String id, String name, int visitorsPerCycle, int minimumHeightCm,
            int durationSeconds) {
        super(id, name, visitorsPerCycle);
        this.minimumHeightCm = ParkValidation.requireRange(minimumHeightCm,
                MIN_HEIGHT_MIN_CM, MIN_HEIGHT_MAX_CM, "Minimum height (cm)");
        this.durationSeconds = ParkValidation.requireRange(durationSeconds,
                MIN_DURATION_SECONDS, MAX_DURATION_SECONDS, "Ride duration (seconds)");
    }

    /**
     * Returns the minimum visitor height of this ride.
     *
     * @return the minimum height in centimetres
     */
    public int getMinimumHeightCm() {
        return minimumHeightCm;
    }

    /**
     * Returns how long one ride lasts.
     *
     * @return the duration in seconds
     */
    public int getDurationSeconds() {
        return durationSeconds;
    }

    /**
     * Returns the type name used in logs and printed reports.
     *
     * @return the constant {@code "Ride"}
     */
    @Override
    protected String getAttractionType() {
        return "Ride";
    }

    /**
     * Returns the ride-specific detail lines shown by {@link #toString()}.
     *
     * @return the height limit, the duration and the inspection state
     */
    @Override
    protected String getAttractionSpecificDetails() {
        String details = detailLine("Minimum height", minimumHeightCm + " cm");
        details = details + detailLine("Ride duration", durationSeconds + " seconds");
        details = details + detailLine("Inspection state",
                closedForInspection ? "CLOSED for inspection" : "open");
        details = details + detailLine("Last inspection", lastInspectionResult == null
                ? "never inspected" : lastInspectionResult.getShortSummary());
        return details;
    }

    /**
     * Returns the reason this ride cannot run, or {@code null} when it can.
     *
     * <p>A ride needs all three conditions at once: an operator, no inspection in progress,
     * and at least one visitor waiting. The check order gives the most useful message: a
     * ride with nobody assigned reports the missing operator rather than the empty line.</p>
     *
     * @return the refusal reason, or {@code null} when the ride may run
     */
    @Override
    protected String refusalReason() {
        if (!hasOperator()) {
            return "no operator is assigned.";
        }
        if (isClosedForInspection()) {
            return "the ride is closed while an inspection is underway.";
        }
        if (getWaitingCount() == 0) {
            return "no visitors are waiting in the line.";
        }
        return null;
    }

    /**
     * Returns the description used in inspection records and logs.
     *
     * @return for example {@code "Ride \"Rainbow Chaser\" (ID 101)"}
     */
    @Override
    public String getInspectionLabel() {
        return getLabel();
    }

    /**
     * Tells whether the ride is closed because an inspection is underway.
     *
     * @return {@code true} while the ride is closed for inspection
     */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /**
     * Closes the ride while an inspection begins.
     *
     * @param inspectorName the name of the inspecting staff member
     */
    @Override
    public void beginInspection(String inspectorName) {
        if (closedForInspection) {
            System.out.println("[inspection] " + getLabel() + " is already closed for an "
                    + "inspection; the existing inspection continues.");
            return;
        }
        closedForInspection = true;
        System.out.println("[inspection] " + getLabel() + " is CLOSED while "
                + inspectorName + " inspects it; it cannot dispatch visitors.");
    }

    /**
     * Records the inspection result and reopens the ride.
     *
     * @param result the completed inspection record, must not be null
     * @throws IllegalArgumentException when the result is null
     */
    @Override
    public void completeInspection(InspectionResult result) {
        if (result == null) {
            throw new IllegalArgumentException("An inspection result is required.");
        }
        lastInspectionResult = result;
        closedForInspection = false;
        System.out.println("[inspection] " + getLabel() + " recorded the inspection result and "
                + "is REOPENED.");
    }

    /**
     * Returns the most recent inspection record.
     *
     * @return the latest record, or {@code null} when the ride was never inspected
     */
    @Override
    public InspectionResult getLastInspectionResult() {
        return lastInspectionResult;
    }

    /**
     * Reports the current status of the ride, including whether it is closed.
     *
     * @return a one-line status report
     */
    @Override
    public String reportStatus() {
        String state = closedForInspection ? "CLOSED for inspection" : "OPEN";
        String inspection = lastInspectionResult == null
                ? "none" : lastInspectionResult.getShortSummary();
        return getLabel() + " status: " + state + " | last inspection: " + inspection;
    }
}
