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
 * <p>Compared with a {@link Show}, a ride adds the physical details that matter to guests and
 * to maintenance: a minimum height for safety, how long one ride lasts, who built it, how
 * fast it goes and how thrilling it is. The minimum height is not only stored: before a guest
 * may join the waiting line, {@link #admissionRefusal(Visitor)} compares the guest's height
 * with the ride's limit and refuses anyone who is too short, exactly as a park measures
 * guests at the entrance.</p>
 *
 * @author Shuhang Zhang
 * @version 1.1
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

    /** Smallest accepted top speed, in kilometres per hour. */
    public static final int MIN_TOP_SPEED_KPH = 0;

    /** Largest accepted top speed, in kilometres per hour. */
    public static final int MAX_TOP_SPEED_KPH = 300;

    /** Lowest accepted thrill level. */
    public static final int MIN_THRILL_LEVEL = 1;

    /** Highest accepted thrill level. */
    public static final int MAX_THRILL_LEVEL = 5;

    /** Minimum height used when a caller does not supply one. */
    private static final int DEFAULT_MIN_HEIGHT_CM = 120;

    /** Ride duration used when a caller does not supply one. */
    private static final int DEFAULT_DURATION_SECONDS = 90;

    /** Manufacturer used when a caller does not supply one. */
    private static final String DEFAULT_MANUFACTURER = "Generic Rides Ltd";

    /** Top speed used when a caller does not supply one, in km/h. */
    private static final int DEFAULT_TOP_SPEED_KPH = 60;

    /** Thrill level used when a caller does not supply one. */
    private static final int DEFAULT_THRILL_LEVEL = 3;

    /** Minimum height of a visitor, in centimetres. */
    private final int minimumHeightCm;

    /** How long one ride lasts, in seconds. */
    private final int durationSeconds;

    /** Company that built the ride, for maintenance and safety records. */
    private final String manufacturer;

    /** Top speed of the ride in kilometres per hour. */
    private final int topSpeedKph;

    /** Thrill level from 1 (gentle) to {@link #MAX_THRILL_LEVEL} (extreme). */
    private final int thrillLevel;

    /** The inspection lifecycle state of this ride: closed flag and latest result. */
    private final InspectionState inspectionState = new InspectionState();

    /**
     * Convenience constructor for a ride with default height, duration, manufacturer, top
     * speed and thrill level.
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
     * Convenience constructor for a ride whose physical details are not important: the
     * default manufacturer, top speed and thrill level are used, and the ride stands in the
     * default park zone.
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
        this(id, name, visitorsPerCycle, DEFAULT_ZONE, minimumHeightCm, durationSeconds,
                DEFAULT_MANUFACTURER, DEFAULT_TOP_SPEED_KPH, DEFAULT_THRILL_LEVEL);
    }

    /**
     * Full constructor.
     *
     * @param id                numeric-only identifier, must not be null or blank
     * @param name              name of the ride, must not be null or blank
     * @param visitorsPerCycle  visitors dispatched in one cycle
     * @param zone              the themed park zone the ride stands in, must not be blank
     * @param minimumHeightCm   minimum visitor height in centimetres
     * @param durationSeconds   duration of one ride in seconds
     * @param manufacturer      company that built the ride, must not be blank
     * @param topSpeedKph       top speed in kilometres per hour
     * @param thrillLevel       thrill level from {@link #MIN_THRILL_LEVEL} to
     *                          {@link #MAX_THRILL_LEVEL}
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Ride(String id, String name, int visitorsPerCycle, String zone, int minimumHeightCm,
            int durationSeconds, String manufacturer, int topSpeedKph, int thrillLevel) {
        super(id, name, visitorsPerCycle, zone);
        this.minimumHeightCm = ParkValidation.requireRange(minimumHeightCm,
                MIN_HEIGHT_MIN_CM, MIN_HEIGHT_MAX_CM, "Minimum height (cm)");
        this.durationSeconds = ParkValidation.requireRange(durationSeconds,
                MIN_DURATION_SECONDS, MAX_DURATION_SECONDS, "Ride duration (seconds)");
        this.manufacturer = ParkValidation.requireText(manufacturer, "Ride manufacturer");
        this.topSpeedKph = ParkValidation.requireRange(topSpeedKph, MIN_TOP_SPEED_KPH,
                MAX_TOP_SPEED_KPH, "Top speed (km/h)");
        this.thrillLevel = ParkValidation.requireRange(thrillLevel, MIN_THRILL_LEVEL,
                MAX_THRILL_LEVEL, "Thrill level");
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
     * Returns the company that built this ride.
     *
     * @return the manufacturer name
     */
    public String getManufacturer() {
        return manufacturer;
    }

    /**
     * Returns the top speed of this ride.
     *
     * @return the top speed in kilometres per hour
     */
    public int getTopSpeedKph() {
        return topSpeedKph;
    }

    /**
     * Returns the thrill level of this ride.
     *
     * @return the thrill level, from 1 (gentle) to 5 (extreme)
     */
    public int getThrillLevel() {
        return thrillLevel;
    }

    /**
     * Returns the length of one ride cycle in whole minutes.
     *
     * <p>A ride's dispatch length is stored in seconds, so it is rounded up to a whole minute
     * for the wait estimate: a 95-second ride blocks the line for 2 minutes.</p>
     *
     * @return the service length in minutes, at least one
     */
    @Override
    protected int getServiceLengthMinutes() {
        return (durationSeconds + 59) / 60;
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
     * @return the physical details and the inspection state
     */
    @Override
    protected String getAttractionSpecificDetails() {
        String details = detailLine("Minimum height", minimumHeightCm + " cm");
        details = details + detailLine("Ride duration", durationSeconds + " seconds");
        details = details + detailLine("Manufacturer", manufacturer);
        details = details + detailLine("Top speed", topSpeedKph + " km/h");
        details = details + detailLine("Thrill level", thrillLevel + " of " + MAX_THRILL_LEVEL);
        details = details + detailLine("Inspection state",
                isClosedForInspection() ? "CLOSED for inspection" : "open");
        details = details + detailLine("Last inspection", getLastInspectionResult() == null
                ? "never inspected" : getLastInspectionResult().getShortSummary());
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
     * Refuses a visitor whose height is below the ride's minimum height.
     *
     * <p>This is the realistic "measured at the entrance" rule: a guest who cannot ride is
     * told why and is never added to the waiting line, so the queue only ever contains guests
     * the ride can actually serve.</p>
     *
     * @param visitor the visitor who wants to join the line, must not be null
     * @return {@code null} when the visitor is tall enough, otherwise the refusal reason
     */
    @Override
    protected String admissionRefusal(Visitor visitor) {
        if (visitor.getHeightCm() < minimumHeightCm) {
            return "the visitor is " + visitor.getHeightCm() + " cm tall, below this ride's "
                    + "minimum height of " + minimumHeightCm + " cm.";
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
        return inspectionState.isClosed();
    }

    /**
     * Closes the ride while an inspection begins.
     *
     * @param inspectorName the name of the inspecting staff member
     */
    @Override
    public void beginInspection(String inspectorName) {
        inspectionState.begin(getLabel(), inspectorName);
    }

    /**
     * Records the inspection result and reopens the ride.
     *
     * @param result the completed inspection record, must not be null
     * @throws IllegalArgumentException when the result is null
     */
    @Override
    public void completeInspection(InspectionResult result) {
        inspectionState.complete(getLabel(), result);
    }

    /**
     * Returns the most recent inspection record.
     *
     * @return the latest record, or {@code null} when the ride was never inspected
     */
    @Override
    public InspectionResult getLastInspectionResult() {
        return inspectionState.getLastResult();
    }

    /**
     * Reports the current status of the ride, including whether it is closed.
     *
     * @return a one-line status report
     */
    @Override
    public String reportStatus() {
        return inspectionState.reportStatus(getLabel());
    }
}
