package jecs.core;

import java.util.function.BooleanSupplier;

/**
 * Legacy loop that repeatedly invokes {@link GameLogic#update()}.
 */
public final class GameLogicLoop extends GameLoop {

    private final GameLogic gameLogic;
    private final BooleanSupplier running;

    public GameLogicLoop(GameLogic gameLogic) {
        this(gameLogic, () -> true);
    }

    public GameLogicLoop(GameLogic gameLogic, BooleanSupplier running) {
        this.gameLogic = gameLogic;
        this.running = running;
    }

    @Override
    public void start() {
        while (running.getAsBoolean()) {
            gameLogic.update();
        }
    }
}
