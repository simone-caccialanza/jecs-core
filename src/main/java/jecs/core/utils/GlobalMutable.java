package jecs.core.utils;

import java.util.concurrent.atomic.AtomicInteger;

import static jecs.core.utils.GlobalConstants.MAX_ENTITY_NUMBER;


public final class GlobalMutable {
    public static volatile boolean running = true;
    private static final AtomicInteger entityId = new AtomicInteger();


    //No instances allowed
    private GlobalMutable() {
    }

    public static Integer getNextEntityId() {
        if (entityId.get() >= MAX_ENTITY_NUMBER) return -1;
        return entityId.getAndIncrement();
    }
}
