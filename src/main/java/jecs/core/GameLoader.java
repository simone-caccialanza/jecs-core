package jecs.core;

import java.lang.reflect.InvocationTargetException;

/**
 * GameLoader should handle all custom loadings needed before running the GameLoop
 */
public class GameLoader {

    public void run() {
        processAnnotations();
        //TODO move this into processAnnotations() when annotation package is completed
    }

    protected void processAnnotations() {
    }

    /**
     * Calls init() method in all classes marked with @HasInit
     */
    // This can be parametrized using a tag and a function as input
    protected void callInitInMarkedClass(Class<?> clz) {
        try {
            clz.getDeclaredMethod("init").invoke(clz);
        } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

}
