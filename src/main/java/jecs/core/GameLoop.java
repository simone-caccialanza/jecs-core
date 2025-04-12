package jecs.core;

import java.util.function.Consumer;

/**
 * I don't know how to make it without a loop :D
 */
public abstract class GameLoop {

    private final Consumer<GameLogic> runnableLoopLogic;
    private final GameLogic gameLogic;

    protected GameLoop(Consumer<GameLogic> runnableLoopLogic, GameLogic gameLogic) {
        this.runnableLoopLogic = runnableLoopLogic;
        this.gameLogic = gameLogic;
    }

    /**
     * It runs :O
     */
    void start() {
        assert runnableLoopLogic != null;
        runnableLoopLogic.accept(gameLogic);
    }


}
