package jecs.core;

import java.util.*;

import static jecs.core.utils.GlobalConstants.MAX_ENTITY_NUMBER;

@SuppressWarnings("unused")
public class Archetype implements Comparable<Archetype> {
    private final TreeSet<Class<? extends ComponentBase>> componentTypes;
    private final Map<Class<? extends ComponentBase>, SparseComponentStorage<? extends ComponentBase>> componentStores = new HashMap<>();
    private final Integer[] entityIds = new Integer[MAX_ENTITY_NUMBER];

    public Archetype(Set<Class<? extends ComponentBase>> componentTypes) {
        this.componentTypes = new TreeSet<>(Comparator.comparing(Class::getName));
        this.componentTypes.addAll(componentTypes);
        for (Class<? extends ComponentBase> type : componentTypes) {
            componentStores.put(type, new SparseComponentStorage<>());
        }
        Arrays.fill(entityIds, -1);
    }

    public boolean isEmpty() {
        return Arrays.stream(entityIds).allMatch(id -> id == -1);
    }

    public Set<Class<? extends ComponentBase>> getComponentTypes() {
        return componentTypes;
    }

    public void addEntity(int entityId, ComponentBase... components) {
        int index = insert(entityIds, entityId);

        for (ComponentBase c : components) {
            SparseComponentStorage<? extends ComponentBase> storage = getTypedStore(c.getClass());
            storage.set(index, c.castToChild(c));
        }
    }

    private int insert(Integer[] entityIds, int entityId) {
        for (int i = 0; i < entityIds.length; i++) {
            if (entityIds[i] == -1) {
                entityIds[i] = entityId;
                return i;
            }
        }
        return -1; // No space left
    }

    public <T extends ComponentBase> void setComponent(int entityId, T component) {
        int index = getIndexFromEntityId(entityId);
        getTypedStore(component.getClass()).set(index, component);
    }

    public <T extends ComponentBase> T getComponent(int entityId, Class<T> type) {
        int index = getIndexFromEntityId(entityId);
        var store = getTypedStore(type);
        if (store == null) return null;
        var component = store.get(index);
        return component.castToChild(component);
    }

    @SuppressWarnings("unchecked")
    public <T extends ComponentBase> List<T> getComponentsOfType(Class<T> type) {
        return (List<T>) getTypedStore(type).getAll();
    }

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

    public void removeEntity(int entityId) {
        int index = getIndexFromEntityId(entityId);
        entityIds[index] = -1;

        for (SparseComponentStorage<? extends ComponentBase> store : componentStores.values()) {
            store.remove(index);
        }
    }

    public int getEntityIdFromIndex(int index) {
        return entityIds[index];
    }

    private int getIndexFromEntityId(int entityId) {
        for (int i = 0; i < entityIds.length; i++) {
            if (entityIds[i].equals(entityId)) {
                return i;
            }
        }
        return -1; // Not found
    }

    @SuppressWarnings("unchecked")
    private <T extends ComponentBase> SparseComponentStorage<T> getTypedStore(Class<? extends ComponentBase> type) {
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