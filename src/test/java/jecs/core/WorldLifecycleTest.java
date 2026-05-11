package jecs.core;

import jecs.core.TestComponents.TestComponentA;
import jecs.core.TestComponents.TestComponentB;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldLifecycleTest {

    private World world;

    @BeforeEach
    void setUp() {
        world = WorldTestSupport.newWorldWithTestComponents();
    }

    @Test
    void destroyEntityRemovesComponents() {
        var entity = world.createEntity(new TestComponentA(), new TestComponentB());
        world.destroyEntity(entity.id());

        assertFalse(world.isEntityAlive(entity.id()));
        assertNull(world.getComponent(entity.id(), TestComponentA.class));
    }

    @Test
    void removingLastComponentDestroysEntity() {
        var entity = world.createEntity(new TestComponentA());
        world.removeComponent(entity.id(), TestComponentA.class);

        assertFalse(world.isEntityAlive(entity.id()));
    }
}
