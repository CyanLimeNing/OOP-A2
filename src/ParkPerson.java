/**
 * Abstract base class of every person in the theme park: the shared part of
 * {@link Staff} and {@link Visitor}.
 *
 * <p>Both kinds of people are identifiable by a numeric-only identifier, have a name and
 * an age, and must be printable in a readable form that shows every detail. Rather than
 * duplicating that data and behaviour in two unrelated classes, it lives here once.
 * The class is {@code abstract} because a person who is neither staff nor a visitor has no
 * role in the park, so {@code new ParkPerson(...)} must never be possible.</p>
 *
 * <p><strong>Encapsulation.</strong> Every field is {@code private final}: an object is
 * validated while it is constructed and can never be changed afterwards, so external code
 * can read a person's information through the getters but can never put the object into an
 * invalid state. No setter exists on purpose, which is the "controlled access" the
 * assignment asks for.</p>
 *
 * <p><strong>Identity.</strong> Two objects describe the same person when they have the
 * same identifier, so {@link #equals(Object)} and {@link #hashCode()} are declared
 * {@code final} and derive from the identifier only. They also require the two objects to
 * be of the same concrete class, so a staff member and a visitor who happen to share a
 * numeric identifier are still different people. This is the rule the park relies on in
 * Part 6 when it counts distinct visitors; {@link Visitor} inherits it unchanged.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public abstract class ParkPerson {

    /** Smallest age accepted for any person. */
    public static final int MIN_AGE = 0;

    /** Largest age accepted for any person. */
    public static final int MAX_AGE = 120;

    /** Width of the left-hand label column used by {@link #detailLine(String, Object)}. */
    private static final int DETAIL_LABEL_WIDTH = 20;

    /** Numeric-only identifier of the person, for example {@code "2001"}. */
    private final String id;

    /** Full name of the person. */
    private final String name;

    /** Age of the person in years. */
    private final int age;

    /**
     * Creates a person.
     *
     * <p>All three arguments are validated here, in the one constructor every concrete
     * person type must call, so an invalid person can never be created.</p>
     *
     * @param id   numeric-only identifier, must not be null or blank
     * @param name full name, must not be null or blank
     * @param age  age in years, between {@link #MIN_AGE} and {@link #MAX_AGE}
     * @throws IllegalArgumentException when any argument is invalid
     */
    protected ParkPerson(String id, String name, int age) {
        this.id = ParkValidation.requireNumericId(id, "Person ID");
        this.name = ParkValidation.requireText(name, "Person name");
        this.age = ParkValidation.requireRange(age, MIN_AGE, MAX_AGE, "Person age");
    }

    /**
     * Returns the numeric-only identifier of this person.
     *
     * @return the identifier, for example {@code "2001"}
     */
    public final String getId() {
        return id;
    }

    /**
     * Returns the full name of this person.
     *
     * @return the name, for example {@code "Alice Chen"}
     */
    public final String getName() {
        return name;
    }

    /**
     * Returns the age of this person in years.
     *
     * @return the age in years
     */
    public final int getAge() {
        return age;
    }

    /**
     * Returns the concrete kind of person, used as the heading of {@link #toString()}.
     * Every concrete class supplies its own value so a printed object identifies itself.
     *
     * @return {@code "Staff"} or {@code "Visitor"}
     */
    public abstract String getPersonType();

    /**
     * Returns the role-specific details of this concrete person as zero or more already
     * formatted detail lines.
     *
     * <p>This is the abstract behaviour that makes {@link #toString()} work for every
     * concrete type without the base class knowing anything specific about staff or
     * visitors: each subclass appends its own information.</p>
     *
     * @return the extra details of this person, each line indented and terminated
     */
    protected abstract String getRoleSpecificDetails();

    /**
     * Returns a complete, readable description of this person.
     *
     * <p>Printing an object with {@code System.out.println(person)} therefore shows the
     * type, the name, the identifier, the age and the role-specific details. The method is
     * {@code final} so every subclass prints through the same consistent template.</p>
     *
     * @return a multi-line description of this person
     */
    @Override
    public final String toString() {
        String description = "[" + getPersonType() + "] " + name + " (ID " + id + ")"
                + System.lineSeparator();
        description = description + detailLine("Age", Integer.valueOf(age));
        description = description + getRoleSpecificDetails();
        // The detail lines each end with a line separator; drop the final one so printing the
        // object with println does not leave an empty line behind.
        return trimTrailingLineSeparator(description);
    }

    /**
     * Removes one trailing platform line separator from a text, if it has one.
     *
     * @param text the text to trim, must not be null
     * @return the text without a trailing line separator
     */
    private static String trimTrailingLineSeparator(String text) {
        String separator = System.lineSeparator();
        if (text.endsWith(separator)) {
            return text.substring(0, text.length() - separator.length());
        }
        return text;
    }

    /**
     * Builds one alignment-consistent detail line used by {@link #toString()} and by the
     * concrete classes.
     *
     * @param label the left-hand label of the line
     * @param value the value of the line, may be null (printed as {@code "null"})
     * @return the formatted line, indented and terminated with the platform line separator
     */
    protected final String detailLine(String label, Object value) {
        return String.format("  %-" + DETAIL_LABEL_WIDTH + "s: %s%n", label, value);
    }

    /**
     * Rejects an age that is too low for a specific role, for example a staff member who
     * is younger than the minimum working age.
     *
     * <p>The generic range is checked by the base constructor; a role can tighten the
     * lower bound by calling this helper in its own constructor. Because it runs before the
     * constructor finishes, the invalid object never exists.</p>
     *
     * @param minimumAge the smallest age this role accepts
     * @param roleName   the role name used in the error message
     * @throws IllegalArgumentException when the age of this person is below the minimum
     */
    protected final void requireMinimumAge(int minimumAge, String roleName) {
        if (age < minimumAge) {
            throw new IllegalArgumentException(roleName + " age must be at least "
                    + minimumAge + ", but was: " + age + ".");
        }
    }

    /**
     * Two persons are the same person when they are of the same concrete class and carry
     * the same identifier.
     *
     * <p>The method is {@code final} so a subclass can never weaken the identity rule that
     * the park's de-duplication depends on. The class comparison is what prevents a staff
     * member and a visitor who both happen to have ID {@code "1001"} from being treated as
     * the same person.</p>
     *
     * @param other the object to compare with
     * @return {@code true} when both objects are the same kind of person with the same ID
     */
    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        ParkPerson that = (ParkPerson) other;
        return id.equals(that.id);
    }

    /**
     * Hash code consistent with {@link #equals(Object)}: derived from the identifier only.
     *
     * <p>Because {@link #equals(Object)} also compares the concrete class, two equal
     * persons always have the same hash code, which is what {@link java.util.HashSet}
     * requires.</p>
     *
     * @return the hash code of the identifier
     */
    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
