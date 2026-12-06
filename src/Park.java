import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The park manager: it holds every attraction and answers the questions management asks
 * about all of them together (Part 6), and it owns the single park-wide total of served
 * visitors that the concurrent run updates (Part 8).
 *
 * <p><strong>Why {@code LinkedHashMap<String, Attraction>}.</strong> The identifier of an
 * attraction is its key, so a lookup by identifier is a single hash-based step instead of a
 * search through every attraction. {@code HashMap} would give the same lookup performance;
 * the {@code LinkedHashMap} subclass is used because it additionally keeps the attractions
 * in the order they were registered, which makes every printed report deterministic and
 * readable.</p>
 *
 * <p><strong>Seats versus distinct visitors.</strong> A park report needs two different
 * counts. The number of "seats" served is the sum of the sizes of each attraction's service
 * history - the same visitor attending three times occupies three seats. The number of
 * distinct visitors is the size of a {@link HashSet} into which every history entry is
 * inserted - because {@link Visitor#equals(Object)} compares identifiers, the same person
 * is only ever counted once.</p>
 *
 * <p><strong>The shared total.</strong> Part 8 runs attractions on several threads. A plain
 * {@code int +=} is not atomic: two threads can read the old value, add to it and write back
 * at the same time, losing one of the additions. The park therefore exposes
 * {@link #recordServedVisitors(int)} and {@link #getTotalVisitorsServed()} as
 * {@code synchronized} methods, which makes every update and every read mutually exclusive
 * and the final total always correct.</p>
 *
 * @author Shuhang Zhang
 * @version 1.1
 */
public final class Park {

    /**
     * Every attraction in the park, keyed by its numeric identifier. The map keeps the
     * registration order, so reports are printed in a stable order.
     */
    private final Map<String, Attraction> attractions = new LinkedHashMap<String, Attraction>();

    /** Park-wide total of visitors served, shared by all attraction threads (Part 8). */
    private int totalVisitorsServed;

    /**
     * Creates an empty park.
     *
     * <p>The map and the shared counter start empty; there is nothing to initialise
     * explicitly, and the constructor is written out so its behaviour is documented.</p>
     */
    public Park() {
        // An empty park: no attractions registered and no visitors served yet.
    }

    /**
     * Registers an attraction with the park.
     *
     * <p>Identifiers must be unique: a park that held two attractions with the same
     * identifier could not look one of them up reliably, so the second registration is
     * refused with a clear message instead of silently overwriting the first.</p>
     *
     * @param attraction the attraction to add, must not be null
     * @return {@code true} when the attraction was registered, {@code false} when its
     *         identifier is already in use
     * @throws IllegalArgumentException when the attraction is null
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Cannot register a null attraction.");
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[park] Registration refused: an attraction with ID "
                    + attraction.getId() + " is already registered in the park.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("[park] Registered " + attraction.getLabel() + " in the park; the park "
                + "now holds " + attractions.size() + " attraction(s).");
        return true;
    }

    /**
     * Looks an attraction up directly by its identifier.
     *
     * <p>The lookup is a single step: the identifier is the key of the map, so no loop over
     * the park is needed. The result of every lookup is logged, including a lookup that
     * finds nothing.</p>
     *
     * @param id the identifier to look for, must not be null
     * @return the matching attraction, or {@code null} when the park has no attraction with
     *         that identifier
     * @throws IllegalArgumentException when the identifier is null
     */
    public Attraction findAttractionById(String id) {
        if (id == null) {
            throw new IllegalArgumentException("An attraction ID is required for a lookup.");
        }
        String trimmed = id.trim();
        Attraction found = attractions.get(trimmed);
        if (found == null) {
            System.out.println("[park] Lookup for ID " + trimmed + ": no attraction found.");
        } else {
            System.out.println("[park] Lookup for ID " + trimmed + ": found " + found.getLabel()
                    + ".");
        }
        return found;
    }

    /**
     * Returns every registered attraction, in registration order.
     *
     * @return an independent list of the park's attractions
     */
    public List<Attraction> getAttractions() {
        return new ArrayList<Attraction>(attractions.values());
    }

    /**
     * Returns the number of registered attractions.
     *
     * @return the attraction count
     */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Tells whether an attraction with the given identifier is registered.
     *
     * @param id the identifier to check, must not be null
     * @return {@code true} when the park holds an attraction with that identifier
     * @throws IllegalArgumentException when the identifier is null
     */
    public boolean containsAttraction(String id) {
        if (id == null) {
            throw new IllegalArgumentException("An attraction ID is required.");
        }
        return attractions.containsKey(id.trim());
    }

    /**
     * Reports how many "seats" each attraction has served, then the park total (Part 6).
     *
     * <p>A visitor who was served twice counts twice here, because the service history
     * records every visit separately.</p>
     */
    public void reportSeatsPerAttraction() {
        System.out.println("[park] Seats served per attraction (a repeat visit counts as another seat):");
        int totalSeats = 0;
        for (Attraction attraction : attractions.values()) {
            System.out.println("        [" + attraction.getZone() + "] " + attraction.getLabel()
                    + ": " + attraction.getServedSeatCount() + " seat(s)");
            totalSeats = totalSeats + attraction.getServedSeatCount();
        }
        System.out.println("[park] Total seats served across the park: " + totalSeats + ".");
    }

    /**
     * Reports how many seats each themed park zone has served (Part 6).
     *
     * <p>The zone names are collected into a {@link LinkedHashMap}, so the report follows the
     * order in which the zones first appear in the park, and each attraction's seat count is
     * added to its zone's total. This is the kind of summary a park manager reads to see which
     * area is carrying the day.</p>
     */
    public void reportSeatsByZone() {
        Map<String, Integer> seatsByZone = new LinkedHashMap<String, Integer>();
        for (Attraction attraction : attractions.values()) {
            Integer current = seatsByZone.get(attraction.getZone());
            int seats = attraction.getServedSeatCount();
            seatsByZone.put(attraction.getZone(),
                    Integer.valueOf(current == null ? seats : current.intValue() + seats));
        }
        System.out.println("[park] Seats served per park zone (a repeat visit counts as another "
                + "seat):");
        if (seatsByZone.isEmpty()) {
            System.out.println("        (no attractions are registered)");
        }
        for (Map.Entry<String, Integer> entry : seatsByZone.entrySet()) {
            System.out.println("        " + entry.getKey() + ": " + entry.getValue() + " seat(s)");
        }
        System.out.println("[park] Total seats across all zones: " + getTotalSeatsServed() + ".");
    }

    /**
     * Reports the attraction that has served the most seats (Part 6).
     *
     * <p>{@link Collections#max} with an anonymous {@link Comparator} picks the busiest
     * attraction; the comparator breaks a tie by identifier, so the reported winner is
     * deterministic even when two attractions have served the same number of seats.</p>
     */
    public void reportBusiestAttraction() {
        if (attractions.isEmpty()) {
            System.out.println("[park] No attraction is registered yet, so there is no busiest "
                    + "attraction.");
            return;
        }
        Attraction busiest = Collections.max(attractions.values(),
                new Comparator<Attraction>() {
                    /**
                     * Compares two attractions by seats served, with the identifier as a
                     * deterministic tie-breaker.
                     *
                     * @param first  the first attraction to compare
                     * @param second the second attraction to compare
                     * @return a negative number when the first has served fewer seats, zero when
                     *         they are equal, a positive number otherwise
                     */
                    @Override
                    public int compare(Attraction first, Attraction second) {
                        int bySeats = first.getServedSeatCount() - second.getServedSeatCount();
                        if (bySeats != 0) {
                            return bySeats;
                        }
                        // Equal seats: the identifier decides so the result is repeatable.
                        return first.getId().compareTo(second.getId());
                    }
                });
        System.out.println("[park] Busiest attraction: " + busiest.getLabel() + " with "
                + busiest.getServedSeatCount() + " seat(s) served.");
    }

    /**
     * Reports every waiting line and its estimated wait in whole minutes (Part 6).
     *
     * <p>The estimate comes from {@link Attraction#getEstimatedWaitMinutes()}, which divides
     * the line into batches and multiplies by the attraction's service length. The report also
     * gives the total number of waiting guests and the average estimate across the lines that
     * actually have guests in them, which is the figure a duty manager would glance at.</p>
     */
    public void reportWaitTimes() {
        System.out.println("[park] Waiting lines and estimated waits (whole minutes):");
        int totalWaiting = 0;
        int totalEstimate = 0;
        int busyLines = 0;
        for (Attraction attraction : attractions.values()) {
            int waiting = attraction.getWaitingCount();
            int estimate = attraction.getEstimatedWaitMinutes();
            totalWaiting = totalWaiting + waiting;
            System.out.println("        " + attraction.getLabel() + ": " + waiting
                    + " waiting, about " + estimate + " minute(s)");
            if (waiting > 0) {
                totalEstimate = totalEstimate + estimate;
                busyLines++;
            }
        }
        int averageEstimate = busyLines == 0 ? 0 : totalEstimate / busyLines;
        System.out.println("[park] Total waiting visitors: " + totalWaiting
                + "; average estimated wait across busy lines: " + averageEstimate
                + " minute(s).");
    }

    /**
     * Counts the distinct visitors the park has admitted across all its attractions
     * (Part 6).
     *
     * <p>Every history entry of every attraction is added to a {@link HashSet}. A visitor
     * who attended several attractions - or the same attraction several times - is inserted
     * more than once but stored once, because {@link Visitor#equals(Object)} and
     * {@link Visitor#hashCode()} identify a visitor by its identifier.</p>
     *
     * @return the number of distinct visitors
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinctVisitors = new HashSet<Visitor>();
        for (Attraction attraction : attractions.values()) {
            for (Visitor visitor : attraction.getServiceHistory()) {
                distinctVisitors.add(visitor);
            }
        }
        System.out.println("[park] Distinct visitors admitted across all attractions: "
                + distinctVisitors.size() + " (a visitor who attended several times counts once).");
        return distinctVisitors.size();
    }

    /**
     * Returns the total number of seats served across the whole park.
     *
     * @return the sum of every attraction's service history size
     */
    public int getTotalSeatsServed() {
        int totalSeats = 0;
        for (Attraction attraction : attractions.values()) {
            totalSeats = totalSeats + attraction.getServedSeatCount();
        }
        return totalSeats;
    }

    /**
     * Adds served visitors to the park-wide total (Part 8).
     *
     * <p>The method is {@code synchronized}, so even when several attraction threads call
     * it at the same moment the increments cannot interleave and lose a count. This is the
     * mechanism that keeps the final total correct. It is package-private on purpose: it is
     * the update hook used by {@link AttractionRunTask}, not part of the public model API, so
     * ordinary client code cannot inflate the shared total.</p>
     *
     * @param visitorsServed the number of visitors served since the previous update, must
     *                       not be negative
     * @throws IllegalArgumentException when the value is negative
     */
    synchronized void recordServedVisitors(int visitorsServed) {
        if (visitorsServed < 0) {
            throw new IllegalArgumentException("Served visitors must not be negative, but was: "
                    + visitorsServed + ".");
        }
        totalVisitorsServed = totalVisitorsServed + visitorsServed;
        System.out.println("[park] Park-wide served total increased by " + visitorsServed
                + " and is now " + totalVisitorsServed + ".");
    }

    /**
     * Returns the park-wide total of visitors served.
     *
     * <p>Reading is synchronized as well so a thread never observes a half-finished update
     * made by another thread.</p>
     *
     * @return the shared total
     */
    public synchronized int getTotalVisitorsServed() {
        return totalVisitorsServed;
    }
}
