package jecs.core;

import java.util.*;

public class Archetype {
    private final Set<Class<? extends ComponentBase>> componentTypes;
    private final Map<Class<? extends ComponentBase>, SparseComponentStorage<? extends ComponentBase>> componentStores = new HashMap<>();
    private final List<Integer> entityIds = new ArrayList<>();
    private final Map<Integer, Integer> entityToIndex = new HashMap<>();

    public Archetype(Set<Class<? extends ComponentBase>> componentTypes) {
        this.componentTypes = Set.copyOf(componentTypes);
        for (Class<? extends ComponentBase> type : componentTypes) {
            componentStores.put(type, new SparseComponentStorage<>());
        }
    }

    public boolean isEmpty() {
        return entityIds.isEmpty();
    }

    public Set<Class<? extends ComponentBase>> getComponentTypes() {
        return componentTypes;
    }

    public void addEntity(int entityId, ComponentBase... components) {
        int index = entityIds.size();
        entityIds.add(entityId);
        entityToIndex.put(entityId, index);

        for (ComponentBase c : components) {
            SparseComponentStorage<? extends ComponentBase> storage = getTypedStore(c.getClass());
            storage.set(index, c.castToChild(c));
        }
    }

    public <T extends ComponentBase> void setComponent(int entityId, T component) {
        int index = entityToIndex.get(entityId);
        getTypedStore(component.getClass()).set(index, component);
    }

    public <T extends ComponentBase> T getComponent(int entityId, Class<T> type) {
        int index = entityToIndex.get(entityId);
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
        int index = entityToIndex.get(entityId);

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
        int index = entityToIndex.remove(entityId);
        int lastIndex = entityIds.size() - 1;
        int lastEntity = entityIds.remove(lastIndex);

        if (index != lastIndex) {
            // Move last entity into removed slot
            entityIds.set(index, lastEntity);
            entityToIndex.put(lastEntity, index);
            for (SparseComponentStorage<? extends ComponentBase> store : componentStores.values()) {
                store.move(lastIndex, index);
            }
        }

        for (SparseComponentStorage<? extends ComponentBase> store : componentStores.values()) {
            store.remove(lastIndex);
        }
    }

    public int getEntityIdFromIndex(int index) {
        return entityIds.get(index);
    }

    @SuppressWarnings("unchecked")
    private <T extends ComponentBase> SparseComponentStorage<T> getTypedStore(Class<? extends ComponentBase> type) {
        return (SparseComponentStorage<T>) componentStores.get(type);
    }
}