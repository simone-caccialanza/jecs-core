package jecs.core;

import java.util.function.Consumer;

/**
 * This class is the base for all game loops.
 * It is used to run the game logic.
 */
public abstract class GameLoop {

    protected final Consumer<GameLogic> runnableLoopLogic;
    protected final GameLogic gameLogic;

    protected GameLoop(Consumer<GameLogic> runnableLoopLogic, GameLogic gameLogic) {
        this.runnableLoopLogic = runnableLoopLogic;
        this.gameLogic = gameLogic;
    }

    /**
     * This method is used to start the game loop.
     */
    void start() {
        assert runnableLoopLogic != null;
        runnableLoopLogic.accept(gameLogic);
    }


}
