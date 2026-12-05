import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads and writes the whole park's state as one plain-text backup file (Part 7).
 *
 * <p>The park has to survive a restart: its attractions, the operator of each attraction, the
 * visitors still waiting in each waiting line, and the visitors already recorded in each
 * service history. This class writes that state out with {@link #savePark(Park, String)} and
 * rebuilds it with {@link #loadParkInto(Park, String)}, and it reports every outcome on the
 * console, because console output is the only window into the running system.</p>
 *
 * <p><strong>Why one file instead of one file per attraction.</strong> A park is a single
 * coherent piece of state that is restored in one go, so keeping it in one file means the
 * restore has one stream to open, one stream to close and one place to report a failure.
 * One-file-per-attraction would need a directory listing to discover the files (which the
 * unit's taught I/O does not cover), would multiply the number of streams that must be closed
 * reliably, and could leave the park half restored when one attraction's file is missing.
 * The trade-off is that all writes go through one stream, which is irrelevant for a data set
 * that is rewritten as a whole. The file name is therefore a parameter with a sensible
 * default, {@link #DEFAULT_BACKUP_FILE_NAME}.</p>
 *
 * <p><strong>Format.</strong> One record per line, fields separated by commas, so a line can
 * be read back with {@link String#split(String, int)} and one object can be rebuilt per line.
 * Lines beginning with {@code #} are comments and blank lines are ignored, which is why the
 * file can carry a short header explaining the format. Records are written grouped by type,
 * in this order, and the loader expects the same order because it can only attach an operator,
 * a waiting visitor or a history visit to an attraction it has already rebuilt:</p>
 *
 * <pre>
 * ATTRACTION,RIDE,101,Rainbow Chaser,4,2,Adventure Zone,120,90,Vekoma Rides,72,4
 * ATTRACTION,SHOW,201,Starlight Parade,30,1,Main Street,Main Stage,25,Parade,24
 * OPERATOR,101,9001,David Okafor,31,Ride Operator,6,Rides,3
 * QUEUE,101,2001,Alice Chen,27,Annual Pass,168
 * HISTORY,101,2001,Alice Chen,27,Annual Pass,168
 * </pre>
 *
 * <p>An {@code ATTRACTION} line holds the kind ({@code RIDE} or {@code SHOW}), the shared data
 * (identifier, name, visitors per cycle, cycles completed, park zone) and then the
 * kind-specific values. A ride stores its minimum height in centimetres, its duration in
 * seconds, its manufacturer, its top speed in km/h and its thrill level; a show stores its
 * stage name, its duration in minutes, its genre and its performer count.</p>
 *
 * <p><strong>Limitation: a comma or a line break inside a text value is not supported.</strong>
 * Fields are split on commas and records on line breaks, so a comma or a line break inside an
 * attraction name, a staff or visitor name, a job title, a stage name or a ticket type could not
 * be stored faithfully. The park's own data contains none, so this is an accepted, documented
 * limitation rather than a hidden one. The save side is defensive about it: {@link #savePark}
 * checks the whole park before opening the file and refuses to write a backup it could not read
 * back, instead of reporting a success that would later lose data. If such a line somehow exists
 * in a file, the loader reports the malformed line and skips exactly that line instead of
 * corrupting the rest of the park.</p>
 *
 * <p><strong>Coping with failures.</strong> Reading and writing files can fail in ways the
 * compiler forces the code to handle, and the assignment requires that a failure never crashes
 * the program and never costs the rest of the data:</p>
 *
 * <ul>
 *   <li>a missing or unreadable file produces a {@link RestoreReport} with
 *       {@code succeeded == false} and a clear message, instead of an exception;</li>
 *   <li>a malformed line is reported with its file line number, counted, and skipped, and
 *       reading continues with the next line;</li>
 *   <li>every message names the file and what happened, so a failure is visible on the
 *       console.</li>
 * </ul>
 *
 * <p><strong>Resources are always closed.</strong> The writer in {@link #savePark} and the
 * reader in {@link #loadParkInto} are both closed in a {@code finally} block, which runs on
 * every path out of the method: after success, after a caught failure and after an unexpected
 * runtime problem. A failure to close is logged and never thrown, because by then the data has
 * already been saved or restored and losing that result to a close error would be worse. The
 * unit's material covers the explicit {@code finally} form rather than try-with-resources,
 * so the explicit {@code close()} calls are intentional.</p>
 *
 * <p>This class is a pure utility: it is {@code final}, has a private constructor and only
 * static methods, so it is never instantiated.</p>
 *
 * @author Shuhang Zhang
 * @version 1.1
 */
public final class ParkStorage {

    /** Default name of the backup file, used when the caller does not choose another. */
    public static final String DEFAULT_BACKUP_FILE_NAME = "park_backup.txt";

    /** Prefix that marks a comment line, both when writing and when reading. */
    private static final String COMMENT_PREFIX = "#";

    /** Field separator of a record line. */
    private static final String SEPARATOR = ",";

    /** Record type name of an attraction line. */
    private static final String RECORD_ATTRACTION = "ATTRACTION";

    /** Record type name of an operator line. */
    private static final String RECORD_OPERATOR = "OPERATOR";

    /** Record type name of a waiting-line line. */
    private static final String RECORD_QUEUE = "QUEUE";

    /** Record type name of a service-history line. */
    private static final String RECORD_HISTORY = "HISTORY";

    /** Kind marker of a ride inside an attraction record. */
    private static final String KIND_RIDE = "RIDE";

    /** Kind marker of a show inside an attraction record. */
    private static final String KIND_SHOW = "SHOW";

    /**
     * Number of fields in a ride record: record type, kind, identifier, name, visitors per
     * cycle, cycles completed, park zone, minimum height, duration, manufacturer, top speed and
     * thrill level.
     */
    private static final int RIDE_ATTRACTION_FIELD_COUNT = 12;

    /**
     * Number of fields in a show record: record type, kind, identifier, name, visitors per
     * cycle, cycles completed, park zone, stage name, duration, genre and performer count.
     */
    private static final int SHOW_ATTRACTION_FIELD_COUNT = 11;

    /**
     * Number of fields in an operator record: record type, attraction identifier, staff
     * identifier, staff name, age, job title, years of service, department and certification
     * level.
     */
    private static final int OPERATOR_FIELD_COUNT = 9;

    /**
     * Number of fields in a waiting-line or service-history record: record type, attraction
     * identifier, visitor identifier, visitor name, age, ticket type and height.
     */
    private static final int VISITOR_RECORD_FIELD_COUNT = 7;

    /**
     * Private constructor: a utility class must never be instantiated.
     */
    private ParkStorage() {
        // Utility class.
    }

    /**
     * Saves the park to the default backup file, {@link #DEFAULT_BACKUP_FILE_NAME}.
     *
     * <p>This is a convenience overload; it behaves exactly like
     * {@link #savePark(Park, String)}.</p>
     *
     * @param park the park whose state should be saved, must not be null
     * @return {@code true} when the backup was written completely, {@code false} when it was
     *         not
     * @throws IllegalArgumentException when the park is null
     */
    public static boolean savePark(Park park) {
        return savePark(park, DEFAULT_BACKUP_FILE_NAME);
    }

    /**
     * Loads the default backup file, {@link #DEFAULT_BACKUP_FILE_NAME}, into the given park.
     *
     * <p>This is a convenience overload; it behaves exactly like
     * {@link #loadParkInto(Park, String)}.</p>
     *
     * @param park the park that should receive the restored state, must not be null
     * @return a report describing what was restored, or why nothing could be
     * @throws IllegalArgumentException when the park is null
     */
    public static RestoreReport loadParkInto(Park park) {
        return loadParkInto(park, DEFAULT_BACKUP_FILE_NAME);
    }

    /**
     * Writes the whole park to a backup file.
     *
     * <p>The method writes a short comment header, then all attraction records, then one
     * operator record per attraction that has an operator, then the waiting lines and finally
     * the service histories. It flushes the stream, checks the stream for a write error, logs
     * the counts it saved, and returns whether the backup completed. An I/O failure is
     * reported and turned into {@code false}, never thrown, so the demonstration can carry on
     * and test the failure path. The writer is closed in a {@code finally} block whatever
     * happens.</p>
     *
     * @param park     the park whose state should be saved, must not be null
     * @param fileName name of the backup file to write, must not be blank
     * @return {@code true} when the backup was written completely, {@code false} when it was
     *         not
     * @throws IllegalArgumentException when the park is null or the file name is blank
     */
    public static boolean savePark(Park park, String fileName) {
        if (park == null) {
            throw new IllegalArgumentException("A park is required to save a backup.");
        }
        String backupFileName = ParkValidation.requireText(fileName, "Backup file name");
        // Check the whole park before opening the file: a "successful" save must never produce
        // a file that cannot be read back, so text the format cannot store is refused up front.
        String unsafeValue = findUnsafeTextField(park);
        if (unsafeValue != null) {
            System.out.println("[storage] Backup FAILED: " + unsafeValue + " contains a comma or "
                    + "a line break, which the one-record-per-line format cannot store; the park "
                    + "was not saved.");
            return false;
        }
        PrintWriter writer = null;
        try {
            // A PrintWriter around a FileWriter writes one line at a time with the platform
            // line separator and reports stream problems through checkError() rather than by
            // throwing from every print call.
            writer = new PrintWriter(new FileWriter(backupFileName));
            writeFileHeader(writer);
            int attractionsSaved = 0;
            int operatorsSaved = 0;
            int queuedVisitorsSaved = 0;
            int historyVisitorsSaved = 0;
            // Attraction records come first: a reader must know an attraction before it meets
            // a record that refers to it by identifier. Each walk over the park's attractions
            // is a small, cheap copy of the reference list and keeps the file grouped by
            // record type, which makes the file readable top to bottom.
            for (Attraction attraction : park.getAttractions()) {
                if (writeAttractionRecord(writer, attraction)) {
                    attractionsSaved++;
                }
            }
            writer.println(COMMENT_PREFIX + " --- operators: one line per attraction that "
                    + "has an operator ---");
            for (Attraction attraction : park.getAttractions()) {
                if (writeOperatorRecord(writer, attraction)) {
                    operatorsSaved++;
                }
            }
            writer.println(COMMENT_PREFIX + " --- waiting lines: front of the line first ---");
            for (Attraction attraction : park.getAttractions()) {
                queuedVisitorsSaved = queuedVisitorsSaved + writeQueueRecords(writer, attraction);
            }
            writer.println(COMMENT_PREFIX + " --- service history: in the order the visits "
                    + "happened ---");
            for (Attraction attraction : park.getAttractions()) {
                historyVisitorsSaved = historyVisitorsSaved
                        + writeHistoryRecords(writer, attraction);
            }
            writer.flush();
            if (writer.checkError()) {
                System.out.println("[storage] Backup FAILED: writing to \"" + backupFileName
                        + "\" did not finish; the disk may be full or the file is not writable.");
                return false;
            }
            System.out.println("[storage] Backup saved to \"" + backupFileName + "\": "
                    + attractionsSaved + " attraction(s), " + operatorsSaved + " operator(s), "
                    + queuedVisitorsSaved + " waiting visitor(s), " + historyVisitorsSaved
                    + " history visit(s).");
            return true;
        } catch (IOException error) {
            // The file could not be opened for writing (wrong path, no permission, ...).
            System.out.println("[storage] Backup FAILED: " + error.getMessage());
            return false;
        } finally {
            // Runs after success and after every failure, so the file is never left open.
            if (writer != null) {
                writer.close();
            }
        }
    }

    /**
     * Loads a backup file into a park, rebuilding its attractions, operators, waiting lines and
     * service histories.
     *
     * <p>The method never throws for a file problem. A missing file, an unreadable file and a
     * malformed line all produce a clear console message, and the outcome is returned as a
     * {@link RestoreReport}: a missing or unreadable file yields a failure report, while a file
     * that was read - even with a few bad lines skipped - yields a success report whose counts
     * say exactly what was rebuilt. Reading continues after each bad line, so one corrupt line
     * never costs the rest of the park's data. The reader is closed in a {@code finally} block
     * whatever happens, and a close failure is logged rather than thrown.</p>
     *
     * <p>The target park is expected to be empty, as it is when a backup is restored into a
     * fresh park. The restored records are added to whatever park is passed in, so loading into
     * a park that already holds attractions merges the two parks, and an identifier that already
     * exists there is reported and skipped like any other duplicate.</p>
     *
     * @param park     the park that should receive the restored state, must not be null
     * @param fileName name of the backup file to read, must not be blank
     * @return a report describing what was restored, or why nothing could be
     * @throws IllegalArgumentException when the park is null or the file name is blank
     */
    public static RestoreReport loadParkInto(Park park, String fileName) {
        if (park == null) {
            throw new IllegalArgumentException("A park is required to restore a backup into.");
        }
        String backupFileName = ParkValidation.requireText(fileName, "Backup file name");
        System.out.println("[restore] Loading backup from \"" + backupFileName
                + "\" into the park ...");
        BufferedReader reader = null;
        int attractionsRestored = 0;
        int operatorsRestored = 0;
        int queuedVisitorsRestored = 0;
        int historyVisitorsRestored = 0;
        int linesSkipped = 0;
        // A local map from attraction identifier to the attraction added to the park in this
        // run. It is needed because an OPERATOR, QUEUE or HISTORY line names its attraction by
        // identifier only. Keeping insertion order means the restored park's order matches the
        // file, which makes a second backup of the restored park identical to the first.
        Map<String, Attraction> restoredAttractions =
                new LinkedHashMap<String, Attraction>();
        try {
            reader = new BufferedReader(new FileReader(backupFileName));
            String line = reader.readLine();
            // Counting starts at 1 and includes comments and blank lines, so a skip message can
            // tell the reader exactly which file line to look at.
            int lineNumber = 1;
            while (line != null) {
                String trimmedLine = line.trim();
                if (!trimmedLine.isEmpty() && !trimmedLine.startsWith(COMMENT_PREFIX)) {
                    // The -1 limit keeps trailing empty fields, so the field count of a broken
                    // line is checked against what the file really contained.
                    String[] fields = trimmedLine.split(SEPARATOR, -1);
                    try {
                        String recordType = fields[0].trim();
                        if (RECORD_ATTRACTION.equals(recordType)) {
                            if (fields.length < 2) {
                                throw new IllegalArgumentException("an " + RECORD_ATTRACTION
                                        + " record needs at least 2 fields but had "
                                        + fields.length);
                            }
                            String kind = fields[1].trim();
                            if (!KIND_RIDE.equals(kind) && !KIND_SHOW.equals(kind)) {
                                throw new IllegalArgumentException("unknown attraction kind \""
                                        + kind + "\" (expected " + KIND_RIDE + " or "
                                        + KIND_SHOW + ")");
                            }
                            requireFieldCount(fields, KIND_RIDE.equals(kind)
                                    ? RIDE_ATTRACTION_FIELD_COUNT
                                    : SHOW_ATTRACTION_FIELD_COUNT,
                                    "a " + kind + " attraction record");
                            // Every value of the record is parsed and validated before the
                            // attraction is registered, so a record that turns out to be invalid
                            // is skipped cleanly instead of leaving a half-restored attraction in
                            // the park with its operator, queue and history records lost.
                            int cyclesCompleted = parseNumberField(fields[5],
                                    "cycles completed");
                            if (cyclesCompleted < 0) {
                                throw new IllegalArgumentException("cycles completed must not be "
                                        + "negative, but was " + cyclesCompleted);
                            }
                            Attraction attraction = createAttraction(fields);
                            // A backup that repeats an identifier cannot be restored faithfully
                            // because the park refuses the duplicate, so the line is reported and
                            // skipped rather than silently replacing the first attraction.
                            if (!park.registerAttraction(attraction)) {
                                throw new IllegalArgumentException("attraction ID "
                                        + attraction.getId() + " is already registered in the "
                                        + "park");
                            }
                            restoredAttractions.put(attraction.getId(), attraction);
                            attraction.restoreCyclesCompleted(cyclesCompleted);
                            attractionsRestored++;
                        } else if (RECORD_OPERATOR.equals(recordType)) {
                            requireFieldCount(fields, OPERATOR_FIELD_COUNT,
                                    "an " + RECORD_OPERATOR + " record");
                            Attraction attraction = findRestoredAttraction(restoredAttractions,
                                    fields[1], RECORD_OPERATOR);
                            Staff operator = new Staff(fields[2].trim(), fields[3].trim(),
                                    parseNumberField(fields[4], "operator age"),
                                    fields[5].trim(),
                                    parseNumberField(fields[6], "years of service"),
                                    fields[7].trim(),
                                    parseNumberField(fields[8], "certification level"));
                            attraction.assignOperator(operator);
                            operatorsRestored++;
                        } else if (RECORD_QUEUE.equals(recordType)) {
                            requireFieldCount(fields, VISITOR_RECORD_FIELD_COUNT,
                                    "a " + RECORD_QUEUE + " record");
                            Attraction attraction = findRestoredAttraction(restoredAttractions,
                                    fields[1], RECORD_QUEUE);
                            // Records are written front of the line first and adding always
                            // appends to the tail, so the waiting order is rebuilt exactly.
                            Visitor waitingVisitor = createVisitor(fields);
                            if (!attraction.addVisitorToWaitingLine(waitingVisitor)) {
                                // The attraction's own eligibility rule (for example a ride's
                                // minimum height) refuses this visitor, so the record is reported
                                // and skipped instead of being counted as restored.
                                throw new IllegalArgumentException("visitor ID "
                                        + waitingVisitor.getId() + " is not eligible for "
                                        + attraction.getLabel());
                            }
                            queuedVisitorsRestored++;
                        } else if (RECORD_HISTORY.equals(recordType)) {
                            requireFieldCount(fields, VISITOR_RECORD_FIELD_COUNT,
                                    "a " + RECORD_HISTORY + " record");
                            Attraction attraction = findRestoredAttraction(restoredAttractions,
                                    fields[1], RECORD_HISTORY);
                            attraction.recordVisitorInHistory(createVisitor(fields));
                            historyVisitorsRestored++;
                        } else {
                            throw new IllegalArgumentException("unknown record type \""
                                    + recordType + "\" (expected " + RECORD_ATTRACTION + ", "
                                    + RECORD_OPERATOR + ", " + RECORD_QUEUE + " or "
                                    + RECORD_HISTORY + ")");
                        }
                    } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException error) {
                        // One bad line is reported and skipped; the loop then reads the next
                        // line, so the rest of the park still loads. The two exceptions cover
                        // every way a line can be wrong: invalid values, invalid field counts
                        // and a record that refers to an attraction the file never defined.
                        System.out.println("[storage] Line " + lineNumber + " skipped: "
                                + error.getMessage());
                        linesSkipped++;
                    }
                }
                line = reader.readLine();
                lineNumber++;
            }
            System.out.println("[storage] Backup loaded from \"" + backupFileName + "\": "
                    + attractionsRestored + " attraction(s), " + operatorsRestored
                    + " operator(s), " + queuedVisitorsRestored + " waiting visitor(s), "
                    + historyVisitorsRestored + " history visit(s), " + linesSkipped
                    + " bad line(s) skipped.");
            return RestoreReport.success(backupFileName, attractionsRestored, operatorsRestored,
                    queuedVisitorsRestored, historyVisitorsRestored, linesSkipped);
        } catch (FileNotFoundException error) {
            // Caught before IOException because it is the more specific failure. Java throws
            // this exception both when the file is missing and when it exists but cannot be
            // opened, so File.exists() tells the two cases apart. The reason is written in
            // English on purpose: the operating system message would be localised and mixed
            // into an otherwise English report, and it can differ between machines.
            File backupFile = new File(backupFileName);
            String reason = backupFile.exists()
                    ? "The backup file exists but could not be opened (it may be a directory or "
                            + "it may not be readable)."
                    : "The backup file could not be found.";
            System.out.println("[storage] " + reason + " File: \"" + backupFileName + "\".");
            return RestoreReport.failure(backupFileName,
                    reason + " File: \"" + backupFileName + "\".");
        } catch (IOException error) {
            // The file exists but reading failed part-way; the counts collected so far are kept
            // so the caller can see how much of the park was rebuilt before the failure.
            System.out.println("[storage] Backup read FAILED: " + error.getMessage());
            return new RestoreReport(backupFileName, false,
                    "The backup file could not be read: " + error.getMessage(),
                    attractionsRestored, operatorsRestored, queuedVisitorsRestored,
                    historyVisitorsRestored, linesSkipped);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException closeError) {
                    // Already reported the real outcome; a close failure is logged only.
                    System.out.println("[storage] Warning: the backup file could not be closed "
                            + "cleanly: " + closeError.getMessage());
                }
            }
        }
    }

    /**
     * Writes the comment header that explains the file format to a human reader.
     *
     * <p>Every header line starts with {@code #}, so the loader ignores it; the header therefore
     * doubles as self-documentation of the format for the marker and for the demonstration.</p>
     *
     * @param writer the writer of the backup file, must not be null
     */
    private static void writeFileHeader(PrintWriter writer) {
        writer.println(COMMENT_PREFIX + " PROG2004 Assessment 2 - theme park backup (Part 7).");
        writer.println(COMMENT_PREFIX + " One record per line; fields are separated by commas; "
                + "lines beginning with " + COMMENT_PREFIX + " and blank lines are ignored.");
        writer.println(COMMENT_PREFIX + " Records are grouped: " + RECORD_ATTRACTION
                + ", then " + RECORD_OPERATOR + ", then " + RECORD_QUEUE + ", then "
                + RECORD_HISTORY + ".");
        writer.println(COMMENT_PREFIX + " " + RECORD_ATTRACTION + ",<" + KIND_RIDE + "|"
                + KIND_SHOW + ">,<id>,<name>,<visitorsPerCycle>,<cyclesCompleted>,<zone>,"
                + "<kindSpecificFields>");
        writer.println(COMMENT_PREFIX + "   " + KIND_RIDE
                + ": minimum height (cm), duration (seconds), manufacturer, top speed (km/h), "
                + "thrill level");
        writer.println(COMMENT_PREFIX + "   " + KIND_SHOW
                + ": stage name, duration (minutes), genre, performer count");
        writer.println(COMMENT_PREFIX + " " + RECORD_OPERATOR
                + ",<attractionId>,<staffId>,<staffName>,<age>,<jobTitle>,<yearsOfService>,"
                + "<department>,<certificationLevel>");
        writer.println(COMMENT_PREFIX + " " + RECORD_QUEUE
                + ",<attractionId>,<visitorId>,<visitorName>,<age>,<ticketType>,<heightCm>");
        writer.println(COMMENT_PREFIX + " " + RECORD_HISTORY
                + ",<attractionId>,<visitorId>,<visitorName>,<age>,<ticketType>,<heightCm>");
    }

    /**
     * Writes the attraction record of one attraction, or reports that its kind is unknown.
     *
     * <p>The kind-specific values are read from the concrete class, so a ride stores its
     * physical details and a show stores its stage, production details and cast size.</p>
     *
     * @param writer     the writer of the backup file, must not be null
     * @param attraction the attraction to save, must not be null
     * @return {@code true} when a record was written, {@code false} when the kind is unknown
     */
    private static boolean writeAttractionRecord(PrintWriter writer, Attraction attraction) {
        // The middle of the record is the same for both kinds - identifier, name, visitors per
        // cycle, cycles completed and park zone - so it is built once and only the kind-specific
        // values at the end differ.
        String sharedFields = attraction.getId() + SEPARATOR + attraction.getName() + SEPARATOR
                + attraction.getVisitorsPerCycle() + SEPARATOR
                + attraction.getCyclesCompleted() + SEPARATOR + attraction.getZone() + SEPARATOR;
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            writer.println(RECORD_ATTRACTION + SEPARATOR + KIND_RIDE + SEPARATOR + sharedFields
                    + ride.getMinimumHeightCm() + SEPARATOR + ride.getDurationSeconds() + SEPARATOR
                    + ride.getManufacturer() + SEPARATOR + ride.getTopSpeedKph() + SEPARATOR
                    + ride.getThrillLevel());
            return true;
        }
        if (attraction instanceof Show) {
            Show show = (Show) attraction;
            writer.println(RECORD_ATTRACTION + SEPARATOR + KIND_SHOW + SEPARATOR + sharedFields
                    + show.getStageName() + SEPARATOR + show.getDurationMinutes() + SEPARATOR
                    + show.getGenre() + SEPARATOR + show.getPerformerCount());
            return true;
        }
        // Defensive: Attraction is abstract and both subclasses are final, so this can only
        // happen if a new kind is added later without teaching this class about it.
        System.out.println("[storage] Attraction " + attraction.getLabel()
                + " was not saved: its kind is not supported by this backup format.");
        return false;
    }

    /**
     * Writes the operator record of one attraction when it has an operator.
     *
     * @param writer     the writer of the backup file, must not be null
     * @param attraction the attraction whose operator should be saved, must not be null
     * @return {@code true} when a record was written, {@code false} when no operator is assigned
     */
    private static boolean writeOperatorRecord(PrintWriter writer, Attraction attraction) {
        Staff operator = attraction.getOperator();
        if (operator == null) {
            // An attraction without an operator has nothing to save; the absence itself is
            // restored by simply not meeting an OPERATOR record for it.
            return false;
        }
        writer.println(RECORD_OPERATOR + SEPARATOR + attraction.getId() + SEPARATOR
                + operator.getId() + SEPARATOR + operator.getName() + SEPARATOR
                + operator.getAge() + SEPARATOR + operator.getJobTitle() + SEPARATOR
                + operator.getYearsOfService() + SEPARATOR + operator.getDepartment() + SEPARATOR
                + operator.getCertificationLevel());
        return true;
    }

    /**
     * Writes one record per visitor still waiting in the attraction's line, front first.
     *
     * @param writer     the writer of the backup file, must not be null
     * @param attraction the attraction whose waiting line should be saved, must not be null
     * @return the number of records written
     */
    private static int writeQueueRecords(PrintWriter writer, Attraction attraction) {
        int recordsWritten = 0;
        // getWaitingVisitors returns the line in arrival order, so writing it in that order
        // preserves who is first when the park is restored.
        for (Visitor visitor : attraction.getWaitingVisitors()) {
            writer.println(buildVisitorRecord(RECORD_QUEUE, attraction.getId(), visitor));
            recordsWritten++;
        }
        return recordsWritten;
    }

    /**
     * Writes one record per visit recorded in the attraction's service history.
     *
     * <p>The history keeps repeated visits, so a visitor who was served three times produces
     * three records and is restored the same way.</p>
     *
     * @param writer     the writer of the backup file, must not be null
     * @param attraction the attraction whose history should be saved, must not be null
     * @return the number of records written
     */
    private static int writeHistoryRecords(PrintWriter writer, Attraction attraction) {
        int recordsWritten = 0;
        for (Visitor visitor : attraction.getServiceHistory()) {
            writer.println(buildVisitorRecord(RECORD_HISTORY, attraction.getId(), visitor));
            recordsWritten++;
        }
        return recordsWritten;
    }

    /**
     * Builds one complete record line for a visitor.
     *
     * <p>The waiting-line and service-history records have the same shape, so the line is built
     * once here instead of twice.</p>
     *
     * @param recordType    the record type to write, either the queue or the history type
     * @param attractionId  the identifier of the attraction the record belongs to
     * @param visitor       the visitor to write, must not be null
     * @return the complete record line, without a line terminator
     */
    private static String buildVisitorRecord(String recordType, String attractionId,
            Visitor visitor) {
        return recordType + SEPARATOR + attractionId + SEPARATOR + visitor.getId() + SEPARATOR
                + visitor.getName() + SEPARATOR + visitor.getAge() + SEPARATOR
                + visitor.getTicketType() + SEPARATOR + visitor.getHeightCm();
    }

    /**
     * Rebuilds an attraction from the fields of an attraction record.
     *
     * <p>The kind-specific fields are interpreted according to the kind: a ride reads its
     * minimum height, duration, manufacturer, top speed and thrill level, while a show reads
     * its stage name, duration, genre and performer count. Every value is validated by the
     * constructor of the concrete class, so an impossible value (for example a negative height)
     * makes this method throw and the line is reported and skipped.</p>
     *
     * @param fields the fields of the record, already checked for the kind-specific count
     * @return the rebuilt attraction, not yet registered with the park
     * @throws IllegalArgumentException when the kind is unknown or a value is invalid
     */
    private static Attraction createAttraction(String[] fields) {
        String kind = fields[1].trim();
        String id = fields[2].trim();
        String name = fields[3].trim();
        int visitorsPerCycle = parseNumberField(fields[4], "visitors per cycle");
        String zone = fields[6].trim();
        if (KIND_RIDE.equals(kind)) {
            int minimumHeightCm = parseNumberField(fields[7], "minimum height in cm");
            int durationSeconds = parseNumberField(fields[8], "ride duration in seconds");
            String manufacturer = fields[9].trim();
            int topSpeedKph = parseNumberField(fields[10], "top speed in km/h");
            int thrillLevel = parseNumberField(fields[11], "thrill level");
            return new Ride(id, name, visitorsPerCycle, zone, minimumHeightCm, durationSeconds,
                    manufacturer, topSpeedKph, thrillLevel);
        }
        if (KIND_SHOW.equals(kind)) {
            String stageName = fields[7].trim();
            int durationMinutes = parseNumberField(fields[8], "show duration in minutes");
            String genre = fields[9].trim();
            int performerCount = parseNumberField(fields[10], "performer count");
            return new Show(id, name, visitorsPerCycle, zone, stageName, durationMinutes, genre,
                    performerCount);
        }
        throw new IllegalArgumentException("unknown attraction kind \"" + kind + "\" (expected "
                + KIND_RIDE + " or " + KIND_SHOW + ")");
    }

    /**
     * Rebuilds a visitor from the fields of a queue or history record.
     *
     * @param fields the fields of the record, already checked to number seven
     * @return the rebuilt visitor
     * @throws IllegalArgumentException when a value is invalid
     */
    private static Visitor createVisitor(String[] fields) {
        String id = fields[2].trim();
        String name = fields[3].trim();
        int age = parseNumberField(fields[4], "visitor age");
        String ticketType = fields[5].trim();
        int heightCm = parseNumberField(fields[6], "visitor height in cm");
        return new Visitor(id, name, age, ticketType, heightCm);
    }

    /**
     * Looks an already restored attraction up in the local map built while loading.
     *
     * @param restoredAttractions the attractions rebuilt so far, keyed by identifier
     * @param rawId               the identifier taken from the record
     * @param recordName          the record type that is being read, used in the error message
     * @return the matching attraction
     * @throws IllegalArgumentException when the file mentions an attraction it never defined
     */
    private static Attraction findRestoredAttraction(Map<String, Attraction> restoredAttractions,
            String rawId, String recordName) {
        String id = rawId.trim();
        Attraction attraction = restoredAttractions.get(id);
        if (attraction == null) {
            throw new IllegalArgumentException("this " + recordName
                    + " record refers to attraction ID \"" + id
                    + "\", which this backup did not define");
        }
        return attraction;
    }

    /**
     * Checks that a record has exactly the expected number of fields.
     *
     * <p>A count that does not match means the line is malformed - most often a missing value,
     * or a comma inside a value, which this format does not support - so the line is reported
     * with both numbers and skipped. The split keeps trailing empty fields, which is why a
     * missing last value still shows up as a field count problem.</p>
     *
     * @param fields            the fields of the record
     * @param expected          the number of fields this record type must have
     * @param recordDescription what kind of record this is, with its article, used in the error
     *                          message (for example {@code "an ATTRACTION record"})
     * @throws IllegalArgumentException when the number of fields is different
     */
    private static void requireFieldCount(String[] fields, int expected,
            String recordDescription) {
        if (fields.length != expected) {
            throw new IllegalArgumentException(recordDescription + " needs " + expected
                    + " fields but had " + fields.length);
        }
    }

    /**
     * Finds the first text value in the park that the backup format cannot represent.
     *
     * <p>The format puts one record on each line and separates the fields with commas, so a
     * comma or a line break inside a value would make the record unreadable. The save method
     * calls this check first so it can refuse the save instead of reporting success for a file
     * that could not be restored later.</p>
     *
     * @param park the park to check, must not be null
     * @return a description of the first offending value, or {@code null} when every value can
     *         be stored safely
     */
    private static String findUnsafeTextField(Park park) {
        for (Attraction attraction : park.getAttractions()) {
            String problem = describeUnsafeText(attraction.getName(), "attraction name");
            if (problem != null) {
                return problem;
            }
            if (attraction instanceof Ride) {
                problem = describeUnsafeText(((Ride) attraction).getManufacturer(),
                        "ride manufacturer");
                if (problem != null) {
                    return problem;
                }
            }
            if (attraction instanceof Show) {
                Show show = (Show) attraction;
                problem = describeUnsafeText(show.getStageName(), "stage name");
                if (problem != null) {
                    return problem;
                }
                problem = describeUnsafeText(show.getGenre(), "show genre");
                if (problem != null) {
                    return problem;
                }
            }
            Staff operator = attraction.getOperator();
            if (operator != null) {
                problem = describeUnsafeText(operator.getName(), "operator name");
                if (problem != null) {
                    return problem;
                }
                problem = describeUnsafeText(operator.getJobTitle(), "operator job title");
                if (problem != null) {
                    return problem;
                }
                problem = describeUnsafeText(operator.getDepartment(), "operator department");
                if (problem != null) {
                    return problem;
                }
            }
            for (Visitor visitor : attraction.getWaitingVisitors()) {
                problem = findUnsafeVisitorText(visitor);
                if (problem != null) {
                    return problem;
                }
            }
            for (Visitor visitor : attraction.getServiceHistory()) {
                problem = findUnsafeVisitorText(visitor);
                if (problem != null) {
                    return problem;
                }
            }
        }
        return null;
    }

    /**
     * Checks the visitor fields that a queue or history record stores.
     *
     * @param visitor the visitor to check, must not be null
     * @return a description of the first offending value, or {@code null} when both are safe
     */
    private static String findUnsafeVisitorText(Visitor visitor) {
        String problem = describeUnsafeText(visitor.getName(), "visitor name");
        if (problem != null) {
            return problem;
        }
        return describeUnsafeText(visitor.getTicketType(), "ticket type");
    }

    /**
     * Describes a value that contains a comma or a line break, or returns {@code null}.
     *
     * @param value     the value to check, must not be null
     * @param fieldName the field name used in the description
     * @return a description of the offending value, or {@code null} when it can be stored
     */
    private static String describeUnsafeText(String value, String fieldName) {
        if (value.indexOf(',') >= 0 || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            return "the " + fieldName + " \"" + value + "\"";
        }
        return null;
    }

    /**
     * Parses a whole-number field and turns a parse failure into a clear message.
     *
     * <p>{@link Integer#parseInt(String)} reports only the offending text, which would make a
     * skip message hard to act on; this helper names the field that was wrong instead.</p>
     *
     * @param raw       the text of the field
     * @param fieldName the name of the field, used in the error message
     * @return the parsed number
     * @throws IllegalArgumentException when the field is not a whole number
     */
    private static int parseNumberField(String raw, String fieldName) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(fieldName + " must be a whole number, but was \""
                    + raw.trim() + "\"");
        }
    }
}
