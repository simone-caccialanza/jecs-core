package jecs.core;

@SuppressWarnings("unused")
public abstract class GameLogic {

    private final Runnable runnableLogic;

    protected GameLogic(Runnable runnableLogic) {
        this.runnableLogic = runnableLogic;
    }

    public void update() {
        assert runnableLogic != null;
        runnableLogic.run();
    }
}
