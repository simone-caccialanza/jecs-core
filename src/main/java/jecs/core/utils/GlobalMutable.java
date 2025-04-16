package jecs.core.utils;

@SuppressWarnings({"unused", "java:S1444", "java:S1104"})
public final class GlobalMutable {
    public static volatile boolean running = true;


    //No instances allowed
    private GlobalMutable() {
    }
}
