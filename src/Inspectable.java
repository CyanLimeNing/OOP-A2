/**
 * The reusable contract for "something a staff member can inspect".
 *
 * <p>The park contains rides, and it also contains toilets (and in the future car parks
 * and first-aid stations) that must be inspected for safety. These things have no common
 * ancestor: a {@link Toilet} is not an {@link Attraction} and shares none of its state. An
 * interface is Java's mechanism for a contract that otherwise unrelated classes can
 * honour. Because {@link Staff#performInspection(Inspectable)} accepts this interface,
 * the same method works for a ride and for a toilet, and new inspectable things can be
 * added later without changing the staff class.</p>
 *
 * <p><strong>What belongs here.</strong> Only behaviour that every inspectable thing can
 * perform, whatever it is: reporting a readable label and its current status, being
 * closed while an inspection is underway and reopened afterwards, and recording the
 * inspection result. Attraction-specific behaviour - waiting lines, service history,
 * running a cycle, operators - deliberately does not appear here, because a toilet must
 * honour exactly the same contract as a ride.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Returns a readable description of this object, used in inspection records and logs.
     *
     * <p>The description includes the identifier, so a log line or an inspection record can
     * always be traced back to the exact object it is about.</p>
     *
     * @return for example {@code "Ride \"Rainbow Chaser\" (ID 101)"}
     */
    String getInspectionLabel();

    /**
     * Tells whether this object is currently closed because an inspection is underway.
     *
     * @return {@code true} while the object is closed for inspection
     */
    boolean isClosedForInspection();

    /**
     * Closes this object while an inspection begins and reports the new state.
     *
     * <p>Implementations must print a log line, because closing an object changes its
     * state and the console is the only window into the running system.</p>
     *
     * @param inspectorName the name of the staff member carrying out the inspection
     */
    void beginInspection(String inspectorName);

    /**
     * Records the result of the inspection and reopens this object.
     *
     * <p>Implementations must print a log line describing the recorded result and the
     * reopened state.</p>
     *
     * @param result the completed inspection record, must not be null
     */
    void completeInspection(InspectionResult result);

    /**
     * Returns the most recent inspection result.
     *
     * @return the latest result, or {@code null} when this object has never been inspected
     */
    InspectionResult getLastInspectionResult();

    /**
     * Reports the current operational status of this object.
     *
     * @return for example {@code "Ride \"Rainbow Chaser\" (ID 101) status: OPEN | last inspection: none"}
     */
    String reportStatus();
}
