package jecs.core.utils;

import jecs.core.config.JecsConfig;

/**
 * Legacy constants bridge. Prefer {@link JecsConfig} and {@link jecs.core.registry.ComponentRegistry}.
 */
@SuppressWarnings({"unused", "java:S2386"})
public final class GlobalConstants {

    private static final JecsConfig CONFIG = JecsConfig.load();

    public static final int TICK_PER_SECOND = CONFIG.tickPerSecond();
    public static final short MAX_COMPONENTS_OF_EACH_TYPE = (short) CONFIG.maxComponentsOfEachType();
    public static final short MAX_ENTITY_NUMBER = (short) CONFIG.maxEntityNumber();
    public static final String PROJECT_PACKAGE = CONFIG.componentScanPackage();

    private GlobalConstants() {
    }

    public static JecsConfig config() {
        return CONFIG;
    }
}
