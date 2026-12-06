import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract base class for everything in the park that visitors queue for and that serves
 * them in cycles: {@link Ride} and {@link Show}.
 *
 * <p>This class owns the machinery both kinds of attraction share, so it is written once
 * and used by both:</p>
 *
 * <ul>
 *   <li>a numeric-only identifier and a name, which Part 6 uses to look an attraction up;</li>
 *   <li>the waiting line, a {@link Queue} backed by a {@link LinkedList} (Part 3);</li>
 *   <li>the service history, an {@link ArrayList} that may hold the same visitor several
 *       times (Part 4);</li>
 *   <li>the operator - the {@link Staff} member who runs the attraction, or {@code null}
 *       when nobody is assigned (Part 2 and Part 5);</li>
 *   <li>the number of visitors served per cycle and the number of cycles run so far
 *       (Part 5).</li>
 * </ul>
 *
 * <p><strong>Why this class is abstract.</strong> A generic attraction that is neither a
 * ride nor a show has no place in the park, so {@code new Attraction(...)} must not be
 * possible. The class is abstract, and two of its methods are abstract: each concrete type
 * supplies its own type name and its own rule for whether a cycle may run.</p>
 *
 * <p><strong>The template method.</strong> {@link #runCycle()} is the shared algorithm:
 * ask {@link #refusalReason()} whether a cycle may run, and if it may, take visitors from
 * the front of the queue, move them into the history, count the cycle and print what
 * happened. Each subclass supplies only the rule that differs, so the shared steps are
 * still written exactly once. This is the design that lets a ride refuse an empty queue
 * while a show performs to an empty house, without duplicating the serving logic.</p>
 *
 * <p><strong>Threading.</strong> An attraction is not internally synchronized: one
 * attraction is driven by one thread in Part 8. The park-wide total that several threads
 * share is synchronized in {@link Park} instead.</p>
 *
 * @author Shuhang Zhang
 * @version 1.2
 */
public abstract class Attraction {

    /** Smallest accepted number of visitors served per cycle. */
    public static final int MIN_VISITORS_PER_CYCLE = 1;

    /** Largest accepted number of visitors served per cycle. */
    public static final int MAX_VISITORS_PER_CYCLE = 500;

    /** Park zone used when a caller does not supply one. */
    public static final String DEFAULT_ZONE = "Main Park";

    /** Numeric-only identifier of the attraction. */
    private final String id;

    /** Name of the attraction. */
    private final String name;

    /** The themed zone of the park this attraction stands in, for example "Adventure Zone". */
    private final String zone;

    /** Number of visitors this attraction takes from the line in one cycle. */
    private final int visitorsPerCycle;

    /**
     * Visitors waiting to be served, oldest arrival first. A {@link LinkedList} implements
     * {@link Queue} with constant-time add-at-the-tail and remove-from-the-head, which is
     * exactly FIFO behaviour with no size limit.
     */
    private final Queue<Visitor> waitingLine = new LinkedList<Visitor>();

    /**
     * Every visitor this attraction has served, in the order they were served. An
     * {@link ArrayList} grows without a fixed limit and allows the same visitor to be
     * recorded several times, which is what the assignment requires.
     */
    private final List<Visitor> serviceHistory = new ArrayList<Visitor>();

    /** Staff member who operates this attraction, or {@code null} when none is assigned. */
    private Staff operator;

    /** Number of cycles this attraction has completed during the day. */
    private int cyclesCompleted;

    /**
     * Convenience constructor for an attraction in the default park zone.
     *
     * @param id               numeric-only identifier, must not be null or blank
     * @param name             name of the attraction, must not be null or blank
     * @param visitorsPerCycle number of visitors served in one cycle, between
     *                         {@link #MIN_VISITORS_PER_CYCLE} and
     *                         {@link #MAX_VISITORS_PER_CYCLE}
     * @throws IllegalArgumentException when an argument is invalid
     */
    protected Attraction(String id, String name, int visitorsPerCycle) {
        this(id, name, visitorsPerCycle, DEFAULT_ZONE);
    }

    /**
     * Full constructor.
     *
     * @param id               numeric-only identifier, must not be null or blank
     * @param name             name of the attraction, must not be null or blank
     * @param visitorsPerCycle number of visitors served in one cycle, between
     *                         {@link #MIN_VISITORS_PER_CYCLE} and
     *                         {@link #MAX_VISITORS_PER_CYCLE}
     * @param zone             the themed park zone the attraction stands in, must not be blank
     * @throws IllegalArgumentException when an argument is invalid
     */
    protected Attraction(String id, String name, int visitorsPerCycle, String zone) {
        this.id = ParkValidation.requireNumericId(id, "Attraction ID");
        this.name = ParkValidation.requireText(name, "Attraction name");
        this.visitorsPerCycle = ParkValidation.requireRange(visitorsPerCycle,
                MIN_VISITORS_PER_CYCLE, MAX_VISITORS_PER_CYCLE, "Visitors per cycle");
        this.zone = ParkValidation.requireText(zone, "Park zone");
    }

    /**
     * Returns the numeric-only identifier of this attraction.
     *
     * @return the identifier
     */
    public final String getId() {
        return id;
    }

    /**
     * Returns the name of this attraction.
     *
     * @return the name
     */
    public final String getName() {
        return name;
    }

    /**
     * Returns the themed zone of the park this attraction stands in.
     *
     * @return the zone, for example {@code "Adventure Zone"}
     */
    public final String getZone() {
        return zone;
    }

    /**
     * Returns the number of visitors this attraction serves in one cycle.
     *
     * @return the batch size
     */
    public final int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    /**
     * Returns the number of cycles this attraction has completed.
     *
     * @return the completed cycle count
     */
    public final int getCyclesCompleted() {
        return cyclesCompleted;
    }

    /**
     * Returns a readable label used in log messages and printed reports.
     *
     * @return for example {@code "Ride \"Rainbow Chaser\" (ID 101)"}
     */
    public final String getLabel() {
        return getAttractionType() + " \"" + name + "\" (ID " + id + ")";
    }

    /**
     * Returns the operator of this attraction.
     *
     * @return the assigned staff member, or {@code null} when nobody is assigned
     */
    public final Staff getOperator() {
        return operator;
    }

    /**
     * Tells whether an operator is currently assigned.
     *
     * @return {@code true} when this attraction has an operator
     */
    public final boolean hasOperator() {
        return operator != null;
    }

    /**
     * Assigns a staff member as the operator of this attraction.
     *
     * <p>A staff member can operate more than one attraction during the day, so the same
     * object may be assigned to several attractions. Assigning while somebody else already
     * operates the attraction replaces the previous operator and logs that replacement.</p>
     *
     * @param staff the staff member who will operate this attraction, must not be null
     * @throws IllegalArgumentException when the staff member is null
     */
    public final void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Cannot assign a null operator.");
        }
        if (operator != null) {
            System.out.println("[operator] " + operator.getName() + " (ID " + operator.getId()
                    + ") is replaced as operator of " + getLabel() + " by " + staff.getName()
                    + " (ID " + staff.getId() + ").");
        }
        operator = staff;
        System.out.println("[operator] " + staff.getName() + " (ID " + staff.getId()
                + ", " + staff.getJobTitle() + ") is now operating " + getLabel() + ".");
    }

    /**
     * Removes the current operator, if there is one.
     *
     * @return {@code true} when an operator was removed, {@code false} when there was none
     */
    public final boolean removeOperator() {
        if (operator == null) {
            System.out.println("[operator] There is no operator to remove from " + getLabel() + ".");
            return false;
        }
        Staff removed = operator;
        operator = null;
        System.out.println("[operator] " + removed.getName() + " (ID " + removed.getId()
                + ") is no longer operating " + getLabel() + ".");
        return true;
    }

    /**
     * Adds a visitor to the end of the waiting line (Part 3).
     *
     * <p>The line has no fixed capacity: a {@link LinkedList} grows as needed. A visitor
     * who has been served before may join again, because a guest may ride several times
     * during the day.</p>
     *
     * <p>Before the visitor is added, {@link #admissionRefusal(Visitor)} is asked whether the
     * attraction will admit them. The default answer is always {@code null} (admitted), but a
     * subclass can apply a real-world eligibility rule; a ride, for example, refuses guests
     * below its minimum height. A refusal is logged and the visitor is not added.</p>
     *
     * @param visitor the visitor joining the line, must not be null
     * @return {@code true} when the visitor was added, {@code false} when the attraction
     *         refused admission
     * @throws IllegalArgumentException when the visitor is null
     */
    public final boolean addVisitorToWaitingLine(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot add a null visitor to the waiting line.");
        }
        String refusal = admissionRefusal(visitor);
        if (refusal != null) {
            System.out.println("[queue] " + visitor.getName() + " (ID " + visitor.getId()
                    + ") cannot join the line for " + getLabel() + ": " + refusal);
            return false;
        }
        waitingLine.offer(visitor);
        System.out.println("[queue] " + visitor.getName() + " (ID " + visitor.getId()
                + ") joined the line for " + getLabel() + "; now waiting: " + waitingLine.size()
                + " (position " + waitingLine.size() + ").");
        return true;
    }

    /**
     * Tells whether this attraction will admit a visitor to its waiting line.
     *
     * <p>The default is to admit everybody: a show, for instance, has no physical restriction
     * beyond its operator. A concrete attraction overrides this hook to apply a real-world
     * rule; a ride refuses a guest who is shorter than its minimum height, which mirrors
     * measuring guests at the entrance and turning them away before they queue.</p>
     *
     * @param visitor the visitor to check, must not be null
     * @return {@code null} when the visitor may join the line, otherwise a readable reason for
     *         the refusal
     */
    protected String admissionRefusal(Visitor visitor) {
        return null;
    }

    /**
     * Removes and returns the visitor who should be served next: the one who has waited
     * longest (Part 3).
     *
     * <p>The console message reports who was taken and how many visitors remain. When the
     * line is empty the operation fails, says so, and returns {@code null} instead of
     * throwing an exception, so the caller can report the failure.</p>
     *
     * @return the visitor at the front of the line, or {@code null} when the line is empty
     */
    public final Visitor removeNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[queue] Cannot take the next visitor: the waiting line for "
                    + getLabel() + " is empty.");
            return null;
        }
        System.out.println("[queue] Next visitor to be served at " + getLabel() + ": "
                + next.getName() + " (ID " + next.getId() + "); still waiting: "
                + waitingLine.size() + ".");
        return next;
    }

    /**
     * Prints every waiting visitor in the order in which they joined the line (Part 3),
     * followed by the estimated wait for a guest joining the back of the line.
     */
    public final void displayWaitingLine() {
        System.out.println("[queue] Waiting line for " + getLabel() + " - " + waitingLine.size()
                + " visitor(s), first to last:");
        if (waitingLine.isEmpty()) {
            System.out.println("        (no visitors are waiting)");
        } else {
            int position = 1;
            for (Visitor visitor : waitingLine) {
                System.out.println("        " + position + ". " + visitor.getName() + " (ID "
                        + visitor.getId() + ", age " + visitor.getAge() + ", "
                        + visitor.getHeightCm() + " cm)");
                position++;
            }
        }
        System.out.println("[queue] Estimated wait for a guest joining now: "
                + getEstimatedWaitMinutes() + " minute(s).");
    }

    /**
     * Records that this attraction served a visitor (Part 4).
     *
     * <p>The same visitor may be recorded several times, once per visit, and the history
     * has no fixed size.</p>
     *
     * @param visitor the visitor who was served, must not be null
     * @throws IllegalArgumentException when the visitor is null
     */
    public final void recordVisitorInHistory(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot record a null visitor in the history.");
        }
        serviceHistory.add(visitor);
        System.out.println("[history] " + visitor.getName() + " (ID " + visitor.getId()
                + ") was recorded as served by " + getLabel() + "; history now holds "
                + serviceHistory.size() + " visit(s).");
    }

    /**
     * Tells whether this attraction has already served a particular visitor (Part 4).
     *
     * <p>The check uses {@link Visitor#equals(Object)}, which compares identifiers, so a
     * different object describing the same person is still recognised.</p>
     *
     * @param visitor the visitor to look for, must not be null
     * @return {@code true} when the history contains that visitor
     * @throws IllegalArgumentException when the visitor is null
     */
    public final boolean hasServedVisitor(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("A visitor is required to search the history.");
        }
        boolean served = serviceHistory.contains(visitor);
        System.out.println("[history] Has " + getLabel() + " served " + visitor.getName()
                + " (ID " + visitor.getId() + ")? " + (served ? "Yes." : "No."));
        return served;
    }

    /**
     * Reports how many visits this attraction has served so far (Part 4).
     *
     * @return the number of entries in the service history
     */
    public final int reportHistoryCount() {
        System.out.println("[history] Service history of " + getLabel() + " contains "
                + serviceHistory.size() + " visit(s).");
        return serviceHistory.size();
    }

    /**
     * Prints the whole service history in the order the visits happened, keeping repeated
     * visits (Part 4).
     */
    public final void displayServiceHistory() {
        printHistory(serviceHistory, "in the order the visits happened");
    }

    /**
     * Prints the service history ordered by visitor age, youngest first (Part 4).
     *
     * <p>The sort reuses the natural ordering of {@link Visitor}, the ordering implemented
     * in Part 1 through {@link Comparable}.</p>
     */
    public final void displayServiceHistoryByAge() {
        List<Visitor> ordered = new ArrayList<Visitor>(serviceHistory);
        Collections.sort(ordered);
        printHistory(ordered, "ordered by visitor age, youngest first");
    }

    /**
     * Prints the service history ordered by two pieces of visitor information: name first,
     * and the ticket type as the tie-breaker when two visitors share a name (Part 4).
     *
     * <p>This order is independent of age, which is why it cannot reuse the natural
     * ordering from {@link Visitor}; it uses a {@link Comparator} supplied to
     * {@link Collections#sort(List, Comparator)} instead. The comparator is written as an
     * anonymous inner class because a lambda expression is outside the concepts covered by
     * the unit.</p>
     */
    public final void displayServiceHistoryByNameAndTicket() {
        List<Visitor> ordered = new ArrayList<Visitor>(serviceHistory);
        Collections.sort(ordered, new Comparator<Visitor>() {
            /**
             * Compares two visitors by name first and by ticket type when the names are
             * equal, with the identifier as the final tie-breaker.
             *
             * @param first  the first visitor to compare
             * @param second the second visitor to compare
             * @return a negative number when the first visitor should come first, zero when
             *         they compare equal, a positive number otherwise
             */
            @Override
            public int compare(Visitor first, Visitor second) {
                // Primary key: the visitor's name.
                int byName = first.getName().compareTo(second.getName());
                if (byName != 0) {
                    return byName;
                }
                // Secondary key: the ticket type decides between visitors with the same name.
                int byTicket = first.getTicketType().compareTo(second.getTicketType());
                if (byTicket != 0) {
                    return byTicket;
                }
                // Final tie-breaker so the order is total and repeatable.
                return first.getId().compareTo(second.getId());
            }
        });
        printHistory(ordered, "ordered by name, then ticket type");
    }

    /**
     * Returns a snapshot of the visitors currently waiting, in arrival order.
     *
     * @return an unmodifiable list of the waiting visitors, first to last
     */
    public final List<Visitor> getWaitingVisitors() {
        return Collections.unmodifiableList(new ArrayList<Visitor>(waitingLine));
    }

    /**
     * Returns a snapshot of the visitors this attraction has served, in service order.
     *
     * @return an unmodifiable list of the history entries, first served first
     */
    public final List<Visitor> getServiceHistory() {
        return Collections.unmodifiableList(new ArrayList<Visitor>(serviceHistory));
    }

    /**
     * Returns the number of visitors currently waiting.
     *
     * @return the waiting line size
     */
    public final int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Estimates how long a guest joining the back of the line would wait, in whole minutes.
     *
     * <p>The estimate is the kind of figure a park information board shows: the waiting line
     * is split into batches of {@link #getVisitorsPerCycle()} visitors, every batch needs one
     * service cycle, and a cycle takes {@link #getServiceLengthMinutes()} minutes. It is an
     * estimate because it assumes the attraction keeps running normally (with an operator, not
     * closed for inspection) and because a real park would also allow for loading and cleaning
     * time.</p>
     *
     * @return the estimated wait in whole minutes, zero when nobody is waiting
     */
    public final int getEstimatedWaitMinutes() {
        if (waitingLine.isEmpty()) {
            return 0;
        }
        // Ceiling division: a partly filled batch still needs one whole cycle.
        int batches = (waitingLine.size() + visitorsPerCycle - 1) / visitorsPerCycle;
        return batches * getServiceLengthMinutes();
    }

    /**
     * Returns the number of "seats" this attraction has served.
     *
     * <p>This is the size of the service history: a visitor who was served twice counts
     * twice, exactly as Part 6 requires for the per-attraction seat report.</p>
     *
     * @return the number of recorded visits
     */
    public final int getServedSeatCount() {
        return serviceHistory.size();
    }

    /**
     * Runs one serving cycle (Part 5).
     *
     * <p>This is the shared template method. It first asks the concrete attraction for the
     * reason it cannot run - {@link #refusalReason()} - and prints that reason if there is
     * one. Otherwise it repeatedly takes the next visitor from the front of the queue and
     * records that visit, up to the attraction's batch size, then increments the cycle
     * counter and prints a summary. A cycle that serves nobody still counts when the
     * attraction allows it (that is how a show performs to an empty house); whether it is
     * allowed is entirely the subclass's decision.</p>
     *
     * @return the number of visitors taken from the waiting line in this cycle
     */
    public final int runCycle() {
        String refusal = refusalReason();
        if (refusal != null) {
            System.out.println("[cycle] " + getLabel() + " refused to run: " + refusal);
            return 0;
        }
        int served = 0;
        while (served < visitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor next = removeNextVisitor();
            if (next == null) {
                // Defensive: the queue was non-empty before removeNextVisitor.
                break;
            }
            recordVisitorInHistory(next);
            served++;
        }
        cyclesCompleted++;
        String summary = "[cycle] " + getLabel() + " completed cycle " + cyclesCompleted
                + " with " + served + " visitor(s) taken from the line.";
        if (served == 0) {
            summary = summary + " Nobody was waiting, but this attraction counts an empty cycle.";
        }
        System.out.println(summary);
        return served;
    }

    /**
     * Restores the cycle counter when a park is loaded from a backup (Part 7).
     *
     * <p>A normal session only increases the counter through {@link #runCycle()}; this
     * method exists so that restoring a saved park also restores how many cycles it had
     * already run. It is package-private on purpose: it is a restore hook for
     * {@link ParkStorage}, not part of the public model API, so ordinary client code has no
     * way to set an arbitrary cycle count. It still refuses an impossible value.</p>
     *
     * @param cycles the number of cycles already completed, must not be negative
     * @throws IllegalArgumentException when the value is negative
     */
    final void restoreCyclesCompleted(int cycles) {
        if (cycles < 0) {
            throw new IllegalArgumentException("Cycles completed must not be negative, but was: "
                    + cycles + ".");
        }
        this.cyclesCompleted = cycles;
        System.out.println("[restore] Cycle count of " + getLabel() + " restored to " + cycles + ".");
    }

    /**
     * Returns how many whole minutes one service cycle of this attraction takes.
     *
     * <p>A ride's cycle lasts its ride duration; a show's cycle lasts its performance. The
     * value is used to estimate how long a queuing guest will wait.</p>
     *
     * @return the length of one service cycle in whole minutes, at least one
     */
    protected abstract int getServiceLengthMinutes();

    /**
     * Returns the type name of this attraction, for example {@code "Ride"}.
     *
     * @return the concrete attraction type
     */
    protected abstract String getAttractionType();

    /**
     * Returns the attraction-specific details shown by {@link #toString()}.
     *
     * @return the type-specific detail lines, each already indented and terminated
     */
    protected abstract String getAttractionSpecificDetails();

    /**
     * Returns the reason this attraction cannot run a cycle right now, or {@code null} when
     * it can run.
     *
     * <p>This is the one piece of the cycle rule that differs between a ride and a show,
     * and the only abstract part of the shared algorithm: a ride refuses when there is no
     * operator, when it is closed for inspection or when nobody is waiting, while a show
     * only needs an operator.</p>
     *
     * @return a readable refusal reason, or {@code null} when a cycle may run
     */
    protected abstract String refusalReason();

    /**
     * Returns a complete, readable description of this attraction.
     *
     * @return a multi-line description including the shared state and the specific details
     */
    @Override
    public final String toString() {
        String description = "[" + getAttractionType() + "] " + name + " (ID " + id + ")"
                + System.lineSeparator();
        description = description + detailLine("Park zone", zone);
        description = description + detailLine("Visitors per cycle",
                Integer.valueOf(visitorsPerCycle));
        description = description + detailLine("Operator", operator == null
                ? "none assigned" : operator.getName() + " (ID " + operator.getId() + ")");
        description = description + detailLine("Waiting line", Integer.valueOf(waitingLine.size()));
        description = description + detailLine("Served seats",
                Integer.valueOf(serviceHistory.size()));
        description = description + detailLine("Cycles completed",
                Integer.valueOf(cyclesCompleted));
        description = description + getAttractionSpecificDetails();
        // The detail lines each end with a line separator; drop the final one so printing the
        // attraction with println does not leave an empty line behind.
        return ParkText.trimTrailingLineSeparator(description);
    }

    /**
     * Builds one alignment-consistent detail line used by {@link #toString()} and by the
     * concrete attractions.
     *
     * <p>The layout itself lives in {@link ParkText}, so every printable class of the model
     * aligns its detail lines the same way.</p>
     *
     * @param label the left-hand label of the line
     * @param value the value of the line, may be null
     * @return the formatted line, indented and terminated with the platform line separator
     */
    protected final String detailLine(String label, Object value) {
        return ParkText.detailLine(label, value);
    }

    /**
     * Prints one list of history entries with a heading and a numbered body.
     *
     * @param visitors    the entries to print, in the order they should appear
     * @param description how this particular ordering should be described
     */
    private void printHistory(List<Visitor> visitors, String description) {
        System.out.println("[history] Service history of " + getLabel() + ", " + description
                + " - " + visitors.size() + " entry/entries:");
        if (visitors.isEmpty()) {
            System.out.println("        (nobody has been served yet)");
            return;
        }
        int position = 1;
        for (Visitor visitor : visitors) {
            System.out.println("        " + position + ". " + visitor.getName() + " (ID "
                    + visitor.getId() + ", age " + visitor.getAge() + ", ticket "
                    + visitor.getTicketType() + ", " + visitor.getHeightCm() + " cm)");
            position++;
        }
    }
}
