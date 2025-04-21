package jecs.core;

/**
 * Abstract class for game logic.
 * This class is used to define the game logic that will be executed
 * in the game loop.
 */
@SuppressWarnings("unused")
public abstract class GameLogic {

    private final Runnable runnableLogic;

    protected GameLogic(Runnable runnableLogic) {
        this.runnableLogic = runnableLogic;
    }

    /**
     * This method is called to update the game logic.
     * It runs the logic defined in the runnableLogic.
     */
    public void update() {
        assert runnableLogic != null;
        runnableLogic.run();
    }
}
