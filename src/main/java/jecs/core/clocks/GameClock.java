package jecs.core.clocks;

import static jecs.core.utils.GlobalConstants.TICK_PER_SECOND;

/**
 * Basic clock to decouple real time and virtual time using ticks
 */
@SuppressWarnings({"java:S1104","unused"})
public class GameClock {

    /**
     * Time between two virtual ticks
     */
    public static final double TIME_PER_TICK = 1.0 / TICK_PER_SECOND;
    /**
     * Virtual ticks counter
     */
    @SuppressWarnings("java:S1444")
    public static long ticks;
    /**
     * Support variable to track real time since last virtual tick
     */
    @SuppressWarnings("java:S1444")
    public static double delta;
    /**
     * The instant in real time of the last virtual tick
     */
    private static long lastTime;

    static {
        lastTime = System.nanoTime();
        ticks = 0;
    }

    protected GameClock() {
    }

    /**
     * Makes a tick and updates delta and lastTime support variables
     */
    public static void update() {
        long now = System.nanoTime();
        delta += (now - lastTime) / 1_000_000_000.0; //Convert nanoseconds to seconds
        lastTime = now;
        ticks++;
        System.out.println("TICKS: " + ticks);
    }

    /**
     * Check if the clock should make a virtual tick
     *
     * @return true if it's time to tick
     */
    public static boolean shouldTick() {
        return delta >= TIME_PER_TICK;
    }

    /**
     * Makes a tick
     */
    public static void tick() {
        delta -= TIME_PER_TICK;
    }

}
