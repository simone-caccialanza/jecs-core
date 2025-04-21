package jecs.core;

import java.util.*;
import java.util.stream.Collectors;

/**
 * EntityManager is responsible for creating and managing entities and their components.
 * It provides methods to create entities, add, remove, and retrieve components, and check for component existence.
 */
@SuppressWarnings("unused")
public class EntityManager {

    /**
     * A map that associates entity IDs with their corresponding archetypes.
     * This is used to quickly find the archetype of an entity when adding or removing components.
     */
    private static final Map<Integer, Archetype> entityToArchetype = new HashMap<>();
    /**
     * The next entity ID to be assigned. It is incremented each time a new entity is created.
     * This is used to ensure that each entity has a unique ID.
     */
    private static int nextEntityId = 0;

    protected EntityManager() {
    }

    /**
     * Creates a new entity with the specified initial components.
     * The entity is assigned a unique ID and its archetype is created based on the component types.
     *
     * @param initialComponents the initial components to be added to the entity
     * @return the ID of the newly created entity
     */
    public static int createEntity(ComponentBase... initialComponents) {
        Set<Class<? extends ComponentBase>> componentTypes = Arrays.stream(initialComponents)
                .map(ComponentBase::getClass)
                .collect(Collectors.toSet());

        Archetype archetype = ArchetypeManager.getOrCreateArchetype(componentTypes);

        int entityId = nextEntityId++;
        archetype.addEntity(entityId, initialComponents);
        entityToArchetype.put(entityId, archetype);

        return entityId;
    }

    /**
     * Adds a component to an existing entity.
     * If the entity already has the component, it is replaced.
     * The entity's archetype is updated to reflect the new component type.
     *
     * @param entityId  the ID of the entity to which the component will be added
     * @param component the component to be added
     * @param <T>       the type of the component
     */
    public static <T extends ComponentBase> void addComponent(int entityId, T component) {
        Archetype oldArchetype = entityToArchetype.get(entityId);
        if (oldArchetype == null) throw new IllegalArgumentException("Entity not found");

        Set<Class<? extends ComponentBase>> newTypes = new HashSet<>(oldArchetype.getComponentTypes());
        if (!newTypes.add(component.getClass())) return; // Already has component

        Archetype newArchetype = ArchetypeManager.getOrCreateArchetype(newTypes);

        // Migrate entity to the new archetype
        oldArchetype.transferTo(entityId, newArchetype);
        newArchetype.setComponent(entityId, component);

        entityToArchetype.put(entityId, newArchetype);
    }

    /**
     * Retrieves a component of a specific type from an entity.
     * If the entity does not have the component, null is returned.
     *
     * @param entityId the ID of the entity from which to retrieve the component
     * @param type     the class of the component to retrieve
     * @param <T>      the type of the component
     * @return the component of the specified type, or null if not found
     */
    public static <T extends ComponentBase> T getComponent(int entityId, Class<T> type) {
        Archetype archetype = entityToArchetype.get(entityId);
        return archetype != null ? archetype.getComponent(entityId, type) : null;
    }

    /**
     * Removes a component from an entity.
     * If the entity does not have the component, nothing happens.
     * The entity's archetype is updated to reflect the removal of the component type.
     *
     * @param entityId       the ID of the entity from which to remove the component
     * @param componentClass the class of the component to remove
     * @param <T>            the type of the component
     */
    public static <T extends ComponentBase> void removeComponent(int entityId, Class<T> componentClass) {
        Archetype oldArchetype = entityToArchetype.get(entityId);
        if (oldArchetype == null) return;

        Set<Class<? extends ComponentBase>> newTypes = new HashSet<>(oldArchetype.getComponentTypes());
        if (!newTypes.remove(componentClass)) return; // Doesn't have it

        Archetype newArchetype = ArchetypeManager.getOrCreateArchetype(newTypes);
        oldArchetype.transferTo(entityId, newArchetype);
        entityToArchetype.put(entityId, newArchetype);
    }

    /**
     * Checks if an entity has a specific component type.
     * This is useful for determining if an entity can perform certain actions or has certain capabilities.
     *
     * @param entityId       the ID of the entity to check
     * @param componentClass the class of the component to check for
     * @return true if the entity has the component, false otherwise
     */
    public static boolean hasComponent(int entityId, Class<?> componentClass) {
        Archetype archetype = entityToArchetype.get(entityId);
        return archetype != null && archetype.getComponentTypes().contains(componentClass);
    }

    /**
     * Retrieves all entities that have a specific component type.
     * This is useful for systems that need to process all entities with a certain capability.
     *
     * @param requiredComponents the component types to check for
     * @return a set of entity IDs that have all the specified component types
     */
    @SafeVarargs
    public static Set<Integer> getEntitiesWith(final Class<? extends ComponentBase>... requiredComponents) {
        return entityToArchetype.entrySet().stream()
                .filter(entry -> {
                    Set<Class<? extends ComponentBase>> types = entry.getValue().getComponentTypes();
                    for (Class<? extends ComponentBase> c : requiredComponents) {
                        if (!types.contains(c)) return false;
                    }
                    return true;
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

    /**
     * Retrieves the archetype associated with a specific entity ID.
     * This is useful for systems that need to know the archetype of an entity for processing.
     *
     * @param entityId the ID of the entity whose archetype is to be retrieved
     * @return the archetype associated with the entity, or null if not found
     */
    public static Archetype getEntityArchetype(int entityId) {
        return entityToArchetype.get(entityId);
    }

}

