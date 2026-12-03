/**
 * A show: an attraction that performs whether or not anybody is waiting.
 *
 * <p>A show shares the waiting line, the service history, the operator and the cycle
 * machinery of {@link Attraction}, and supplies only the rule that differs: it runs a
 * cycle whenever it has an operator. An empty performance still counts as a cycle, so
 * {@link #refusalReason()} never mentions the waiting line.</p>
 *
 * <p>A show is deliberately <strong>not</strong> {@link Inspectable}: a performance is only
 * performers on a stage, so there is nothing technical to inspect. This is exactly why the
 * inspection contract lives in an interface rather than in the attraction base class - a
 * toilet can honour it while a show cannot.</p>
 *
 * <p>Compared with a {@link Ride}, a show adds where it is staged and how long it lasts.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class Show extends Attraction {

    /** Minimum accepted show duration, in minutes. */
    public static final int MIN_DURATION_MINUTES = 5;

    /** Maximum accepted show duration, in minutes. */
    public static final int MAX_DURATION_MINUTES = 240;

    /** Minimum length of a stage name. */
    private static final int MIN_STAGE_NAME_LENGTH = 2;

    /** Stage name used when a caller does not supply one. */
    private static final String DEFAULT_STAGE_NAME = "Main Stage";

    /** Show duration used when a caller does not supply one. */
    private static final int DEFAULT_DURATION_MINUTES = 20;

    /** Name of the stage where the show is performed. */
    private final String stageName;

    /** How long one performance lasts, in minutes. */
    private final int durationMinutes;

    /**
     * Convenience constructor for a show on the main stage with the default duration.
     *
     * @param id               numeric-only identifier, must not be null or blank
     * @param name             name of the show, must not be null or blank
     * @param visitorsPerCycle visitors admitted to one performance
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Show(String id, String name, int visitorsPerCycle) {
        this(id, name, visitorsPerCycle, DEFAULT_STAGE_NAME, DEFAULT_DURATION_MINUTES);
    }

    /**
     * Full constructor.
     *
     * @param id               numeric-only identifier, must not be null or blank
     * @param name             name of the show, must not be null or blank
     * @param visitorsPerCycle visitors admitted to one performance
     * @param stageName        name of the stage, must not be null or blank
     * @param durationMinutes  length of one performance in minutes
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Show(String id, String name, int visitorsPerCycle, String stageName,
            int durationMinutes) {
        super(id, name, visitorsPerCycle);
        String trimmedStageName = ParkValidation.requireText(stageName, "Stage name");
        if (trimmedStageName.length() < MIN_STAGE_NAME_LENGTH) {
            throw new IllegalArgumentException("Stage name must contain at least "
                    + MIN_STAGE_NAME_LENGTH + " characters, but was: \"" + stageName + "\".");
        }
        this.stageName = trimmedStageName;
        this.durationMinutes = ParkValidation.requireRange(durationMinutes,
                MIN_DURATION_MINUTES, MAX_DURATION_MINUTES, "Show duration (minutes)");
    }

    /**
     * Returns the stage where this show is performed.
     *
     * @return the stage name
     */
    public String getStageName() {
        return stageName;
    }

    /**
     * Returns how long one performance lasts.
     *
     * @return the duration in minutes
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Returns the type name used in logs and printed reports.
     *
     * @return the constant {@code "Show"}
     */
    @Override
    protected String getAttractionType() {
        return "Show";
    }

    /**
     * Returns the show-specific detail lines shown by {@link #toString()}.
     *
     * @return the stage name and the performance length
     */
    @Override
    protected String getAttractionSpecificDetails() {
        String details = detailLine("Stage", stageName);
        details = details + detailLine("Performance length", durationMinutes + " minutes");
        return details;
    }

    /**
     * Returns the reason this show cannot run, or {@code null} when it can.
     *
     * <p>Only an operator is required. The waiting line is intentionally not consulted: a
     * performance goes ahead even to an empty house, and that empty performance is a real
     * cycle for the park's records.</p>
     *
     * @return the refusal reason, or {@code null} when the show may perform
     */
    @Override
    protected String refusalReason() {
        if (!hasOperator()) {
            return "no operator is assigned.";
        }
        return null;
    }
}
