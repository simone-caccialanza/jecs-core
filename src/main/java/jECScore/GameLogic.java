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

    /**
     * Adds a new entity to entity index and updates Archetypes
     *
     * @param components starting components of the new entity
     */
    public static int addEntityWithComponents(List<? extends ComponentBase> components) {
        Vector<Class<? extends ComponentBase>> type = new Vector<>(components.stream()
                .map(it -> it.getClass())
                .sorted(Comparator.comparing(Class::getName))
                .toList()
        );
        int entityId = GlobalMutable.getNextEntityId();

        entityIndex.set(entityId, Archetype.getArchetype(type));


        var boolResult = Archetype.archetypeIndex.get(type).addComponents(components);
        if (boolResult) {
            System.out.println("Some components added to entity " + entityId);
        } else {
            System.out.println("Error occurred during adding components to entity " + entityId);
        }

        return entityId;
    }

    /**
     * If type exists, gets the archetype from the archetype index.
     * Otherwise, it creates a new Archetype in the index.
     *
     * @param type the type of the wanted Archetype
     * @return the Archetype with the given type
     */
    static Archetype retrieveArchetype(Collection<Class<? extends ComponentBase>> type) {
        var orderedType = new Vector<>(type.stream().sorted(Comparator.comparing(Class::getName)).toList());
        if (Archetype.archetypeIndex.containsKey(orderedType)) return Archetype.archetypeIndex.get(orderedType);

        return null;
    }
}
