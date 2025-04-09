package jECScore;

import java.util.*;
import java.util.stream.Collectors;

public class EntityManager {
    private int nextEntityId = 0;

    private final Map<Integer, Archetype> entityToArchetype = new HashMap<>();
    private final ArchetypeManager archetypeManager;

    public EntityManager (ArchetypeManager archetypeManager) {
        this.archetypeManager = archetypeManager;
    }

    public int createEntity(ComponentBase... initialComponents) {
        Set<Class<? extends ComponentBase>> componentTypes = Arrays.stream(initialComponents)
                .map(ComponentBase::getClass)
                .collect(Collectors.toSet());

        Archetype archetype = archetypeManager.getOrCreateArchetype(componentTypes);

        int entityId = nextEntityId++;
        archetype.addEntity(entityId, initialComponents);
        entityToArchetype.put(entityId, archetype);

        return entityId;
    }

    public <T extends ComponentBase> void addComponent(int entityId, T component) {
        Archetype oldArchetype = entityToArchetype.get(entityId);
        if (oldArchetype == null) throw new IllegalArgumentException("Entity not found");

        Set<Class<? extends ComponentBase>> newTypes = new HashSet<>(oldArchetype.getComponentTypes());
        if (!newTypes.add(component.getClass())) return; // Already has component

        Archetype newArchetype = archetypeManager.getOrCreateArchetype(newTypes);

        // Migrate entity to the new archetype
        oldArchetype.transferTo(entityId, newArchetype);
        newArchetype.setComponent(entityId, component);

        entityToArchetype.put(entityId, newArchetype);
    }

    public <T extends ComponentBase> T getComponent(int entityId, Class<T> type) {
        Archetype archetype = entityToArchetype.get(entityId);
        return archetype != null ? archetype.getComponent(entityId, type) : null;
    }

    public <T extends ComponentBase> void removeComponent(int entityId, Class<T> componentClass) {
        Archetype oldArchetype = entityToArchetype.get(entityId);
        if (oldArchetype == null) return;

        Set<Class<?extends ComponentBase>> newTypes = new HashSet<>(oldArchetype.getComponentTypes());
        if (!newTypes.remove(componentClass)) return; // Doesn't have it

        Archetype newArchetype = archetypeManager.getOrCreateArchetype(newTypes);
        oldArchetype.transferTo(entityId, newArchetype);
        entityToArchetype.put(entityId, newArchetype);
    }

    public boolean hasComponent(int entityId, Class<?> componentClass) {
        Archetype archetype = entityToArchetype.get(entityId);
        return archetype != null && archetype.getComponentTypes().contains(componentClass);
    }

    public Set<Integer> getEntitiesWith(Class<? extends ComponentBase>... requiredComponents) {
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

    public Archetype getEntityArchetype(int entityId) {
        return entityToArchetype.get(entityId);
    }

}

