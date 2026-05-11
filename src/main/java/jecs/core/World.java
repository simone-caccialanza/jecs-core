package jecs.core;

import jecs.core.config.JecsConfig;
import jecs.core.query.EntityQuery;
import jecs.core.registry.ComponentRegistry;
import jecs.core.system.SystemRunner;

import java.util.Set;

/**
 * Entry point for ECS state, queries, and system execution.
 */
public final class World {

    private final JecsConfig config;
    private final ComponentRegistry componentRegistry;
    private final ArchetypeManager archetypeManager;
    private final EntityManager entityManager;
    private final SystemRunner systemRunner;

    private World(Builder builder) {
        this.config = builder.config;
        this.componentRegistry = builder.componentRegistry;
        this.archetypeManager = new ArchetypeManager(componentRegistry);
        this.entityManager = new EntityManager(config, componentRegistry, archetypeManager);
        this.systemRunner = builder.systemRunner;
    }

    public static Builder builder() {
        return new Builder();
    }

    public JecsConfig config() {
        return config;
    }

    public ComponentRegistry componentRegistry() {
        return componentRegistry;
    }

    public Entity createEntity(ComponentBase... initialComponents) {
        return entityManager.createEntity(this, initialComponents);
    }

    public <T extends ComponentBase> void addComponent(int entityId, T component) {
        entityManager.addComponent(entityId, component);
    }

    public <T extends ComponentBase> T getComponent(int entityId, Class<T> componentType) {
        return entityManager.getComponent(entityId, componentType);
    }

    public <T extends ComponentBase> void removeComponent(int entityId, Class<T> componentType) {
        entityManager.removeComponent(entityId, componentType);
    }

    public boolean hasComponent(int entityId, Class<? extends ComponentBase> componentType) {
        return entityManager.hasComponent(entityId, componentType);
    }

    public void destroyEntity(int entityId) {
        entityManager.destroyEntity(entityId);
    }

    public boolean isEntityAlive(int entityId) {
        return entityManager.isEntityAlive(entityId);
    }

    public Archetype getEntityArchetype(int entityId) {
        return entityManager.getEntityArchetype(entityId);
    }

    @SafeVarargs
    public final EntityQuery query(Class<? extends ComponentBase>... componentTypes) {
        return new EntityQuery(this, archetypeManager.archetypesWithTypes(componentTypes));
    }

    public Set<Integer> getEntitiesWith(Class<? extends ComponentBase>... requiredComponents) {
        return entityManager.getEntitiesWith(requiredComponents);
    }

    public SystemRunner systems() {
        return systemRunner;
    }

    public void updateSystems(double deltaSeconds) {
        systemRunner.runSimulation(this, deltaSeconds);
    }

    public void renderSystems(double alpha) {
        systemRunner.runRender(this, alpha);
    }

    public static final class Builder {

        private JecsConfig config = JecsConfig.load();
        private final ComponentRegistry componentRegistry = new ComponentRegistry();
        private final SystemRunner systemRunner = new SystemRunner();

        public Builder config(JecsConfig config) {
            this.config = config;
            return this;
        }

        public Builder registerComponent(Class<? extends ComponentBase> componentClass) {
            componentRegistry.register(componentClass);
            return this;
        }

        @SafeVarargs
        public final Builder registerComponents(Class<? extends ComponentBase>... componentClasses) {
            componentRegistry.registerAll(componentClasses);
            return this;
        }

        public Builder registerComponentsFrom(Class<?> anchorClass) {
            componentRegistry.registerComponentsFrom(anchorClass);
            return this;
        }

        public Builder registerComponentsFromPackage(String packageName) {
            componentRegistry.registerComponentsFromPackage(packageName);
            return this;
        }

        public Builder addSystem(jecs.core.system.ECSSystem system) {
            systemRunner.addSystem(system);
            return this;
        }

        public Builder addRenderSystem(jecs.core.system.ECSSystem system) {
            systemRunner.addSystem(system, 0, jecs.core.system.SystemPhase.RENDER);
            return this;
        }

        public World build() {
            if (componentRegistry.componentCount() == 0) {
                throw new jecs.core.config.JecsInitializationException("At least one component type must be registered before building a World");
            }
            return new World(this);
        }
    }
}
