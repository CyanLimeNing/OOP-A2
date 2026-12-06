import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entry point and scripted demonstration of Assignment 2: the theme park attraction and
 * visitor management system.
 *
 * <p>The project is deliberately a skeleton, exactly as the assessment asks: there is no
 * user interface and no menu, and no real staff member or visitor ever interacts with it.
 * This class creates the objects of the system, drives them through a single day's
 * operation, and prints the result of every step. Because the console is the only window
 * into the running system, every method that changes state also logs what it did; this
 * class only adds section headings and fixtures on top of those logs.</p>
 *
 * <p>{@link #main(String[])} is split into <strong>eight commented parts</strong>, one per
 * part of the assignment. Each part builds its own small set of objects, so the
 * demonstration of one part does not depend on the state left behind by another and each
 * part can be read (or marked) on its own.</p>
 *
 * <p>Part 7 needs one extra file: the backup produced by the save step is read back into a
 * fresh park, and two failure cases are demonstrated with a missing file and with a
 * deliberately corrupted copy. The temporary corrupted copy is deleted again at the end.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class AssignmentTwo {

    /** Wide separator printed around a part of the demonstration. */
    private static final String SEPARATOR = repeat('=', 100);

    /** Narrow separator printed inside a part. */
    private static final String SECTION_SEPARATOR = repeat('-', 100);

    /**
     * File written and then read back by the Part 7 demonstration. The name is taken from the
     * storage class, so the demonstration and the storage layer can never disagree about the
     * default backup file.
     */
    private static final String BACKUP_FILE_NAME = ParkStorage.DEFAULT_BACKUP_FILE_NAME;

    /** Copy of the backup with four deliberately broken lines, used by Part 7. */
    private static final String CORRUPTED_BACKUP_FILE_NAME = "park_backup_corrupted.txt";

    /** File name that is never created, used to demonstrate the missing-file failure. */
    private static final String MISSING_BACKUP_FILE_NAME = "park_backup_missing.txt";

    /**
     * Private constructor: a class that only contains the {@code main} method is never
     * instantiated.
     */
    private AssignmentTwo() {
        // Utility class.
    }

    /**
     * Runs the complete demonstration of the theme park system.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        printBanner();

        // ------------------------------------------------------------------
        // PART 1 - modelling the park's people
        // ------------------------------------------------------------------
        partOneModellingThePeople();

        // ------------------------------------------------------------------
        // PART 2 - modelling the park's attractions and their capabilities
        // ------------------------------------------------------------------
        partTwoModellingTheAttractions();

        // ------------------------------------------------------------------
        // PART 3 - the waiting line
        // ------------------------------------------------------------------
        partThreeTheWaitingLine();

        // ------------------------------------------------------------------
        // PART 4 - the visit history
        // ------------------------------------------------------------------
        partFourTheServiceHistory();

        // ------------------------------------------------------------------
        // PART 5 - operating an attraction in cycles
        // ------------------------------------------------------------------
        partFiveOperatingAnAttraction();

        // ------------------------------------------------------------------
        // PART 6 - managing the whole park
        // ------------------------------------------------------------------
        partSixManagingThePark();

        // ------------------------------------------------------------------
        // PART 7 - backing up and restoring the park
        // ------------------------------------------------------------------
        partSevenBackupAndRestore();

        // ------------------------------------------------------------------
        // PART 8 - running several attractions concurrently
        // ------------------------------------------------------------------
        partEightConcurrentOperation();

        printFooter();
    }

    /**
     * Prints the introduction of the demonstration.
     */
    private static void printBanner() {
        System.out.println(SEPARATOR);
        System.out.println(" PROG2004 Object-Oriented Programming - Assessment 2");
        System.out.println(" Theme Park Attraction and Visitor Management System (skeleton)");
        System.out.println(" Author: Shuhang Zhang");
        System.out.println(" A scripted one-day simulation: there is no user interface, so every state change is logged.");
        System.out.println(SEPARATOR);
        System.out.println();
        System.out.println("The main method is divided into eight commented parts. Every part creates its own small");
        System.out.println("set of objects, so each part demonstrates one requirement independently of the others.");
    }

    /**
     * Prints the closing message of the demonstration.
     */
    private static void printFooter() {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println(" END OF DEMONSTRATION - all eight parts of the assignment were exercised.");
        System.out.println(SEPARATOR);
    }

    /**
     * Print the heading of one part of the demonstration.
     *
     * @param partNumber  the part number, 1 to 8
     * @param title       the part title
     * @param requirement a one-line summary of what this part demonstrates
     */
    private static void printPartHeader(int partNumber, String title, String requirement) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println(" PART " + partNumber + " - " + title);
        System.out.println(" " + requirement);
        System.out.println(SEPARATOR);
    }

    /**
     * Prints the heading of one subsection inside a part.
     *
     * @param title the subsection title
     */
    private static void printSubSection(String title) {
        System.out.println();
        System.out.println(SECTION_SEPARATOR);
        System.out.println(" " + title);
    }

    // ======================================================================
    // PART 1 - MODELLING THE PARK'S PEOPLE
    // ======================================================================

    /**
     * Demonstrates Part 1: the shared {@link ParkPerson} base class, the {@link Staff} and
     * {@link Visitor} concrete types, ordering visitors by age, recognising the same person
     * from a different object, and rejecting invalid data.
     */
    private static void partOneModellingThePeople() {
        printPartHeader(1, "MODELLING THE PARK'S PEOPLE",
                "One abstract base class for the shared data, two concrete types, ordering by age, identity by ID, validated construction.");

        // A generic person cannot exist: ParkPerson is abstract, so this would not compile.
        // ParkPerson somebody = new ParkPerson("2000", "Nobody", 30);

        // ---- Visitors -----------------------------------------------------------------
        // The three-argument constructor is used for two visitors on purpose: it shows the
        // convenience constructor that supplies the default "Day Pass" ticket and a typical
        // adult height.
        Visitor alice = new Visitor("2001", "Alice Chen", 27, "Annual Pass", 168);
        Visitor marcus = new Visitor("2002", "Marcus Lee", 34, "Annual Pass", 181);
        Visitor priya = new Visitor("2003", "Priya Nair", 19, "Family Pass", 160);
        Visitor noah = new Visitor("2004", "Noah Williams", 42, "Day Pass", 175);
        Visitor sofia = new Visitor("2005", "Sofia Rossi", 12, "Child Pass", 138);

        List<Visitor> visitors = new ArrayList<Visitor>();
        visitors.add(alice);
        visitors.add(marcus);
        visitors.add(priya);
        visitors.add(noah);
        visitors.add(sofia);

        System.out.println("A. Five visitors, printed with System.out.println - every detail is shown:");
        int number = 1;
        for (Visitor visitor : visitors) {
            System.out.println();
            System.out.println("  " + number + ". " + visitor);
            number++;
        }

        // ---- Staff --------------------------------------------------------------------
        Staff david = new Staff("1001", "David Okafor", 31, "Ride Operator", 6, "Rides", 3);
        Staff emily = new Staff("1002", "Emily Tran", 45, "Safety Inspector", 18, "Safety", 5);
        // The three-argument constructor supplies sensible defaults for all five extra
        // attributes: a generic job title, zero years, Operations and basic certification.
        Staff liam = new Staff("1003", "Liam Brown", 22);

        List<Staff> staffMembers = new ArrayList<Staff>();
        staffMembers.add(david);
        staffMembers.add(emily);
        staffMembers.add(liam);

        System.out.println();
        System.out.println("B. Three staff members, printed the same way:");
        number = 1;
        for (Staff staffMember : staffMembers) {
            System.out.println();
            System.out.println("  " + number + ". " + staffMember);
            number++;
        }

        // ---- Ordering by age ----------------------------------------------------------
        printSubSection("C. Ordering visitors by age (Visitor implements Comparable<Visitor>)");
        // Before sorting the list is in the order the visitors were created.
        System.out.println("Ages before Collections.sort : " + describeAges(visitors));
        // Collections.sort needs no comparator here: Visitor.compareTo defines the natural
        // order of a visitor, which is exactly "order visitors according to their age".
        Collections.sort(visitors);
        System.out.println("Ages after  Collections.sort : " + describeAges(visitors));
        System.out.println("Visitors, youngest first:");
        number = 1;
        for (Visitor visitor : visitors) {
            System.out.println("  " + number + ". " + visitor.getName() + " - age "
                    + visitor.getAge());
            number++;
        }
        System.out.println("Note: two visitors who share an age are then ordered by identifier,");
        System.out.println("because compareTo falls back to the ID to keep the order total and repeatable.");

        // ---- Identity -----------------------------------------------------------------
        printSubSection("D. Recognising the same person from a different object");
        // A second object describing Alice. The park will meet the same person again and
        // again (for example when a backup is restored), so identity must be by ID.
        Visitor aliceAtGate = new Visitor("2001", "Alice Chen", 27, "Annual Pass", 168);
        System.out.println("alice.equals(aliceAtGate)                  => " + alice.equals(aliceAtGate)
                + "   (same ID = the same person)");
        System.out.println("alice.hashCode() == aliceAtGate.hashCode() => "
                + (alice.hashCode() == aliceAtGate.hashCode()) + "   (equals and hashCode agree)");
        // A staff member is a different kind of person, even with the same numeric ID.
        Staff aliceAsStaff = new Staff("2001", "Alice Chen", 27, "Ticketing Officer", 1,
                "Guest Services", 1);
        System.out.println("alice.equals(aliceAsStaff)                 => " + alice.equals(aliceAsStaff)
                + " (same number, but a different kind of person)");

        // ---- Encapsulation and validation ---------------------------------------------
        printSubSection("E. External code can read the data but cannot put an object into an invalid state");
        System.out.println("The fields of ParkPerson, Staff and Visitor are private and final, and there is no setter:");
        System.out.println("every object is validated once, in its constructor. Five attempts to break that rule:");
        try {
            // A visitor ID must consist of digits only.
            Visitor invalidId = new Visitor("V-2006", "Broken ID", 20);
            System.out.println("Unexpected success: " + invalidId);
        } catch (IllegalArgumentException error) {
            System.out.println("[rejected] " + error.getMessage());
        }
        try {
            // An age outside the accepted range must not be stored.
            Visitor invalidAge = new Visitor("2006", "Negative Age", -5);
            System.out.println("Unexpected success: " + invalidAge);
        } catch (IllegalArgumentException error) {
            System.out.println("[rejected] " + error.getMessage());
        }
        try {
            // A height outside the plausible range must not be stored either.
            Visitor invalidHeight = new Visitor("2007", "Too Small", 20, "Day Pass", 40);
            System.out.println("Unexpected success: " + invalidHeight);
        } catch (IllegalArgumentException error) {
            System.out.println("[rejected] " + error.getMessage());
        }
        try {
            // Staff must be old enough to work, which is a stricter rule than for a visitor.
            Staff tooYoung = new Staff("1004", "Too Young", 12);
            System.out.println("Unexpected success: " + tooYoung);
        } catch (IllegalArgumentException error) {
            System.out.println("[rejected] " + error.getMessage());
        }
        try {
            // A certification level outside 1-5 must not be stored.
            Staff invalidCertification = new Staff("1005", "Untrained", 25, "Ride Operator", 1,
                    "Operations", 9);
            System.out.println("Unexpected success: " + invalidCertification);
        } catch (IllegalArgumentException error) {
            System.out.println("[rejected] " + error.getMessage());
        }
        System.out.println("The rejected objects were never created, so no invalid object can exist.");
    }

    // ======================================================================
    // PART 2 - MODELLING THE PARK'S ATTRACTIONS AND THEIR CAPABILITIES
    // ======================================================================

    /**
     * Demonstrates Part 2: the abstract {@link Attraction} family, the {@link Ride} and
     * {@link Show} concrete types, the {@link Toilet} facility, the shared
     * {@link Inspectable} contract, and operator assignment/removal.
     */
    private static void partTwoModellingTheAttractions() {
        printPartHeader(2, "MODELLING THE ATTRACTIONS AND THEIR CAPABILITIES",
                "Abstract Attraction + Ride/Show; one Inspectable contract shared by a ride and a toilet; operator assignment and removal.");

        Staff operator = new Staff("1001", "David Okafor", 31, "Ride Operator", 6, "Rides", 3);
        Staff inspector = new Staff("1002", "Emily Tran", 45, "Safety Inspector", 18, "Safety", 5);
        // A ride stores its zone, height limit, duration, manufacturer, top speed and thrill
        // level; a show stores its zone, stage, duration, genre and cast size.
        Ride ride = new Ride("101", "Rainbow Chaser", 4, "Adventure Zone", 122, 95,
                "Vekoma Rides", 72, 4);
        Show show = new Show("102", "Starlight Parade", 30, "Main Street", "Main Stage", 25,
                "Parade", 24);
        Toilet toilet = new Toilet("501", "Main Plaza Restroom", 6, true, true);

        System.out.println("Created one Ride (ID 101), one Show (ID 102) and one Toilet (ID 501).");
        System.out.println("The operator works in the " + operator.getDepartment()
                + " department and holds certification level "
                + operator.getCertificationLevel() + " of " + Staff.MAX_CERTIFICATION_LEVEL
                + ".");
        // Two things the design deliberately makes impossible:
        //   Attraction generic = new Attraction("103", "Generic Attraction", 5);
        //       => would not compile: Attraction is abstract, so a "generic attraction"
        //          object can never be created.
        //   inspector.performInspection(show);
        //       => would not compile: Show is not Inspectable. Only rides and facilities
        //          that honour the inspection contract can be inspected.

        // ---- Operators ----------------------------------------------------------------
        printSubSection("A. Assigning and removing operators");
        // An attraction cannot serve a cycle without an operator, so this link matters.
        ride.assignOperator(operator);
        show.assignOperator(operator);
        System.out.println();
        System.out.println("Removing the operator from the show:");
        show.removeOperator();
        System.out.println();
        System.out.println("Assigning an operator again:");
        show.assignOperator(operator);

        // ---- Printing the objects -----------------------------------------------------
        printSubSection("B. Printing each object shows all of its details");
        System.out.println();
        System.out.println("Ride:");
        System.out.println(ride);
        System.out.println();
        System.out.println("Show:");
        System.out.println(show);
        System.out.println();
        System.out.println("Toilet:");
        System.out.println(toilet);

        // ---- The shared inspection contract ------------------------------------------
        printSubSection("C. One method inspects a ride and a toilet: the Inspectable contract");
        // The array has the interface type on purpose: the same loop and the same method
        // can handle any future inspectable object (a car park, a first-aid station).
        Inspectable[] inspectableItems = new Inspectable[] { ride, toilet };
        System.out.println("Both objects are referenced as Inspectable, although Ride and Toilet have no common ancestor.");
        System.out.println();
        System.out.println("Inspecting the ride:");
        inspector.performInspection(ride, true, "Restraints, brakes and emergency stop checked.");
        System.out.println();
        System.out.println("Inspecting the toilet:");
        inspector.performInspection(toilet, false, "Leaking tap in cubicle 3; maintenance requested.");

        // ---- Closed during an inspection ---------------------------------------------
        printSubSection("D. The object is closed while an inspection is underway and reopened afterwards");
        System.out.println("Status before the inspection  : " + ride.reportStatus());
        // The two-step form is used here so the closed state is visible between the calls.
        // Part 5 uses the same window to show that a closed ride refuses to run.
        inspector.beginInspection(ride);
        System.out.println("Status during the inspection  : " + ride.reportStatus());
        inspector.completeInspection(ride, true, "Second check passed after the earlier check.");
        System.out.println("Status after the inspection   : " + ride.reportStatus());

        // ---- Reusable contract --------------------------------------------------------
        printSubSection("E. The same loop reports every inspectable object");
        for (Inspectable item : inspectableItems) {
            System.out.println("  - " + item.getInspectionLabel() + " => " + item.reportStatus());
        }
        System.out.println("A future car park or first-aid station only has to implement Inspectable to work here.");
        System.out.println("Nothing about waiting lines or cycles leaks into the contract, which is why the toilet can honour it.");

        // ---- Inspections carried out by one staff member ------------------------------
        printSubSection("F. The inspector keeps a record of the inspections it carried out");
        System.out.println("Emily Tran has carried out " + inspector.getInspectionsCarriedOut().size()
                + " inspection(s) in this demonstration:");
        int number = 1;
        for (InspectionResult result : inspector.getInspectionsCarriedOut()) {
            System.out.println("  " + number + ". " + result);
            number++;
        }
    }

    // ======================================================================
    // PART 3 - THE WAITING LINE
    // ======================================================================

    /**
     * Demonstrates Part 3: strict first-in-first-out queueing with no capacity limit, shown
     * through adding visitors, displaying the line and taking the next visitor.
     */
    private static void partThreeTheWaitingLine() {
        printPartHeader(3, "THE WAITING LINE",
                "A Queue<Visitor> backed by LinkedList gives strict FIFO with no size limit; every add, take and failure is logged.");

        Ride ride = new Ride("201", "Sky Swing", 2, "Adventure Zone", 120, 70,
                "Intamin", 85, 4);
        Visitor alice = new Visitor("2101", "Alice Chen", 27, "Annual Pass", 168);
        Visitor marcus = new Visitor("2102", "Marcus Lee", 34, "Annual Pass", 181);
        Visitor priya = new Visitor("2103", "Priya Nair", 19, "Family Pass", 160);
        Visitor noah = new Visitor("2104", "Noah Williams", 42, "Day Pass", 175);

        List<Visitor> arrivals = new ArrayList<Visitor>();
        arrivals.add(alice);
        arrivals.add(marcus);
        arrivals.add(priya);
        arrivals.add(noah);

        printSubSection("A. Four visitors join the line in this order: Alice, Marcus, Priya, Noah");
        for (Visitor visitor : arrivals) {
            ride.addVisitorToWaitingLine(visitor);
        }

        printSubSection("B. The waiting line, displayed in the order the visitors joined");
        ride.displayWaitingLine();

        printSubSection("C. Taking the visitor who should be served next (the first to arrive)");
        Visitor next = ride.removeNextVisitor();
        System.out.println("Returned to the caller: "
                + (next == null ? "nobody" : next.getName() + " (ID " + next.getId() + ")"));

        printSubSection("D. The line after that visitor was taken - the order is preserved");
        ride.displayWaitingLine();

        printSubSection("E. Failure case: taking a visitor from an empty line");
        // A second, empty ride makes the failure obvious without disturbing the line above.
        Ride emptyRide = new Ride("202", "Quiet Carousel", 2, "Fantasy Land", 110, 60,
                "Mack Rides", 50, 2);
        emptyRide.removeNextVisitor();
        System.out.println("The failure is reported and returns null instead of throwing, so the caller can carry on.");
    }

    // ======================================================================
    // PART 4 - THE VISIT HISTORY
    // ======================================================================

    /**
     * Demonstrates Part 4: recording served visitors (repeat visits allowed), searching the
     * history, counting it and displaying it in two different orders.
     */
    private static void partFourTheServiceHistory() {
        printPartHeader(4, "THE VISIT HISTORY",
                "ArrayList records every visit (repeats included); contains() uses Visitor equality; displayed in service order, by age and by name + ticket.");

        Show show = new Show("302", "Starlight Parade", 30, "Main Street", "Main Stage", 25,
                "Parade", 24);
        Visitor alice = new Visitor("2201", "Alice Chen", 27, "Annual Pass", 168);
        // Two visitors with the same name but different ages and tickets, so the second
        // ordering has something to decide.
        Visitor emmaYoung = new Visitor("2202", "Emma Wilson", 24, "Day Pass", 170);
        Visitor marcus = new Visitor("2203", "Marcus Lee", 34, "Annual Pass", 181);
        Visitor emmaOld = new Visitor("2204", "Emma Wilson", 29, "Annual Pass", 172);
        Visitor priya = new Visitor("2205", "Priya Nair", 19, "Family Pass", 160);

        printSubSection("A. Recording visits - the same visitor can be served more than once");
        show.recordVisitorInHistory(alice);
        show.recordVisitorInHistory(emmaYoung);
        show.recordVisitorInHistory(marcus);
        // Emma Wilson rides twice during the day: the history keeps both visits.
        show.recordVisitorInHistory(emmaYoung);
        show.recordVisitorInHistory(emmaOld);
        show.recordVisitorInHistory(priya);

        printSubSection("B. Checking whether a particular visitor appears in the history");
        // The same person, but a different Visitor object: equality is by identifier.
        Visitor marcusAtTheGate = new Visitor("2203", "Marcus Lee", 34, "Annual Pass", 181);
        show.hasServedVisitor(marcus);
        show.hasServedVisitor(marcusAtTheGate);
        Visitor sofia = new Visitor("2206", "Sofia Rossi", 12, "Child Pass", 140);
        show.hasServedVisitor(sofia);

        printSubSection("C. How many visits are recorded");
        show.reportHistoryCount();

        printSubSection("D. The whole history in the order the visits happened");
        show.displayServiceHistory();

        printSubSection("E. The history ordered by visitor age (natural ordering from Part 1)");
        show.displayServiceHistoryByAge();

        printSubSection("F. The history ordered by name, then by ticket type (a Comparator)");
        // Emma Wilson appears twice with the same name; the ticket type decides which of the
        // two visits comes first, which is exactly the "two pieces of information" rule.
        show.displayServiceHistoryByNameAndTicket();
    }

    // ======================================================================
    // PART 5 - OPERATING AN ATTRACTION
    // ======================================================================

    /**
     * Demonstrates Part 5: the shared cycle template, a ride taking batches from the line,
     * all three ride refusal reasons, a show performing to an empty house, and the cycle
     * counters.
     */
    private static void partFiveOperatingAnAttraction() {
        printPartHeader(5, "OPERATING AN ATTRACTION IN CYCLES",
                "The cycle is written once in Attraction; Ride and Show supply the rule. Ride refuses an empty line or a closed ride; the show plays to an empty house.");

        Staff rideOperator = new Staff("1101", "David Okafor", 31, "Ride Operator", 6, "Rides", 3);
        Staff showOperator = new Staff("1102", "Emily Tran", 45, "Show Manager", 18,
                "Entertainment", 4);
        Staff inspector = new Staff("1103", "Grace Kim", 39, "Safety Inspector", 11, "Safety", 5);

        // A ride serves 2 visitors per dispatch and needs guests at least 130 cm tall; a show
        // admits up to 5 per performance and has no height restriction.
        Ride ride = new Ride("401", "Thunder Loop", 2, "Adventure Zone", 130, 110,
                "Vekoma Rides", 95, 5);
        Show show = new Show("402", "Magic Lantern Show", 5, "Fantasy Land", "Lantern Theatre",
                20, "Acrobatics", 12);

        Visitor alice = new Visitor("2301", "Alice Chen", 27, "Annual Pass", 168);
        Visitor marcus = new Visitor("2302", "Marcus Lee", 34, "Annual Pass", 181);
        Visitor priya = new Visitor("2303", "Priya Nair", 19, "Family Pass", 160);
        Visitor noah = new Visitor("2304", "Noah Williams", 42, "Day Pass", 175);
        // Sofia is 12 years old and 125 cm tall: too short for Thunder Loop's 130 cm limit.
        Visitor sofia = new Visitor("2305", "Sofia Rossi", 12, "Child Pass", 125);
        Visitor emma = new Visitor("2306", "Emma Wilson", 29, "Annual Pass", 172);

        // ---- Ride setup ----------------------------------------------------------------
        printSubSection("A. Setting up the ride: one operator and three visitors in the line");
        ride.assignOperator(rideOperator);
        ride.addVisitorToWaitingLine(alice);
        ride.addVisitorToWaitingLine(marcus);
        ride.addVisitorToWaitingLine(priya);
        System.out.println();
        ride.displayWaitingLine();
        System.out.println();
        ride.displayServiceHistory();
        System.out.println();
        printAttractionState(ride);

        // ---- Cycle 1 -------------------------------------------------------------------
        printSubSection("B. Ride cycle 1 - takes the configured batch of 2 visitors");
        ride.runCycle();
        System.out.println();
        printAttractionState(ride);

        // ---- Cycle 2 -------------------------------------------------------------------
        printSubSection("C. Ride cycle 2 - takes the last waiting visitor");
        ride.runCycle();
        System.out.println();
        printAttractionState(ride);

        // ---- Refused: empty line -------------------------------------------------------
        printSubSection("D. Ride cycle 3 - refused because the waiting line is empty");
        ride.runCycle();
        System.out.println();
        printAttractionState(ride);

        // ---- Refused: closed for inspection -------------------------------------------
        printSubSection("E. Ride cycle 4 - refused because the ride is closed for inspection");
        // Noah joins the line first, so the only reason left for the refusal is the closure.
        ride.addVisitorToWaitingLine(noah);
        inspector.beginInspection(ride);
        System.out.println("Status while closed: " + ride.reportStatus());
        ride.runCycle();
        inspector.completeInspection(ride, true, "Track, brakes and restraints checked.");
        System.out.println();
        printAttractionState(ride);

        // ---- Runs after the inspection -------------------------------------------------
        printSubSection("F. Ride cycle 5 - runs again now that the inspection has finished");
        ride.runCycle();
        System.out.println();
        printAttractionState(ride);

        // ---- Refused: no operator ------------------------------------------------------
        printSubSection("G. Admission rules: a ride without an operator, and the minimum-height rule");
        Ride unoperatedRide = new Ride("403", "Ghost Train", 3, "Thrillsville", 120, 80,
                "Mack Rides", 65, 3);
        unoperatedRide.addVisitorToWaitingLine(alice);
        unoperatedRide.runCycle();
        System.out.println("Assigning an operator and trying again:");
        unoperatedRide.assignOperator(rideOperator);
        unoperatedRide.runCycle();
        System.out.println();
        printAttractionState(unoperatedRide);
        System.out.println();
        System.out.println("The same ride also refuses a guest below its minimum height of "
                + unoperatedRide.getMinimumHeightCm() + " cm:");
        Visitor ben = new Visitor("2307", "Ben Carter", 9, "Child Pass", 112);
        boolean benAdmitted = unoperatedRide.addVisitorToWaitingLine(ben);
        boolean marcusAdmitted = unoperatedRide.addVisitorToWaitingLine(marcus);
        System.out.println("Ben Carter (" + ben.getHeightCm() + " cm) admitted? " + benAdmitted
                + "; Marcus Lee (" + marcus.getHeightCm() + " cm) admitted? " + marcusAdmitted
                + ".");
        unoperatedRide.displayWaitingLine();

        // ---- Show: empty house ---------------------------------------------------------
        printSubSection("H. A show with an operator performs to an empty house and still counts a cycle");
        show.assignOperator(showOperator);
        System.out.println("The waiting line before the performance:");
        show.displayWaitingLine();
        System.out.println();
        show.runCycle();
        System.out.println();
        printAttractionState(show);

        // ---- Show: two visitors --------------------------------------------------------
        printSubSection("I. The next show admits the two visitors who are now waiting");
        System.out.println("A show has no height rule, so the 125 cm guest is welcome too:");
        show.addVisitorToWaitingLine(sofia);
        show.addVisitorToWaitingLine(emma);
        show.runCycle();
        System.out.println();
        printAttractionState(show);

        // ---- Show: no operator ---------------------------------------------------------
        printSubSection("J. A show without an operator is refused");
        show.removeOperator();
        show.runCycle();
        System.out.println("Re-assigning the operator and performing to another empty house:");
        show.assignOperator(showOperator);
        show.runCycle();
        System.out.println();
        printAttractionState(show);

        // ---- Final state ---------------------------------------------------------------
        printSubSection("K. Final state: waiting lines, histories and cycle counts");
        System.out.println();
        System.out.println("Ride - waiting line:");
        ride.displayWaitingLine();
        System.out.println("Ride - service history:");
        ride.displayServiceHistory();
        System.out.println();
        System.out.println("Show - waiting line:");
        show.displayWaitingLine();
        System.out.println("Show - service history:");
        show.displayServiceHistory();
        System.out.println();
        printAttractionState(ride);
        System.out.println();
        printAttractionState(show);
    }

    // ======================================================================
    // PART 6 - MANAGING THE PARK
    // ======================================================================

    /**
     * Demonstrates Part 6: registering attractions in a park, looking one up directly by
     * its identifier, reporting seats per attraction, counting distinct visitors and
     * comparing the collection classes involved.
     */
    private static void partSixManagingThePark() {
        printPartHeader(6, "MANAGING THE PARK",
                "LinkedHashMap for direct lookup by ID; HashSet for distinct visitors; seat counts keep repeat visits.");

        Park park = new Park();

        // ---- Registration --------------------------------------------------------------
        printSubSection("A. Registering the park's attractions");
        Ride comet = new Ride("501", "Comet Racer", 3, "Thunder Valley", 125, 100,
                "Vekoma Rides", 95, 4);
        Show parade = new Show("502", "Sunset Parade", 20, "Main Street", "Main Stage", 25,
                "Parade", 24);
        Ride swing = new Ride("503", "Sky Swing", 2, "Adventure Zone", 120, 70,
                "Intamin", 85, 4);
        park.registerAttraction(comet);
        park.registerAttraction(parade);
        park.registerAttraction(swing);
        System.out.println();
        System.out.println("Trying to register a second attraction with the same identifier:");
        park.registerAttraction(new Ride("501", "Duplicate Comet", 2));

        // ---- Lookup --------------------------------------------------------------------
        printSubSection("B. Looking an attraction up directly by its identifier");
        Attraction lookedUp = park.findAttractionById("502");
        if (lookedUp != null) {
            System.out.println("The lookup returned: " + lookedUp.getLabel()
                    + ", which serves " + lookedUp.getVisitorsPerCycle() + " visitor(s) per cycle.");
        }
        System.out.println();
        System.out.println("Looking up an identifier that does not exist:");
        park.findAttractionById("999");

        // ---- Histories -----------------------------------------------------------------
        printSubSection("C. Filling the service histories and waiting lines");
        Visitor alice = new Visitor("2401", "Alice Chen", 27, "Annual Pass", 168);
        Visitor marcus = new Visitor("2402", "Marcus Lee", 34, "Annual Pass", 181);
        Visitor priya = new Visitor("2403", "Priya Nair", 19, "Family Pass", 160);
        Visitor noah = new Visitor("2404", "Noah Williams", 42, "Day Pass", 175);
        // Alice was served twice by the same ride: two seats, one distinct visitor.
        comet.recordVisitorInHistory(alice);
        comet.recordVisitorInHistory(marcus);
        comet.recordVisitorInHistory(alice);
        // Alice also attended the show, so she appears in two histories.
        parade.recordVisitorInHistory(alice);
        parade.recordVisitorInHistory(priya);
        swing.recordVisitorInHistory(marcus);
        swing.recordVisitorInHistory(noah);
        // A visitor who is only waiting does not count as served yet. The park's operational
        // reports below use these waiting lines to estimate how long guests will wait.
        comet.addVisitorToWaitingLine(priya);
        parade.addVisitorToWaitingLine(alice);
        parade.addVisitorToWaitingLine(noah);
        swing.addVisitorToWaitingLine(marcus);

        // ---- Seat counts ---------------------------------------------------------------
        printSubSection("D. Seats served per attraction (a repeat visit is another seat)");
        park.reportSeatsPerAttraction();

        // ---- Distinct visitors ---------------------------------------------------------
        printSubSection("E. Distinct visitors across the whole park (each person counts once)");
        int distinctVisitors = park.countDistinctVisitors();
        System.out.println("The park served " + park.getTotalSeatsServed()
                + " seat(s) but admitted " + distinctVisitors + " distinct visitor(s).");

        // ---- Zone seats ----------------------------------------------------------------
        printSubSection("F. Seats served per park zone (a Map groups the attractions by area)");
        park.reportSeatsByZone();

        // ---- Busiest attraction --------------------------------------------------------
        printSubSection("G. The busiest attraction (Collections.max with a Comparator)");
        park.reportBusiestAttraction();

        // ---- Waiting lines and wait estimates -----------------------------------------
        printSubSection("H. Waiting lines and estimated waits (whole minutes)");
        park.reportWaitTimes();

        // ---- Why each collection -------------------------------------------------------
        printSubSection("I. Why each collection was chosen");
        System.out.println("History   : List (ArrayList)    - ordered, grows without a limit, duplicates allowed (Part 4).");
        System.out.println("Park map  : Map (LinkedHashMap) - one-step lookup by ID, registration order kept for readable reports.");
        System.out.println("Waiting   : Queue (LinkedList)  - first in, first out with no capacity limit (Part 3).");
        System.out.println("Distinct  : Set (HashSet)       - uniqueness through Visitor.equals()/hashCode(), which compare the ID.");
        System.out.println("Zone total: Map (LinkedHashMap) - one running total per zone, in first-seen zone order.");
        System.out.println("Busiest   : Collections.max + Comparator - the same maximum search over any attraction collection.");
    }

    // ======================================================================
    // PART 7 - BACKING UP AND RESTORING THE PARK
    // ======================================================================

    /**
     * Demonstrates Part 7: saving a park to one text file, loading it into a fresh park and
     * verifying that everything matches, then handling a missing file and a corrupted file
     * gracefully.
     */
    private static void partSevenBackupAndRestore() {
        printPartHeader(7, "BACKING UP AND RESTORING THE PARK",
                "One text file, one comma-separated record per line; resources closed in finally; bad lines reported and skipped.");

        // ---- Build the original park ---------------------------------------------------
        printSubSection("A. Building a park with attractions, operators, waiting visitors and histories");
        Park original = new Park();
        Staff david = new Staff("1201", "David Okafor", 31, "Ride Operator", 6, "Rides", 3);
        Staff emily = new Staff("1202", "Emily Tran", 45, "Show Manager", 18,
                "Entertainment", 4);
        Ride comet = new Ride("601", "Comet Racer", 2, "Thunder Valley", 125, 100,
                "Vekoma Rides", 95, 4);
        Show parade = new Show("602", "Sunset Parade", 5, "Main Street", "Main Stage", 25,
                "Parade", 24);
        original.registerAttraction(comet);
        original.registerAttraction(parade);
        comet.assignOperator(david);
        parade.assignOperator(emily);

        Visitor alice = new Visitor("2601", "Alice Chen", 27, "Annual Pass", 168);
        Visitor marcus = new Visitor("2602", "Marcus Lee", 34, "Annual Pass", 181);
        Visitor priya = new Visitor("2603", "Priya Nair", 19, "Family Pass", 160);
        Visitor noah = new Visitor("2604", "Noah Williams", 42, "Day Pass", 175);
        Visitor emma = new Visitor("2605", "Emma Wilson", 29, "Annual Pass", 172);
        Visitor sofia = new Visitor("2606", "Sofia Rossi", 12, "Child Pass", 138);

        // The ride runs one real cycle (serving Alice and Marcus) and then Noah joins the
        // line, so the ride has a non-empty history, a waiting visitor and a cycle count.
        comet.addVisitorToWaitingLine(alice);
        comet.addVisitorToWaitingLine(marcus);
        comet.addVisitorToWaitingLine(priya);
        comet.runCycle();
        comet.addVisitorToWaitingLine(noah);
        // The show runs one performance for Emma and Sofia, then Priya joins the line.
        parade.addVisitorToWaitingLine(emma);
        parade.addVisitorToWaitingLine(sofia);
        parade.runCycle();
        parade.addVisitorToWaitingLine(priya);

        System.out.println();
        System.out.println("The original park:");
        printParkSummary(original);

        // ---- Save ----------------------------------------------------------------------
        printSubSection("B. Saving the park to a text file");
        boolean saved = ParkStorage.savePark(original, BACKUP_FILE_NAME);
        if (!saved) {
            System.out.println("[storage] The rest of the Part 7 demonstration is skipped because the backup could not be written.");
            return;
        }
        System.out.println("[storage] The save step reported success.");
        System.out.println("[storage] The backup file \"" + BACKUP_FILE_NAME
                + "\" was written in the current working directory.");

        // ---- Load ----------------------------------------------------------------------
        printSubSection("C. Loading the backup into a fresh, empty park");
        Park restored = new Park();
        RestoreReport report = ParkStorage.loadParkInto(restored, BACKUP_FILE_NAME);
        System.out.println();
        System.out.println(report);

        // ---- Verify --------------------------------------------------------------------
        printSubSection("D. Verifying that the restored park matches the original in every detail");
        boolean matches = verifyRestoredPark(original, restored);
        if (matches) {
            System.out.println("[verify] MATCH: attractions, operators, waiting lines and histories all match.");
        } else {
            System.out.println("[verify] MISMATCH: at least one detail differs - see the lines above.");
        }

        // ---- The restored park is operational ------------------------------------------
        printSubSection("E. The restored park is operational: run one more cycle at a restored ride");
        Attraction restoredRide = restored.findAttractionById("601");
        if (restoredRide != null) {
            System.out.println("The restored ride's waiting line and history before the extra cycle:");
            restoredRide.displayWaitingLine();
            restoredRide.displayServiceHistory();
            System.out.println();
            restoredRide.runCycle();
            System.out.println();
            System.out.println("The restored ride has now run " + restoredRide.getCyclesCompleted()
                    + " cycle(s) and served " + restoredRide.getServedSeatCount() + " seat(s), "
                    + "which proves the restored queue, operator and history are usable.");
        }

        // ---- Missing file --------------------------------------------------------------
        printSubSection("F. Failure case: the backup file does not exist");
        Park afterMissingFile = new Park();
        RestoreReport missingReport = ParkStorage.loadParkInto(afterMissingFile,
                MISSING_BACKUP_FILE_NAME);
        System.out.println();
        System.out.println(missingReport);
        System.out.println("[storage] The program carries on with an empty park (" + afterMissingFile.getAttractionCount()
                + " attraction(s)); nothing crashes.");

        // ---- Corrupted file ------------------------------------------------------------
        printSubSection("G. Failure case: broken lines are reported and skipped, the rest is restored");
        boolean corruptedFileWritten = writeCorruptedBackupFile(BACKUP_FILE_NAME,
                CORRUPTED_BACKUP_FILE_NAME);
        if (corruptedFileWritten) {
            Park salvagedPark = new Park();
            RestoreReport corruptedReport = ParkStorage.loadParkInto(salvagedPark,
                    CORRUPTED_BACKUP_FILE_NAME);
            System.out.println();
            System.out.println(corruptedReport);
            System.out.println("[storage] Valid records were still restored: " + salvagedPark.getAttractionCount()
                    + " attraction(s); the broken lines did not cost the rest of the data.");
        }
        deleteFileQuietly(CORRUPTED_BACKUP_FILE_NAME);
    }

    /**
     * Compares a restored park with the original park and prints one verification block per
     * attraction.
     *
     * <p>Every attribute that Part 7 has to preserve is compared: the attraction type, the
     * name, batch size and park zone, the type-specific attributes (a ride's height, duration,
     * manufacturer, top speed and thrill level; a show's stage, duration, genre and performer
     * count), the operator including every stored field, the number and details of the visitors
     * still waiting, the number and details of the history entries, and the cycle counter.</p>
     *
     * @param originalPark the park that was saved
     * @param restoredPark the park that was loaded back
     * @return {@code true} when every attraction matches in every compared detail
     */
    private static boolean verifyRestoredPark(Park originalPark, Park restoredPark) {
        boolean allMatch = true;
        if (originalPark.getAttractionCount() != restoredPark.getAttractionCount()) {
            System.out.println("[verify] Attraction count differs: original "
                    + originalPark.getAttractionCount() + ", restored "
                    + restoredPark.getAttractionCount() + ".");
            allMatch = false;
        }
        for (Attraction originalAttraction : originalPark.getAttractions()) {
            Attraction restoredAttraction = restoredPark.findAttractionById(originalAttraction.getId());
            if (restoredAttraction == null) {
                System.out.println("[verify] Missing attraction with ID " + originalAttraction.getId() + ".");
                allMatch = false;
                continue;
            }
            boolean sameType = originalAttraction.getClass().equals(restoredAttraction.getClass());
            boolean sameName = originalAttraction.getName().equals(restoredAttraction.getName());
            boolean sameBatch = originalAttraction.getVisitorsPerCycle()
                    == restoredAttraction.getVisitorsPerCycle();
            boolean sameZone = originalAttraction.getZone().equals(restoredAttraction.getZone());
            boolean sameSpecifics = attractionSpecificsMatch(originalAttraction, restoredAttraction);
            boolean sameOperator = operatorsMatch(originalAttraction, restoredAttraction);
            boolean sameWaiting = visitorsMatch(originalAttraction.getWaitingVisitors(),
                    restoredAttraction.getWaitingVisitors());
            boolean sameHistory = visitorsMatch(originalAttraction.getServiceHistory(),
                    restoredAttraction.getServiceHistory());
            boolean sameCycles = originalAttraction.getCyclesCompleted()
                    == restoredAttraction.getCyclesCompleted();

            System.out.println("[verify] " + originalAttraction.getLabel());
            System.out.println("         attraction type : same = " + sameType
                    + " (" + restoredAttraction.getLabel() + ")");
            System.out.println("         name / batch    : same name = " + sameName
                    + ", same visitors per cycle = " + sameBatch);
            System.out.println("         park zone       : " + originalAttraction.getZone()
                    + " => " + restoredAttraction.getZone() + ", same = " + sameZone);
            System.out.println("         type-specific   : " + describeSpecifics(originalAttraction)
                    + " => " + describeSpecifics(restoredAttraction) + ", same = " + sameSpecifics);
            System.out.println("         operator        : " + describeOperator(originalAttraction)
                    + " => same = " + sameOperator
                    + " (name, ID, age, job title, years, department and certification)");
            System.out.println("         waiting line    : " + originalAttraction.getWaitingCount()
                    + " => " + restoredAttraction.getWaitingCount() + " waiting, details match = " + sameWaiting);
            System.out.println("         history         : " + originalAttraction.getServedSeatCount()
                    + " => " + restoredAttraction.getServedSeatCount() + " visit(s), details match = " + sameHistory);
            System.out.println("         cycles          : " + originalAttraction.getCyclesCompleted()
                    + " => " + restoredAttraction.getCyclesCompleted() + ", same = " + sameCycles);
            System.out.println("         waiting details : " + describeVisitors(originalAttraction.getWaitingVisitors()));
            System.out.println("         restored waiting: " + describeVisitors(restoredAttraction.getWaitingVisitors()));
            System.out.println("         history details : " + describeVisitors(originalAttraction.getServiceHistory()));
            System.out.println("         restored history: " + describeVisitors(restoredAttraction.getServiceHistory()));

            if (!(sameType && sameName && sameBatch && sameZone && sameSpecifics && sameOperator
                    && sameWaiting && sameHistory && sameCycles)) {
                allMatch = false;
            }
        }
        return allMatch;
    }

    /**
     * Compares two lists of visitors entry by entry, including every stored attribute.
     *
     * @param original the visitors of the original park
     * @param restored the visitors of the restored park
     * @return {@code true} when both lists have the same size and the same entries in the
     *         same order
     */
    private static boolean visitorsMatch(List<Visitor> original, List<Visitor> restored) {
        if (original.size() != restored.size()) {
            return false;
        }
        for (int index = 0; index < original.size(); index++) {
            Visitor left = original.get(index);
            Visitor right = restored.get(index);
            if (!left.getId().equals(right.getId())
                    || !left.getName().equals(right.getName())
                    || left.getAge() != right.getAge()
                    || !left.getTicketType().equals(right.getTicketType())
                    || left.getHeightCm() != right.getHeightCm()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Compares the type-specific attributes of two attractions of the same kind.
     *
     * <p>A ride stores a height limit, a duration, a manufacturer, a top speed and a thrill
     * level; a show stores a stage, a duration, a genre and a performer count. All of them are
     * written to the backup and restored, so the verification checks them too; comparing only
     * the shared attributes would miss a broken ride or show record.</p>
     *
     * @param original the attraction of the original park
     * @param restored the matching attraction of the restored park
     * @return {@code true} when both are the same kind and their specific attributes match
     */
    private static boolean attractionSpecificsMatch(Attraction original, Attraction restored) {
        if (original instanceof Ride && restored instanceof Ride) {
            Ride originalRide = (Ride) original;
            Ride restoredRide = (Ride) restored;
            return originalRide.getMinimumHeightCm() == restoredRide.getMinimumHeightCm()
                    && originalRide.getDurationSeconds() == restoredRide.getDurationSeconds()
                    && originalRide.getManufacturer().equals(restoredRide.getManufacturer())
                    && originalRide.getTopSpeedKph() == restoredRide.getTopSpeedKph()
                    && originalRide.getThrillLevel() == restoredRide.getThrillLevel();
        }
        if (original instanceof Show && restored instanceof Show) {
            Show originalShow = (Show) original;
            Show restoredShow = (Show) restored;
            return originalShow.getStageName().equals(restoredShow.getStageName())
                    && originalShow.getDurationMinutes() == restoredShow.getDurationMinutes()
                    && originalShow.getGenre().equals(restoredShow.getGenre())
                    && originalShow.getPerformerCount() == restoredShow.getPerformerCount();
        }
        return false;
    }

    /**
     * Describes the type-specific values of an attraction for the verification output.
     *
     * @param attraction the attraction to describe
     * @return the ride or show specific details as readable text
     */
    private static String describeSpecifics(Attraction attraction) {
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            return "height " + ride.getMinimumHeightCm() + " cm, " + ride.getDurationSeconds()
                    + " s, " + ride.getManufacturer() + ", " + ride.getTopSpeedKph() + " km/h, "
                    + "thrill " + ride.getThrillLevel();
        }
        if (attraction instanceof Show) {
            Show show = (Show) attraction;
            return "stage \"" + show.getStageName() + "\", " + show.getDurationMinutes()
                    + " min, " + show.getGenre() + ", " + show.getPerformerCount()
                    + " performer(s)";
        }
        return "unknown attraction kind";
    }

    /**
     * Compares the operators of two attractions, including every field the backup stores.
     *
     * @param original the attraction of the original park
     * @param restored the matching attraction of the restored park
     * @return {@code true} when both have the same operator details, or both have no operator
     */
    private static boolean operatorsMatch(Attraction original, Attraction restored) {
        Staff originalOperator = original.getOperator();
        Staff restoredOperator = restored.getOperator();
        if (originalOperator == null || restoredOperator == null) {
            return originalOperator == restoredOperator;
        }
        return originalOperator.getId().equals(restoredOperator.getId())
                && originalOperator.getName().equals(restoredOperator.getName())
                && originalOperator.getAge() == restoredOperator.getAge()
                && originalOperator.getJobTitle().equals(restoredOperator.getJobTitle())
                && originalOperator.getYearsOfService() == restoredOperator.getYearsOfService()
                && originalOperator.getDepartment().equals(restoredOperator.getDepartment())
                && originalOperator.getCertificationLevel()
                        == restoredOperator.getCertificationLevel();
    }

    /**
     * Describes the operator of an attraction for a comparison line.
     *
     * @param attraction the attraction to describe
     * @return the operator's name and identifier, or {@code "none"} when no operator is set
     */
    private static String describeOperator(Attraction attraction) {
        if (!attraction.hasOperator()) {
            return "none";
        }
        return attraction.getOperator().getName() + " (ID " + attraction.getOperator().getId() + ")";
    }

    /**
     * Describes a list of visitors as name and identifier pairs.
     *
     * @param visitors the visitors to describe
     * @return a readable, semicolon-separated description
     */
    private static String describeVisitors(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            return "(nobody)";
        }
        String description = "";
        for (Visitor visitor : visitors) {
            if (description.length() > 0) {
                description = description + "; ";
            }
            description = description + visitor.getName() + " (ID " + visitor.getId() + ")";
        }
        return description;
    }

    /**
     * Prints one summary line per attraction of a park.
     *
     * @param park the park to describe
     */
    private static void printParkSummary(Park park) {
        for (Attraction attraction : park.getAttractions()) {
            System.out.println("  " + attraction.getLabel());
            System.out.println("    park zone: " + attraction.getZone());
            System.out.println("    operator : " + describeOperator(attraction));
            System.out.println("    waiting  : " + attraction.getWaitingCount() + " => "
                    + describeVisitors(attraction.getWaitingVisitors()));
            System.out.println("    history  : " + attraction.getServedSeatCount() + " => "
                    + describeVisitors(attraction.getServiceHistory()));
            System.out.println("    cycles   : " + attraction.getCyclesCompleted());
        }
    }

    /**
     * Writes a copy of a backup file with six deliberately broken lines inserted.
     *
     * <p>The copy is used to prove that a single malformed line is reported and skipped
     * without losing the rest of the data. Every reader and writer is closed in a
     * {@code finally} block, just like the production save and load code.</p>
     *
     * @param sourceFileName the valid backup file to copy
     * @param targetFileName the corrupted copy to create
     * @return {@code true} when the copy was written
     */
    private static boolean writeCorruptedBackupFile(String sourceFileName, String targetFileName) {
        BufferedReader reader = null;
        PrintWriter writer = null;
        try {
            reader = new BufferedReader(new FileReader(sourceFileName));
            writer = new PrintWriter(new FileWriter(targetFileName));
            int recordsCopied = 0;
            String line = reader.readLine();
            while (line != null) {
                writer.println(line);
                String trimmedLine = line.trim();
                if (!trimmedLine.isEmpty() && !trimmedLine.startsWith("#")) {
                    recordsCopied++;
                }
                // After the first real record (an ATTRACTION line) insert one line of each
                // kind of damage the reader is expected to survive. The attraction exists by
                // then, so the two QUEUE lines exercise the unknown-attraction and the
                // minimum-height rules as well.
                if (recordsCopied == 1) {
                    writer.println("ATTRACTION,RIDE,not-a-number,Broken Ride,2,0,"
                            + "Adventure Zone,120,90,Vekoma Rides,72,4");
                    // An invalid numeric value in the middle of a record must not leave a
                    // half-restored attraction behind: the record is validated before the
                    // attraction is registered with the park.
                    writer.println("ATTRACTION,RIDE,777,Broken Cycle Count,2,not-a-number,"
                            + "Adventure Zone,120,90,Vekoma Rides,72,4");
                    writer.println("SPACESHIP,601,this record type does not exist");
                    writer.println("QUEUE,999,2601,Alice Chen,27,Day Pass,168");
                    writer.println("OPERATOR,601");
                    // A well-formed queue record for a guest below the ride's minimum height:
                    // the ride's own admission rule refuses it and the line is skipped.
                    writer.println("QUEUE,601,2601,Alice Chen,27,Day Pass,100");
                }
                line = reader.readLine();
            }
            writer.flush();
            if (writer.checkError()) {
                System.out.println("[storage] Could not write the corrupted test file \"" + targetFileName + "\".");
                return false;
            }
            System.out.println("[storage] Wrote \"" + targetFileName
                    + "\": a copy of the backup with six deliberately broken lines inserted.");
            return true;
        } catch (IOException error) {
            System.out.println("[storage] Could not create the corrupted test file: " + error.getMessage());
            return false;
        } finally {
            closeReader(reader);
            if (writer != null) {
                // PrintWriter.close() does not throw; errors are reported through checkError.
                writer.close();
            }
        }
    }

    /**
     * Closes a reader and reports a close failure without losing the original work.
     *
     * @param reader the reader to close, may be null
     */
    private static void closeReader(BufferedReader reader) {
        if (reader == null) {
            return;
        }
        try {
            reader.close();
        } catch (IOException error) {
            System.out.println("[storage] Warning: could not close a reader: " + error.getMessage());
        }
    }

    /**
     * Deletes a temporary file, reporting the result.
     *
     * @param fileName the file to delete, may be missing
     */
    private static void deleteFileQuietly(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }
        if (file.delete()) {
            System.out.println("[storage] Temporary file \"" + fileName + "\" deleted after the test.");
        } else {
            System.out.println("[storage] Could not delete the temporary file \"" + fileName + "\".");
        }
    }

    // ======================================================================
    // PART 8 - RUNNING THE PARK CONCURRENTLY
    // ======================================================================

    /**
     * Demonstrates Part 8: several attractions running their cycles at the same time on
     * threads, one park-wide total updated by every thread, and {@code join()} used to wait
     * for all of them before the final total is reported.
     */
    private static void partEightConcurrentOperation() {
        printPartHeader(8, "RUNNING THE PARK CONCURRENTLY",
                "One Runnable per attraction on its own Thread, join() to wait for all, one park-wide total updated inside synchronized methods.");

        Park park = new Park();
        Staff david = new Staff("1301", "David Okafor", 31, "Ride Operator", 6, "Rides", 3);
        Staff emily = new Staff("1302", "Emily Tran", 45, "Show Manager", 18,
                "Entertainment", 4);
        Staff grace = new Staff("1303", "Grace Kim", 39, "Ride Operator", 11, "Rides", 2);

        Ride comet = new Ride("701", "Comet Racer", 3, "Thunder Valley", 125, 100,
                "Vekoma Rides", 95, 4);
        Show parade = new Show("702", "Sunset Parade", 5, "Main Street", "Main Stage", 25,
                "Parade", 24);
        Ride swing = new Ride("703", "Sky Swing", 2, "Adventure Zone", 120, 70,
                "Intamin", 85, 4);

        park.registerAttraction(comet);
        park.registerAttraction(parade);
        park.registerAttraction(swing);
        comet.assignOperator(david);
        parade.assignOperator(emily);
        swing.assignOperator(grace);

        // A pool of visitors. Reusing the same objects in several lines is legitimate: a
        // guest can spend the day visiting more than one attraction.
        List<Visitor> visitorPool = new ArrayList<Visitor>();
        for (int index = 1; index <= 8; index++) {
            visitorPool.add(new Visitor("25" + (index < 10 ? "0" + index : "" + index),
                    "Visitor " + index, 18 + index, "Day Pass"));
        }

        printSubSection("A. Filling the three waiting lines");
        for (int index = 0; index < 7; index++) {
            comet.addVisitorToWaitingLine(visitorPool.get(index));
        }
        for (int index = 0; index < 6; index++) {
            parade.addVisitorToWaitingLine(visitorPool.get(index));
        }
        for (int index = 0; index < 5; index++) {
            swing.addVisitorToWaitingLine(visitorPool.get(index));
        }
        System.out.println();
        System.out.println("Waiting lines: Comet " + comet.getWaitingCount() + ", Parade "
                + parade.getWaitingCount() + ", Sky Swing " + swing.getWaitingCount() + ".");
        System.out.println("Park-wide total before running: " + park.getTotalVisitorsServed());

        printSubSection("B. Starting one thread per attraction - they run at the same time");
        Thread cometThread = new Thread(new AttractionRunTask(park, comet, 3, 120), "Thread-Ride-701");
        Thread paradeThread = new Thread(new AttractionRunTask(park, parade, 3, 120), "Thread-Show-702");
        Thread swingThread = new Thread(new AttractionRunTask(park, swing, 3, 120), "Thread-Ride-703");
        cometThread.start();
        paradeThread.start();
        swingThread.start();
        System.out.println("Three threads started; their log lines below are interleaved because they overlap.");

        printSubSection("C. main waits for every thread to finish with join()");
        joinThread(cometThread);
        joinThread(paradeThread);
        joinThread(swingThread);
        System.out.println("All attraction threads have finished; main can now report the final total.");

        printSubSection("D. Final park-wide total reported after the concurrent run");
        park.reportSeatsPerAttraction();
        int reportedTotal = park.getTotalVisitorsServed();
        int seatsServed = park.getTotalSeatsServed();
        System.out.println("Park-wide total held by the shared counter : " + reportedTotal);
        System.out.println("Sum of the attractions' own seat counts     : " + seatsServed);
        if (reportedTotal == seatsServed) {
            System.out.println("[concurrent] MATCH: the synchronized counter recorded every served visitor exactly once.");
        } else {
            System.out.println("[concurrent] MISMATCH: the shared counter lost or duplicated an update.");
        }
        System.out.println();
        park.countDistinctVisitors();
    }

    /**
     * Waits for a thread to finish and keeps the program going if the wait is interrupted.
     *
     * @param thread the thread to wait for, must not be null
     */
    private static void joinThread(Thread thread) {
        try {
            thread.join();
        } catch (InterruptedException interrupted) {
            System.out.println("[concurrent] main was interrupted while waiting for "
                    + thread.getName() + ".");
            // Restore the interrupted flag now that the interruption has been handled.
            Thread.currentThread().interrupt();
        }
    }

    // ======================================================================
    // SHARED DEMONSTRATION HELPERS
    // ======================================================================

    /**
     * Prints the operator, waiting count, served count and cycle count of an attraction.
     *
     * @param attraction the attraction to describe
     */
    private static void printAttractionState(Attraction attraction) {
        System.out.println("  " + attraction.getLabel());
        System.out.println("    park zone    : " + attraction.getZone());
        System.out.println("    operator     : " + (attraction.hasOperator()
                ? attraction.getOperator().getName() : "none"));
        System.out.println("    waiting line : " + attraction.getWaitingCount() + " visitor(s)");
        System.out.println("    est. wait    : " + attraction.getEstimatedWaitMinutes()
                + " minute(s)");
        System.out.println("    served seats : " + attraction.getServedSeatCount() + " visit(s)");
        System.out.println("    cycles run   : " + attraction.getCyclesCompleted());
    }

    /**
     * Describes the ages of a list of visitors in their current order.
     *
     * @param visitors the visitors to describe
     * @return the ages between square brackets, for example {@code [27, 34, 19]}
     */
    private static String describeAges(List<Visitor> visitors) {
        String description = "";
        for (Visitor visitor : visitors) {
            if (description.length() > 0) {
                description = description + ", ";
            }
            description = description + visitor.getAge();
        }
        return "[" + description + "]";
    }

    /**
     * Repeats one character a number of times.
     *
     * <p>Written as a loop instead of a library call so the class stays inside the language
     * basics covered by the unit.</p>
     *
     * @param character the character to repeat
     * @param count     how many times to repeat it, must not be negative
     * @return a string made of {@code count} copies of the character
     */
    private static String repeat(char character, int count) {
        String text = "";
        for (int index = 0; index < count; index++) {
            text = text + character;
        }
        return text;
    }
}
