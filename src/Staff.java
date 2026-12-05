import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A member of the theme park staff.
 *
 * <p>Staff are the people who operate the park's attractions and who carry out safety
 * inspections. Compared with a generic {@link ParkPerson}, a staff member also records the
 * job they do, how many years they have worked in the park, which department they belong to
 * and their safety certification level, plus the inspection records they have produced.</p>
 *
 * <p><strong>Inspection capability.</strong> The interesting behaviour of this class is
 * {@link #performInspection(Inspectable)}. It accepts the {@link Inspectable} interface,
 * so one method inspects a {@link Ride} and a {@link Toilet} even though those classes are
 * unrelated. The inspection is split into two steps - {@link #beginInspection(Inspectable)}
 * closes the object, {@link #completeInspection(Inspectable, boolean, String)} records the
 * result and reopens it - so that code (and the demonstration) can leave an object closed
 * for as long as the inspection takes. The convenience methods
 * {@link #performInspection(Inspectable)} and
 * {@link #performInspection(Inspectable, boolean, String)} do both steps in one call.</p>
 *
 * <p><strong>Encapsulation.</strong> All fields are private and final except the list of
 * inspection records, which can only grow through the inspection methods. The list getter
 * returns an unmodifiable view, so callers can read the history but cannot corrupt it.</p>
 *
 * @author Shuhang Zhang
 * @version 1.1
 */
public final class Staff extends ParkPerson {

    /** Smallest age accepted for a staff member. */
    public static final int MIN_STAFF_AGE = 16;

    /** Smallest accepted number of years of service. */
    public static final int MIN_YEARS_OF_SERVICE = 0;

    /** Largest accepted number of years of service. */
    public static final int MAX_YEARS_OF_SERVICE = 50;

    /** Smallest accepted safety certification level. */
    public static final int MIN_CERTIFICATION_LEVEL = 1;

    /** Largest accepted safety certification level. */
    public static final int MAX_CERTIFICATION_LEVEL = 5;

    /** Job title used when a caller does not supply one. */
    private static final String DEFAULT_JOB_TITLE = "Park Attendant";

    /** Department used when a caller does not supply one. */
    private static final String DEFAULT_DEPARTMENT = "Operations";

    /** Certification level used when a caller does not supply one. */
    private static final int DEFAULT_CERTIFICATION_LEVEL = 1;

    /** Job title of this staff member, for example {@code "Ride Operator"}. */
    private final String jobTitle;

    /** Number of years this staff member has worked in the park. */
    private final int yearsOfService;

    /** Department this staff member belongs to, for example {@code "Rides"} or {@code "Safety"}. */
    private final String department;

    /**
     * Safety certification level of this staff member, from 1 (basic) to 5 (senior
     * inspector). The level is recorded so the park can tell how qualified a person is; the
     * demonstration prints it with every staff member.
     */
    private final int certificationLevel;

    /**
     * Every inspection this staff member has carried out, oldest first. Can only be
     * changed by this class, and is exposed as an unmodifiable view.
     */
    private final List<InspectionResult> inspectionsCarriedOut =
            new ArrayList<InspectionResult>();

    /**
     * Convenience constructor for a staff member whose job title and experience are not
     * important: the object gets the default job title and zero years of service.
     *
     * @param id   numeric-only identifier, must not be null or blank
     * @param name full name, must not be null or blank
     * @param age  age in years, at least {@link #MIN_STAFF_AGE}
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_JOB_TITLE, 0, DEFAULT_DEPARTMENT,
                DEFAULT_CERTIFICATION_LEVEL);
    }

    /**
     * Convenience constructor for a staff member whose department and certification are not
     * important: the object gets the default department and basic certification.
     *
     * @param id             numeric-only identifier, must not be null or blank
     * @param name           full name, must not be null or blank
     * @param age            age in years, at least {@link #MIN_STAFF_AGE}
     * @param jobTitle       job title, must not be null or blank
     * @param yearsOfService years worked in the park, between
     *                       {@link #MIN_YEARS_OF_SERVICE} and {@link #MAX_YEARS_OF_SERVICE}
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Staff(String id, String name, int age, String jobTitle, int yearsOfService) {
        this(id, name, age, jobTitle, yearsOfService, DEFAULT_DEPARTMENT,
                DEFAULT_CERTIFICATION_LEVEL);
    }

    /**
     * Full constructor.
     *
     * @param id                numeric-only identifier, must not be null or blank
     * @param name              full name, must not be null or blank
     * @param age               age in years, at least {@link #MIN_STAFF_AGE}
     * @param jobTitle          job title, must not be null or blank
     * @param yearsOfService    years worked in the park, between
     *                          {@link #MIN_YEARS_OF_SERVICE} and {@link #MAX_YEARS_OF_SERVICE}
     * @param department        department the staff member belongs to, must not be blank
     * @param certificationLevel safety certification level, between
     *                          {@link #MIN_CERTIFICATION_LEVEL} and
     *                          {@link #MAX_CERTIFICATION_LEVEL}
     * @throws IllegalArgumentException when an argument is invalid
     */
    public Staff(String id, String name, int age, String jobTitle, int yearsOfService,
            String department, int certificationLevel) {
        super(id, name, age);
        // The base class accepts any plausible person age; staff have to be old enough to
        // work, so this role tightens the rule before the object is finished.
        requireMinimumAge(MIN_STAFF_AGE, "Staff");
        this.jobTitle = ParkValidation.requireText(jobTitle, "Job title");
        this.yearsOfService = ParkValidation.requireRange(yearsOfService,
                MIN_YEARS_OF_SERVICE, MAX_YEARS_OF_SERVICE, "Years of service");
        this.department = ParkValidation.requireText(department, "Department");
        this.certificationLevel = ParkValidation.requireRange(certificationLevel,
                MIN_CERTIFICATION_LEVEL, MAX_CERTIFICATION_LEVEL, "Certification level");
    }

    /**
     * Returns the job title of this staff member.
     *
     * @return the job title, for example {@code "Safety Inspector"}
     */
    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * Returns the number of years this staff member has worked in the park.
     *
     * @return the years of service
     */
    public int getYearsOfService() {
        return yearsOfService;
    }

    /**
     * Returns the department this staff member belongs to.
     *
     * @return the department, for example {@code "Rides"}
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Returns the safety certification level of this staff member.
     *
     * @return the certification level, from 1 (basic) to 5 (senior inspector)
     */
    public int getCertificationLevel() {
        return certificationLevel;
    }

    /**
     * Returns every inspection this staff member has carried out, oldest first.
     *
     * <p>The returned list is an unmodifiable view, so external code can read the records
     * but cannot add, remove or replace them.</p>
     *
     * @return an unmodifiable list of this staff member's inspection records
     */
    public List<InspectionResult> getInspectionsCarriedOut() {
        return Collections.unmodifiableList(inspectionsCarriedOut);
    }

    /**
     * Starts an inspection of an inspectable object: the object is closed for the duration
     * of the inspection.
     *
     * <p>Use {@link #completeInspection(Inspectable, boolean, String)} afterwards to record
     * the result and reopen the object. Use {@link #performInspection(Inspectable)} when
     * both steps can happen immediately.</p>
     *
     * @param target the object to inspect, must not be null
     * @throws IllegalArgumentException when the target is null
     */
    public void beginInspection(Inspectable target) {
        requireInspectable(target);
        System.out.println("[inspection] " + getPersonType() + " " + getName()
                + " starts inspecting " + target.getInspectionLabel() + ".");
        target.beginInspection(getName());
        System.out.println("[inspection] Current status: " + target.reportStatus());
    }

    /**
     * Completes an inspection with a passing result and a default note.
     *
     * @param target the inspected object, must not be null
     * @return the inspection record that was stored on the object
     * @throws IllegalArgumentException when the target is null
     */
    public InspectionResult completeInspection(Inspectable target) {
        return completeInspection(target, true, "Routine safety check completed.");
    }

    /**
     * Completes an inspection: the result is recorded on the object, the object is
     * reopened, and the staff member keeps the record.
     *
     * @param target  the inspected object, must not be null
     * @param passed  {@code true} when the object passed the inspection
     * @param notes   a short note explaining the result, must not be blank
     * @return the inspection record that was stored on the object
     * @throws IllegalArgumentException when the target is null or the note is invalid
     */
    public InspectionResult completeInspection(Inspectable target, boolean passed, String notes) {
        requireInspectable(target);
        InspectionResult result = new InspectionResult(getName(), target.getInspectionLabel(),
                passed, notes);
        target.completeInspection(result);
        inspectionsCarriedOut.add(result);
        System.out.println("[inspection] Result recorded: " + result);
        System.out.println("[inspection] Current status: " + target.reportStatus());
        return result;
    }

    /**
     * Inspects an object in one step, assuming it passes with a default note.
     *
     * @param target the object to inspect, must not be null
     * @return the inspection record that was stored on the object
     * @throws IllegalArgumentException when the target is null
     */
    public InspectionResult performInspection(Inspectable target) {
        return performInspection(target, true, "Routine safety check completed.");
    }

    /**
     * Inspects an object in one step: the object is closed, the result is recorded and the
     * object is reopened.
     *
     * <p>This is the method the assignment describes as
     * {@code staff.performInspection(somethingThatCanBeInspected)}: because its parameter
     * is the {@link Inspectable} interface, the very same call inspects a ride and a
     * toilet.</p>
     *
     * @param target the object to inspect, must not be null
     * @param passed {@code true} when the object passed the inspection
     * @param notes  a short note explaining the result, must not be blank
     * @return the inspection record that was stored on the object
     * @throws IllegalArgumentException when the target is null or the note is invalid
     */
    public InspectionResult performInspection(Inspectable target, boolean passed, String notes) {
        beginInspection(target);
        return completeInspection(target, passed, notes);
    }

    /**
     * Returns the kind of person, used by the printed representation.
     *
     * @return the constant {@code "Staff"}
     */
    @Override
    public String getPersonType() {
        return "Staff";
    }

    /**
     * Returns the staff-specific detail lines shown by {@link ParkPerson#toString()}.
     *
     * @return the job title, department, certification, years of service and inspections done
     */
    @Override
    protected String getRoleSpecificDetails() {
        String details = detailLine("Job title", jobTitle);
        details = details + detailLine("Department", department);
        details = details + detailLine("Certification", "level " + certificationLevel + " of "
                + MAX_CERTIFICATION_LEVEL);
        details = details + detailLine("Years of service", Integer.valueOf(yearsOfService));
        details = details + detailLine("Inspections done",
                Integer.valueOf(inspectionsCarriedOut.size()));
        return details;
    }

    /**
     * Rejects a null inspection target before any log line is printed.
     *
     * @param target the target to check
     * @throws IllegalArgumentException when the target is null
     */
    private static void requireInspectable(Inspectable target) {
        if (target == null) {
            throw new IllegalArgumentException("An inspection target is required.");
        }
    }
}
