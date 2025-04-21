package jecs.core;

/**
 * GameLoader is a class that handles the loading of game resources and initialization
 * before the game loop starts.
 * GameLoader should handle all custom loadings needed before running the GameLoop.
 */
public abstract class GameLoader {

    /**
     * The run method is called to start the loading process.
     * This method should be overridden by subclasses to implement custom loading logic.
     */
    public abstract void run();

}
