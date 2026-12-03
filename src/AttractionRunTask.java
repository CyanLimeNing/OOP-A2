/**
 * The task that runs one attraction's cycles on its own thread (Part 8).
 *
 * <p>In a real park several attractions operate at the same time, so the demonstration
 * hands one {@code AttractionRunTask} to a {@link Thread} per attraction instead of calling
 * {@code runCycle()} in a loop in the main thread. Implementing {@link Runnable} is the
 * mechanism the unit covers for this: the task holds the work, a thread executes it, and the
 * main thread can {@code join()} the threads to wait until all of them have finished.</p>
 *
 * <p>After every cycle that actually served visitors, the task adds the number served to the
 * park-wide total through {@link Park#recordServedVisitors(int)}. That method is
 * synchronized, which is why the shared total stays correct even though every attraction
 * thread updates it concurrently.</p>
 *
 * <p>The brief mentions a thread pool as an optional further improvement. A
 * {@code java.util.concurrent.ExecutorService} is deliberately not used: it is outside the
 * concepts covered by the unit, so the covered alternative - one {@link Thread} per
 * attraction plus {@code join()} - achieves the same result.</p>
 *
 * @author Shuhang Zhang
 * @version 1.0
 */
public final class AttractionRunTask implements Runnable {

    /** Smallest accepted number of cycles to run. */
    public static final int MIN_CYCLES = 1;

    /** Largest accepted number of cycles to run. */
    public static final int MAX_CYCLES = 100;

    /** The park that holds the shared total the task updates. */
    private final Park park;

    /** The attraction this task operates. */
    private final Attraction attraction;

    /** How many cycles this task should attempt. */
    private final int cyclesToRun;

    /** How long to pause between cycles, so the threads really do overlap. */
    private final int pauseMillis;

    /**
     * Creates a task that runs an attraction for a number of cycles.
     *
     * @param park         the park whose shared total is updated, must not be null
     * @param attraction   the attraction to operate, must not be null
     * @param cyclesToRun  how many cycles to attempt, between {@link #MIN_CYCLES} and
     *                     {@link #MAX_CYCLES}
     * @param pauseMillis  pause between cycles in milliseconds, must not be negative
     * @throws IllegalArgumentException when an argument is invalid
     */
    public AttractionRunTask(Park park, Attraction attraction, int cyclesToRun, int pauseMillis) {
        if (park == null) {
            throw new IllegalArgumentException("A park is required to run an attraction.");
        }
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction is required to run a task.");
        }
        if (cyclesToRun < MIN_CYCLES || cyclesToRun > MAX_CYCLES) {
            throw new IllegalArgumentException("Cycles to run must be between " + MIN_CYCLES
                    + " and " + MAX_CYCLES + ", but was: " + cyclesToRun + ".");
        }
        if (pauseMillis < 0) {
            throw new IllegalArgumentException("The pause between cycles must not be negative, "
                    + "but was: " + pauseMillis + ".");
        }
        this.park = park;
        this.attraction = attraction;
        this.cyclesToRun = cyclesToRun;
        this.pauseMillis = pauseMillis;
    }

    /**
     * Runs the attraction's cycles on the calling thread and updates the park-wide total.
     *
     * <p>The task's own log lines carry the thread name, so the interleaved console output of
     * several attractions can be attributed to the thread that produced it. The line that logs
     * the shared total is printed by {@link Park} and is not thread-specific.</p>
     */
    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.println("[concurrent] " + threadName + " started: " + attraction.getLabel()
                + " will attempt " + cyclesToRun + " cycle(s).");
        for (int cycle = 1; cycle <= cyclesToRun; cycle++) {
            int served = attraction.runCycle();
            if (served > 0) {
                // The park-wide total is shared by every attraction thread, so the update goes
                // through the synchronized method in Park instead of touching a field here.
                park.recordServedVisitors(served);
                System.out.println("[concurrent] " + threadName + " reported " + served
                        + " served visitor(s) from " + attraction.getLabel() + ".");
            }
            if (pauseMillis > 0) {
                try {
                    // Sleeping between cycles is what makes the threads overlap instead of
                    // finishing one after another.
                    Thread.sleep(pauseMillis);
                } catch (InterruptedException interrupted) {
                    System.out.println("[concurrent] " + threadName
                            + " was interrupted and stops its run.");
                    // Restore the interrupted flag so the caller of this thread can see it.
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        System.out.println("[concurrent] " + threadName + " finished " + cyclesToRun
                + " cycle(s) at " + attraction.getLabel() + ".");
    }
}
