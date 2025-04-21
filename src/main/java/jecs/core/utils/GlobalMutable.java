package jecs.core.utils;

/**
 * GlobalMutable is a utility class that contains mutable global variables.
 */
@SuppressWarnings({"unused", "java:S1444", "java:S1104"})
public final class GlobalMutable {
    public static volatile boolean running = true;

    //No instances allowed
    private GlobalMutable() {
    }
}
