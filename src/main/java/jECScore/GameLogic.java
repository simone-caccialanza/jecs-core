package jECScore;

import jECScore.utils.GlobalMutable;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;

import static jECScore.utils.GlobalConstants.MAX_ENTITY_NUMBER;

public abstract class GameLogic {

    public static Vector<Archetype> entityIndex = new Vector<>(MAX_ENTITY_NUMBER, MAX_ENTITY_NUMBER);

    static {
        assert MAX_ENTITY_NUMBER > 0;
        entityIndex.setSize(MAX_ENTITY_NUMBER);
    }

    private final Runnable runnableLogic;

    protected GameLogic(Runnable runnableLogic) {
        this.runnableLogic = runnableLogic;
    }

    public void update() {
        assert runnableLogic != null;
        runnableLogic.run();
    }
}
