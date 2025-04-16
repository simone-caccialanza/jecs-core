package jecs.core;

@SuppressWarnings("unused")
public class Game {
    private final GameLoader gameloader;
    private final GameLoop gameloop;

    public Game(GameLoader gameloader, GameLoop gameloop) {
        this.gameloader = gameloader;
        this.gameloop = gameloop;
    }

    public void start() {
        gameloader.run();
        gameloop.start();
    }
}
