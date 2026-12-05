/**
 * A visitor to the theme park.
 *
 * <p>A visitor is a {@link ParkPerson} who also holds a ticket and has a height. The height is
 * not decoration: rides have a minimum height, and the park has to know whether a guest is
 * allowed on a particular ride. Two things make this class more than a data holder:</p>
 *
 * <ul>
 *   <li><strong>Ordering by age.</strong> Visitors implement {@link Comparable} so a list
 *       of visitors can be sorted directly with {@link java.util.Collections#sort}. This is the
 *       natural order built into the class itself; Part 4 additionally uses a
 *       {@link java.util.Comparator} for an order that is independent of age.</li>
 *   <li><strong>Identity.</strong> {@code equals} and {@code hashCode} are inherited
 *       unchanged from {@link ParkPerson}: two visitor objects are the same person exactly
 *       when their identifiers are equal. That is what lets the park de-duplicate visitors
 *       across attractions and what lets an attraction's history answer "have I served this
 *       person before?".</li>
 * </ul>
 *
 * <p>The class is immutable: all state is set in the constructor and validated there, and
 * only getters are offered. External code can therefore read a visitor's details but can
 * never put the object into an invalid state.</p>
 *
 * @author Shuhang Zhang
 * @version 1.1
 */
public final class Visitor extends ParkPerson implements Comparable<Visitor> {

    /** Ticket type used when a caller does not supply one. */
    public static final String DEFAULT_TICKET_TYPE = "Day Pass";

    /** Smallest accepted visitor height in centimetres. */
    public static final int MIN_HEIGHT_CM = 80;

    /** Largest accepted visitor height in centimetres. */
    public static final int MAX_HEIGHT_CM = 250;

    /** Height used when a caller does not supply one: a typical adult guest. */
    public static final int DEFAULT_HEIGHT_CM = 170;

    /** Minimum length of a ticket type description. */
    private static final int MIN_TICKET_LENGTH = 2;

    /** The ticket this visitor holds, for example {@code "Annual Pass"}. */
    private final String ticketType;

    /** The visitor's height in centimetres, used by the ride height rule. */
    private final int heightCm;

    /**
     * Convenience constructor: the visitor receives the default ticket type and a typical
     * adult height.
     *
     * <p>This is one of the "more than one way of constructing an object" options the
     * assignment asks about: a caller who does not care about the ticket does not have to
     * repeat it.</p>
     *
     * @param id   numeric-only identifier, must not be null or blank
     * @param name full name, must not be null or blank
     * @param age  age in years
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE, DEFAULT_HEIGHT_CM);
    }

    /**
     * Convenience constructor: the visitor receives a typical adult height.
     *
     * @param id         numeric-only identifier, must not be null or blank
     * @param name       full name, must not be null or blank
     * @param age        age in years
     * @param ticketType description of the visitor's ticket, must not be blank
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Visitor(String id, String name, int age, String ticketType) {
        this(id, name, age, ticketType, DEFAULT_HEIGHT_CM);
    }

    /**
     * Full constructor.
     *
     * @param id         numeric-only identifier, must not be null or blank
     * @param name       full name, must not be null or blank
     * @param age        age in years
     * @param ticketType description of the visitor's ticket, must not be blank
     * @param heightCm   height in centimetres, between {@link #MIN_HEIGHT_CM} and
     *                   {@link #MAX_HEIGHT_CM}
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Visitor(String id, String name, int age, String ticketType, int heightCm) {
        super(id, name, age);
        this.ticketType = validateTicketType(ticketType);
        this.heightCm = ParkValidation.requireRange(heightCm, MIN_HEIGHT_CM, MAX_HEIGHT_CM,
                "Visitor height (cm)");
    }

    /**
     * Returns the ticket this visitor holds.
     *
     * @return the ticket type, for example {@code "Family Pass"}
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Returns the visitor's height in centimetres.
     *
     * <p>Rides compare this value with their minimum height before a visitor may join the
     * waiting line, which is the realistic "measure at the entrance" rule.</p>
     *
     * @return the height in centimetres
     */
    public int getHeightCm() {
        return heightCm;
    }

    /**
     * Returns the kind of person, used by the printed representation.
     *
     * @return the constant {@code "Visitor"}
     */
    @Override
    public String getPersonType() {
        return "Visitor";
    }

    /**
     * Returns the visitor-specific detail lines shown by {@link ParkPerson#toString()}.
     *
     * @return the ticket type and the height
     */
    @Override
    protected String getRoleSpecificDetails() {
        String details = detailLine("Ticket type", ticketType);
        details = details + detailLine("Height", heightCm + " cm");
        return details;
    }

    /**
     * Compares two visitors by age, so that visitors can be ordered from youngest to
     * oldest.
     *
     * <p>Age is the attribute the assignment asks for. Two objects describing the same person
     * compare as equal, and visitors whose age is identical are ordered by identifier so the
     * comparison is consistent: it never reports two different visitors as equal, which keeps
     * the order stable and reproducible.</p>
     *
     * @param other the visitor to compare with, must not be null
     * @return a negative number when this visitor is younger, zero when both describe the same
     *         person or have the same age and identifier, a positive number when this visitor is
     *         older
     * @throws IllegalArgumentException when the other visitor is null
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new IllegalArgumentException("A visitor cannot be compared with null.");
        }
        if (this.equals(other)) {
            // Same person: the comparison must agree with equals(), so the order is consistent
            // with the identity rule that the park's sets and searches rely on.
            return 0;
        }
        if (getAge() < other.getAge()) {
            return -1;
        }
        if (getAge() > other.getAge()) {
            return 1;
        }
        // Same age: fall back to the identifier so the ordering is total and repeatable.
        return getId().compareTo(other.getId());
    }

    /**
     * Validates and trims the ticket description.
     *
     * @param ticketType the raw ticket description
     * @return the trimmed ticket description
     * @throws IllegalArgumentException when the description is missing or too short
     */
    private static String validateTicketType(String ticketType) {
        String trimmed = ParkValidation.requireText(ticketType, "Ticket type");
        if (trimmed.length() < MIN_TICKET_LENGTH) {
            throw new IllegalArgumentException("Ticket type must contain at least "
                    + MIN_TICKET_LENGTH + " characters, but was: \"" + ticketType + "\".");
        }
        return trimmed;
    }
}
