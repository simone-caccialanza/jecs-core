package jecs.core.utils;


import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class GlobalConstants {

    public static final int FPS;
    public static final short MAX_COMPONENTS_OF_EACH_TYPE;
    public static final short MAX_ENTITY_NUMBER;
    public static final short MAP_WIDTH;
    public static final short MAP_LENGTH;
    public static final int NUM_OF_COMPONENTS;
    private static final String FILENAME = "jecs-constants.properties";

    static {

        NUM_OF_COMPONENTS = PathUtils.getClassesInPackage("org.townsimulator.components").size();

        Properties properties = loadConfigProperties();
        FPS = Integer.parseInt(properties.getProperty("fps", "1"));
        MAX_COMPONENTS_OF_EACH_TYPE = (short) Integer.parseInt(properties.getProperty("max_components_of_each_type", "100"));
        MAX_ENTITY_NUMBER = (short) Integer.parseInt(properties.getProperty("max_entity_number", "100"));
        MAP_WIDTH = (short) Integer.parseInt(properties.getProperty("map_width", "10"));
        MAP_LENGTH = (short) Integer.parseInt(properties.getProperty("map_length", "10"));
    }

    private GlobalConstants() {
    }

    private static Properties loadConfigProperties() {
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
