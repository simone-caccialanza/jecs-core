package jecs.core;

import jecs.core.config.JecsConfig;
import jecs.core.config.JecsInitializationException;
import jecs.core.registry.ComponentRegistry;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Instance-scoped entity and component lifecycle manager.
 */
public final class EntityManager {

    private final JecsConfig config;
    private final ComponentRegistry componentRegistry;
    private final ArchetypeManager archetypeManager;
    private final Map<Integer, Archetype> entityToArchetype = new HashMap<>();
    private int nextEntityId;

    EntityManager(JecsConfig config, ComponentRegistry componentRegistry, ArchetypeManager archetypeManager) {
        this.config = config;
        this.componentRegistry = componentRegistry;
        this.archetypeManager = archetypeManager;
    }

    Entity createEntity(World world, ComponentBase... initialComponents) {
        validateCapacity();
        validateComponentTypes(initialComponents);

        ComponentSignature signature = new ComponentSignature(
                java.util.Arrays.stream(initialComponents).map(ComponentBase::getClass).toList()
        );
        Archetype archetype = archetypeManager.getOrCreateArchetype(signature);

        int entityId = nextEntityId++;
        archetype.addEntity(entityId, initialComponents);
        entityToArchetype.put(entityId, archetype);
        return new Entity(world, entityId);
    }

    public <T extends ComponentBase> void addComponent(int entityId, T component) {
        Archetype currentArchetype = requireArchetype(entityId);
        @SuppressWarnings("unchecked")
        Class<T> componentType = (Class<T>) component.getClass();

        if (!componentRegistry.isRegistered(componentType)) {
            throw new JecsInitializationException("Component type is not registered: " + componentType.getName());
        }

        if (currentArchetype.signature().contains(componentType)) {
            currentArchetype.setComponent(entityId, component);
            return;
        }

        ComponentSignature targetSignature = currentArchetype.signature().withAdded(componentType);
        migrateEntity(entityId, currentArchetype, targetSignature, component);
    }

    public <T extends ComponentBase> T getComponent(int entityId, Class<T> componentType) {
        Archetype archetype = getArchetype(entityId);
        return archetype == null ? null : archetype.getComponent(entityId, componentType);
    }

    public <T extends ComponentBase> void removeComponent(int entityId, Class<T> componentType) {
        Archetype currentArchetype = getArchetype(entityId);
        if (currentArchetype == null || !currentArchetype.signature().contains(componentType)) {
            return;
        }

        ComponentSignature targetSignature = currentArchetype.signature().withRemoved(componentType);
        if (targetSignature.isEmpty()) {
            destroyEntity(entityId);
            return;
        }

        migrateEntity(entityId, currentArchetype, targetSignature, null);
    }

    public boolean hasComponent(int entityId, Class<? extends ComponentBase> componentType) {
        Archetype archetype = getArchetype(entityId);
        return archetype != null && archetype.signature().contains(componentType);
    }

    public void destroyEntity(int entityId) {
        Archetype archetype = getArchetype(entityId);
        if (archetype == null) {
            return;
        }
        archetype.removeEntity(entityId);
        entityToArchetype.remove(entityId);
    }

    public boolean isEntityAlive(int entityId) {
        return entityToArchetype.containsKey(entityId);
    }

    public Archetype getEntityArchetype(int entityId) {
        return getArchetype(entityId);
    }

    public Set<Integer> getEntitiesWith(Class<? extends ComponentBase>... requiredComponents) {
        Set<Integer> entities = new HashSet<>();
        for (Archetype archetype : archetypeManager.archetypesWithTypes(requiredComponents)) {
            for (int entityId : archetype.entityIds()) {
                entities.add(entityId);
            }
        }
        return entities;
    }

    private void migrateEntity(
            int entityId,
            Archetype currentArchetype,
            ComponentSignature targetSignature,
            ComponentBase addedComponent
    ) {
        Archetype targetArchetype = archetypeManager.getOrCreateArchetype(targetSignature);
        currentArchetype.transferTo(entityId, targetArchetype);
        entityToArchetype.put(entityId, targetArchetype);
        if (addedComponent != null) {
            targetArchetype.setComponent(entityId, addedComponent);
        }
    }

    private Archetype requireArchetype(int entityId) {
        Archetype archetype = getArchetype(entityId);
        if (archetype == null) {
            throw new IllegalArgumentException("Entity not found: " + entityId);
        }
        return archetype;
    }

    private Archetype getArchetype(int entityId) {
        return entityToArchetype.get(entityId);
    }

    private void validateCapacity() {
        if (entityToArchetype.size() >= config.maxEntityNumber()) {
            throw new IllegalStateException("Maximum entity capacity reached: " + config.maxEntityNumber());
        }
    }

    private void validateComponentTypes(ComponentBase... components) {
        for (ComponentBase component : components) {
            if (!componentRegistry.isRegistered(component.getClass())) {
                throw new JecsInitializationException("Component type is not registered: " + component.getClass().getName());
            }
        }
    }
}
