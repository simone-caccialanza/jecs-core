package jecs.core.utils;


import jecs.core.ComponentBase;
import jecs.core.annotation.JecsComponent;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import static java.lang.System.exit;

/**
 * GlobalConstants is a utility class that holds global constants for the Jecs framework.
 * It includes parameters from the configuration file.
 */
@SuppressWarnings({"unused", "java:S2386"})
public final class GlobalConstants {

    public static final int TICK_PER_SECOND;
    public static final short MAX_COMPONENTS_OF_EACH_TYPE;
    public static final short MAX_ENTITY_NUMBER;
    public static final short MAP_WIDTH;
    public static final short MAP_LENGTH;
    public static final int NUM_OF_COMPONENTS;
    public static final Map<Class<? extends ComponentBase>, Integer> COMPONENT_TYPE_TO_INDEX_MAP;
    private static final String FILENAME = "jecs-constants.properties";
    public static final String PROJECT_PACKAGE;

    static {


        Properties properties = loadConfigProperties();
        TICK_PER_SECOND = Integer.parseInt(properties.getProperty("tick_per_second", "1"));
        MAX_COMPONENTS_OF_EACH_TYPE = (short) Integer.parseInt(properties.getProperty("max_components_of_each_type", "100"));
        MAX_ENTITY_NUMBER = (short) Integer.parseInt(properties.getProperty("max_entity_number", "100"));
        MAP_WIDTH = (short) Integer.parseInt(properties.getProperty("map_width", "10"));
        MAP_LENGTH = (short) Integer.parseInt(properties.getProperty("map_length", "10"));
        PROJECT_PACKAGE = properties.getProperty("project_source_package", "jecs.core");

        NUM_OF_COMPONENTS = getComponentsClasses().size();
        COMPONENT_TYPE_TO_INDEX_MAP = loadComponents();
    }

    private GlobalConstants() {
    }

    @SuppressWarnings("unchecked")
    private static Map<Class<? extends ComponentBase>, Integer> loadComponents() {
        return getComponentsClasses().stream()
                .collect(Collectors.toMap(
                        clazz -> (Class<? extends ComponentBase>) clazz,
                        clazz -> {
                            try {
                                return (Integer) clazz.getMethod("tableIndex").invoke(null);
                            } catch (Exception e) {
                                exit(-1);
                            }
                            return -1; // This line will never be reached, but is needed to satisfy the compiler
                        }
                ));
    }

    private static Collection<Class<?>> getComponentsClasses() {
        return PathUtils.getClassesInPackages(PathUtils.getAllDirectoriesInProject()).stream()
                .filter(clazz -> Arrays.stream(clazz.getAnnotations()).anyMatch(annotation -> annotation.annotationType().equals(JecsComponent.class)))
                .toList();
    }

    public static Properties loadConfigProperties() {
        Properties properties = new Properties();
        try (InputStream file = GlobalConstants.class.getClassLoader().getResourceAsStream(FILENAME)) {
            properties.load(file);
        } catch (IOException e) {
            System.err.printf("Config file %s not found, using defaults.%n", FILENAME);
            System.err.println(e);
        }
        return properties;
    }


}
