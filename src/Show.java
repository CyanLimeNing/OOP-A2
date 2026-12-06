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
 * <p>Compared with a {@link Ride}, a show adds the practical details a venue needs: where it
 * is staged, how long it lasts, what kind of production it is and how many performers take
 * part.</p>
 *
 * @author Shuhang Zhang
 * @version 1.1
 */
public final class Show extends Attraction {

    /** Minimum accepted show duration, in minutes. */
    public static final int MIN_DURATION_MINUTES = 5;

    /** Maximum accepted show duration, in minutes. */
    public static final int MAX_DURATION_MINUTES = 240;

    /** Smallest accepted number of performers. */
    public static final int MIN_PERFORMER_COUNT = 1;

    /** Largest accepted number of performers. */
    public static final int MAX_PERFORMER_COUNT = 200;

    /** Minimum length of a stage name. */
    private static final int MIN_STAGE_NAME_LENGTH = 2;

    /** Stage name used when a caller does not supply one. */
    private static final String DEFAULT_STAGE_NAME = "Main Stage";

    /** Show duration used when a caller does not supply one. */
    private static final int DEFAULT_DURATION_MINUTES = 20;

    /** Genre used when a caller does not supply one. */
    private static final String DEFAULT_GENRE = "Family";

    /** Number of performers used when a caller does not supply one. */
    private static final int DEFAULT_PERFORMER_COUNT = 8;

    /** Name of the stage where the show is performed. */
    private final String stageName;

    /** How long one performance lasts, in minutes. */
    private final int durationMinutes;

    /** Type of production, for example {@code "Parade"} or {@code "Acrobatics"}. */
    private final String genre;

    /** How many performers appear in the show. */
    private final int performerCount;

    /**
     * Convenience constructor for a show on the main stage with default duration, genre and
     * performer count.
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
     * Convenience constructor for a show whose genre and cast are not important: the default
     * genre and performer count are used, and the show stands in the default park zone.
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
        this(id, name, visitorsPerCycle, DEFAULT_ZONE, stageName, durationMinutes,
                DEFAULT_GENRE, DEFAULT_PERFORMER_COUNT);
    }

    /**
     * Full constructor.
     *
     * @param id               numeric-only identifier, must not be null or blank
     * @param name             name of the show, must not be null or blank
     * @param visitorsPerCycle visitors admitted to one performance
     * @param zone             the themed park zone the show stands in, must not be blank
     * @param stageName        name of the stage, must not be null or blank
     * @param durationMinutes  length of one performance in minutes
     * @param genre            type of production, must not be null or blank
     * @param performerCount   how many performers appear, between
     *                         {@link #MIN_PERFORMER_COUNT} and {@link #MAX_PERFORMER_COUNT}
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Show(String id, String name, int visitorsPerCycle, String zone, String stageName,
            int durationMinutes, String genre, int performerCount) {
        super(id, name, visitorsPerCycle, zone);
        String trimmedStageName = ParkValidation.requireText(stageName, "Stage name");
        if (trimmedStageName.length() < MIN_STAGE_NAME_LENGTH) {
            throw new IllegalArgumentException("Stage name must contain at least "
                    + MIN_STAGE_NAME_LENGTH + " characters, but was: \"" + stageName + "\".");
        }
        this.stageName = trimmedStageName;
        this.durationMinutes = ParkValidation.requireRange(durationMinutes,
                MIN_DURATION_MINUTES, MAX_DURATION_MINUTES, "Show duration (minutes)");
        this.genre = ParkValidation.requireText(genre, "Show genre");
        this.performerCount = ParkValidation.requireRange(performerCount,
                MIN_PERFORMER_COUNT, MAX_PERFORMER_COUNT, "Performer count");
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
     * Returns the genre of this show.
     *
     * @return the genre, for example {@code "Parade"}
     */
    public String getGenre() {
        return genre;
    }

    /**
     * Returns how many performers appear in this show.
     *
     * @return the performer count
     */
    public int getPerformerCount() {
        return performerCount;
    }

    /**
     * Returns the length of one show cycle in whole minutes.
     *
     * <p>A show's cycle is exactly its performance length, so the waiting line is blocked for
     * that many minutes per performance.</p>
     *
     * @return the service length in minutes
     */
    @Override
    protected int getServiceLengthMinutes() {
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
     * @return the stage, the performance details, the genre and the cast size
     */
    @Override
    protected String getAttractionSpecificDetails() {
        String details = detailLine("Stage", stageName);
        details = details + detailLine("Performance length", durationMinutes + " minutes");
        details = details + detailLine("Genre", genre);
        details = details + detailLine("Performers", Integer.valueOf(performerCount));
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
