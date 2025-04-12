package jecs.core.clocks;

import static jecs.core.utils.GlobalConstants.FPS;

/**
 * Basic clock to decouple real time and virtual time using ticks
 */
public class GameClock {

    static {
        lastTime = System.nanoTime();
    }

    /**
     * Time between two virtual ticks
     */
    public static final double timePerTick = 1.0 / FPS;

    /**
     * Virtual ticks counter
     */
    public static long ticks = 0;

    /**
     * Support variable to track real time since last virtual tick
     */
    public static double delta;

    /**
     * The instant in real time of the last virtual tick
     */
    private static long lastTime;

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
        return delta >= timePerTick;
    }

    /**
     * Makes a tick
     */
    public static void tick() {
        delta -= timePerTick;
    }

}
