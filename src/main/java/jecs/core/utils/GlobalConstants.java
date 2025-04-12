package jecs.core.utils;


import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class GlobalConstants {

    private static final String FILENAME = "jecs-constants.properties";

    public static int FPS;
    public static short MAX_COMPONENTS_OF_EACH_TYPE;
    public static short MAX_ENTITY_NUMBER;
    public static short MAP_WIDTH;
    public static short MAP_LENGTH;
    public static int NUM_OF_COMPONENTS;

    static {
        loadConfig();
        NUM_OF_COMPONENTS = PathUtils.getClassesInPackage("org.townsimulator.components").size();
    }

    private GlobalConstants() {
    }

    private static void loadConfig() {
        try (InputStream file = GlobalConstants.class.getClassLoader().getResourceAsStream(FILENAME)) {
            Properties properties = new Properties();
            properties.load(file);

            FPS = Integer.parseInt(properties.getProperty("fps", "1"));
            MAX_COMPONENTS_OF_EACH_TYPE = (short) Integer.parseInt(properties.getProperty("max_components_of_each_type", "100"));
            MAX_ENTITY_NUMBER = (short) Integer.parseInt(properties.getProperty("max_entity_number", "100"));
            MAP_WIDTH = (short) Integer.parseInt(properties.getProperty("map_width", "10"));
            MAP_LENGTH = (short) Integer.parseInt(properties.getProperty("map_length", "10"));
        } catch (IOException e) {
            System.err.printf("Config file %s not found, using defaults.%n", FILENAME);
            System.err.println(e);
        }
    }


}
