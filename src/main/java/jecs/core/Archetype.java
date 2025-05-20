package jecs.core;

import java.util.*;

import static jecs.core.utils.GlobalConstants.MAX_ENTITY_NUMBER;

/**
 * Archetype is a collection of components that can be used to group entities
 * with the same set of components.
 * It is used to optimize the storage and retrieval of components
 * for entities that share the same component types.
 */
@SuppressWarnings("unused")
public class Archetype implements Comparable<Archetype> {
    /**
     * The type of this archetype is defined by the set of component types it contains.
     * They are stored in a TreeSet because order of the component types is important to avoid duplicates.
     */
    private final TreeSet<Class<? extends ComponentBase>> componentTypes;
    /**
     * The component stores are used to store the components of the entities in this archetype.
     * Each component type has its own SparseComponentStorage.
     */
    private final Map<Class<? extends ComponentBase>, SparseComponentStorage<? extends ComponentBase>> componentStores = new HashMap<>();
    /**
     * The entityIds is used map the entities to their index in the component stores.
     */
    private final Integer[] entityIds = new Integer[MAX_ENTITY_NUMBER];

    // TODO chamge argument with varargs
    public Archetype(Set<Class<? extends ComponentBase>> componentTypes) {
        this.componentTypes = new TreeSet<>(Comparator.comparing(Class::getName));
        this.componentTypes.addAll(componentTypes);
        for (Class<? extends ComponentBase> type : componentTypes) {
            componentStores.put(type, new SparseComponentStorage<>());
        }
        Arrays.fill(entityIds, -1);
    }

    /**
     * Check if this archetype is empty. It means that it has no entities and saved entityIds are all -1.
     *
     * @return true if this archetype is empty, false otherwise
     */
    public boolean isEmpty() {
        return Arrays.stream(entityIds).allMatch(id -> id == -1);
    }

    /**
     * Get the component types of this archetype.
     *
     * @return the component types of this archetype
     */
    public Set<Class<? extends ComponentBase>> getComponentTypes() {
        return componentTypes;
    }

    /**
     * Add a new entity, without its archetype yet, to this archetype.
     *
     * @param entityId   the entity id
     * @param components the components of the entity
     */
    void addEntity(int entityId, ComponentBase... components) {
        int index = insert(entityIds, entityId);

        for (ComponentBase c : components) {
            SparseComponentStorage<? extends ComponentBase> storage = getTypedStore(c.getClass());
            storage.set(index, c.castToChild(c));
        }
    }

    /**
     * Insert a new entity id into the entityIds array.
     *
     * @param entityIds the entityIds array
     * @param entityId  the entity id to insert
     * @return the index of the inserted entity id, or -1 if there is no space left
     */
    private int insert(Integer[] entityIds, int entityId) {
        for (int i = 0; i < entityIds.length; i++) {
            if (entityIds[i] == -1) {
                entityIds[i] = entityId;
                return i;
            }
        }
        return -1; // No space left
    }

    /**
     * Set a component for an entity in this archetype.
     *
     * @param entityId  the entity id
     * @param component the component to set
     * @param <T>       the type of the component
     */
    public <T extends ComponentBase> void setComponent(int entityId, T component) {
        int index = getIndexFromEntityId(entityId);
        getTypedStore(component.getClass()).set(index, component);
    }

    /**
     * Get a component of a specific type for an entity in this archetype.
     *
     * @param entityId the entity id
     * @param type     the type of the component
     * @param <T>      the type of the component
     * @return the component of the specified type, or null if not found
     */
    public <T extends ComponentBase> T getComponent(int entityId, Class<T> type) {
        int index = getIndexFromEntityId(entityId);
        var store = getTypedStore(type);
        if (store == null) return null;
        var component = store.get(index);
        if (component == null) return null;
        return component.castToChild(component);
    }

    /**
     * Get all components of a specific type in this archetype.
     *
     * @param type the type of the component
     * @param <T>  the type of the component
     * @return a list of components of the specified type
     */
    @SuppressWarnings("unchecked")
    public <T extends ComponentBase> List<T> getComponentsOfType(Class<T> type) {
        return (List<T>) getTypedStore(type).getAll();
    }

    /**
     * Transfer an entity from this archetype to another archetype.
     *
     * @param entityId the entity id
     * @param target   the target archetype
     */
    public void transferTo(int entityId, Archetype target) {
        int index = getIndexFromEntityId(entityId);

        // Collect current components
        ComponentBase[] components = componentTypes.stream()
                .map(type -> type.cast(getTypedStore(type).get(index)))
                .toArray(ComponentBase[]::new);

        // Remove from current
        removeEntity(entityId);

        // Add to new archetype
        target.addEntity(entityId, components);
    }

    /**
     * Remove an entity from this archetype.
     *
     * @param entityId the entity id
     */
    public void removeEntity(int entityId) {
        int index = getIndexFromEntityId(entityId);
        entityIds[index] = -1;

        for (SparseComponentStorage<? extends ComponentBase> store : componentStores.values()) {
            store.remove(index);
        }
    }

    /**
     * Get the entity id from its index in this archetype.
     *
     * @param index the index of the entity
     * @return the entity id
     */
    public int getEntityIdFromIndex(int index) {
        return entityIds[index];
    }

    /**
     * Get the index of an entity id in this archetype.
     *
     * @param entityId the entity id
     * @return the index of the entity id, or -1 if not found
     */
    private int getIndexFromEntityId(int entityId) {
        for (int i = 0; i < entityIds.length; i++) {
            if (entityIds[i].equals(entityId)) {
                return i;
            }
        }
        return -1; // Not found
    }

    /**
     * Get the SparseComponentStorage for a specific component type.
     *
     * @param type the type of the component
     * @param <T>  the type of the component
     * @return the SparseComponentStorage for the specified type
     */
    @SuppressWarnings("unchecked")
    private <T extends ComponentBase> SparseComponentStorage<T> getTypedStore(Class<? extends ComponentBase> type) {
        var store = componentStores.get(type);
        if (store == null) {
            componentStores.put(type, new SparseComponentStorage<>());
        }
        return (SparseComponentStorage<T>) componentStores.get(type);
    }

    @Override
    public int compareTo(Archetype o) {
        var thisIterator = this.componentTypes.iterator();
        var otherIterator = o.componentTypes.iterator();

        // this is based on the order of the components, they are stored in a TreeSet
        while (thisIterator.hasNext() && otherIterator.hasNext()) {
            int comparison = thisIterator.next().getName().compareTo(otherIterator.next().getName());
            if (comparison != 0) {
                return comparison;
            }
        }
        if (thisIterator.hasNext()) {
            return 1; // this has more components
        } else if (otherIterator.hasNext()) {
            return -1; // other has more components
        }
        return 0;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Archetype archetype = (Archetype) obj;
        return Objects.equals(componentTypes, archetype.componentTypes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(componentTypes);
    }
}