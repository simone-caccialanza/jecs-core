package jecs.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Immutable runtime configuration loaded from {@code jecs-constants.properties}.
 */
public final class JecsConfig {

    private static final String FILENAME = "jecs-constants.properties";

    private final int tickPerSecond;
    private final int maxComponentsOfEachType;
    private final int maxEntityNumber;
    private final String componentScanPackage;

    private JecsConfig(
            int tickPerSecond,
            int maxComponentsOfEachType,
            int maxEntityNumber,
            String componentScanPackage
    ) {
        this.tickPerSecond = tickPerSecond;
        this.maxComponentsOfEachType = maxComponentsOfEachType;
        this.maxEntityNumber = maxEntityNumber;
        this.componentScanPackage = componentScanPackage;
    }

    public static JecsConfig load() {
        return load(loadProperties());
    }

    public static JecsConfig load(Properties properties) {
        int tickPerSecond = parseInt(properties, "tick_per_second", properties.getProperty("fps"), 1);
        int maxComponentsOfEachType = parseInt(properties, "max_components_of_each_type", null, 100);
        int maxEntityNumber = parseInt(properties, "max_entity_number", null, 100);
        String componentScanPackage = properties.getProperty(
                "component_scan_package",
                properties.getProperty("project_source_package", "jecs.core")
        );
        return new JecsConfig(tickPerSecond, maxComponentsOfEachType, maxEntityNumber, componentScanPackage);
    }

    public static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream file = JecsConfig.class.getClassLoader().getResourceAsStream(FILENAME)) {
            if (file == null) {
                return properties;
            }
            properties.load(file);
        } catch (IOException exception) {
            throw new JecsInitializationException("Failed to load " + FILENAME, exception);
        }
        return properties;
    }

    private static int parseInt(Properties properties, String primaryKey, String fallbackValue, int defaultValue) {
        String value = properties.getProperty(primaryKey, fallbackValue);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new JecsInitializationException("Invalid integer for property '" + primaryKey + "': " + value, exception);
        }
    }

    public int tickPerSecond() {
        return tickPerSecond;
    }

    public int maxComponentsOfEachType() {
        return maxComponentsOfEachType;
    }

    public int maxEntityNumber() {
        return maxEntityNumber;
    }

    public String componentScanPackage() {
        return componentScanPackage;
    }
}
