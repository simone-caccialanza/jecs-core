package jecs.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Archetype storage for entities that share the same component signature.
 */
public final class Archetype {

    private final ComponentSignature signature;
    private final Map<Class<? extends ComponentBase>, SparseSetStorage<? extends ComponentBase>> componentStores = new HashMap<>();
    private final List<Integer> denseEntityIds = new ArrayList<>();
    private final Map<Integer, Integer> entityToDenseIndex = new HashMap<>();

    Archetype(ComponentSignature signature) {
        this.signature = signature;
        for (Class<? extends ComponentBase> componentType : signature.componentTypes()) {
            componentStores.put(componentType, new SparseSetStorage<>());
        }
    }

    public ComponentSignature signature() {
        return signature;
    }

    boolean isEmpty() {
        return denseEntityIds.isEmpty();
    }

    int entityCount() {
        return denseEntityIds.size();
    }

    void addEntity(int entityId, ComponentBase... components) {
        int index = denseEntityIds.size();
        denseEntityIds.add(entityId);
        entityToDenseIndex.put(entityId, index);

        for (ComponentBase component : components) {
            setComponent(entityId, component);
        }
    }

    <T extends ComponentBase> void setComponent(int entityId, T component) {
        int index = requireDenseIndex(entityId);
        getTypedStore(component.getClass()).set(index, component);
    }

    <T extends ComponentBase> T getComponent(int entityId, Class<T> componentType) {
        if (!signature.contains(componentType)) {
            return null;
        }
        int index = entityToDenseIndex.getOrDefault(entityId, -1);
        if (index < 0) {
            return null;
        }
        return componentType.cast(getTypedStore(componentType).get(index));
    }

    <T extends ComponentBase> List<T> getComponentsOfType(Class<T> componentType) {
        if (!signature.contains(componentType)) {
            return List.of();
        }
        List<T> components = new ArrayList<>();
        SparseSetStorage<T> store = getTypedStore(componentType);
        for (int index = 0; index < denseEntityIds.size(); index++) {
            T component = store.get(index);
            if (component != null) {
                components.add(component);
            }
        }
        return List.copyOf(components);
    }

    void transferTo(int entityId, Archetype target) {
        int index = requireDenseIndex(entityId);
        ComponentBase[] components = signature.componentTypes().stream()
                .map(type -> getTypedStore(type).get(index))
                .toArray(ComponentBase[]::new);

        removeEntity(entityId);
        target.addEntity(entityId, components);
    }

    void removeEntity(int entityId) {
        Integer indexObject = entityToDenseIndex.remove(entityId);
        if (indexObject == null) {
            return;
        }

        int index = indexObject;
        int lastIndex = denseEntityIds.size() - 1;
        if (index != lastIndex) {
            int movedEntityId = denseEntityIds.get(lastIndex);
            denseEntityIds.set(index, movedEntityId);
            entityToDenseIndex.put(movedEntityId, index);
        }
        denseEntityIds.remove(lastIndex);

        for (SparseSetStorage<? extends ComponentBase> store : componentStores.values()) {
            store.removeSwapWithLast(index, lastIndex);
        }
    }

    public Iterable<Integer> entityIds() {
        return List.copyOf(denseEntityIds);
    }

    @SuppressWarnings("unchecked")
    private <T extends ComponentBase> SparseSetStorage<T> getTypedStore(Class<? extends ComponentBase> componentType) {
        return (SparseSetStorage<T>) componentStores.get(componentType);
    }

    private int requireDenseIndex(int entityId) {
        Integer index = entityToDenseIndex.get(entityId);
        if (index == null) {
            throw new IllegalArgumentException("Entity " + entityId + " is not part of archetype " + signature);
        }
        return index;
    }
}
