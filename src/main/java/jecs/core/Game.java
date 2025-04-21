package jecs.core;

/**
 * The Game class is the main entry point for the game. It initializes the game loader and game loop.
 * It is responsible for starting the game by running the game loader and starting the game loop.
 */
@SuppressWarnings("unused")
public class Game {

    private final GameLoader gameloader;
    private final GameLoop gameloop;

    public Game(GameLoader gameloader, GameLoop gameloop) {
        this.gameloader = gameloader;
        this.gameloop = gameloop;
    }

    /**
     * The start method initializes the game by running the game loader and starting the game loop.
     */
    public void start() {
        gameloader.run();
        gameloop.start();
    }
}
