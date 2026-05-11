package jecs.core;

import jecs.core.TestComponents.TestComponentA;
import jecs.core.TestComponents.TestComponentC;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.Set;

import static jecs.core.TestComponents.TestComponentB;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArchetypeTest {

    private World world;

    @BeforeEach
    void setUp() {
        world = WorldTestSupport.newWorldWithTestComponents();
    }

    @Test
    void getNewInstance() {
        var expectedA = new TestComponentA();
        var expectedB = new TestComponentB();
        var entity = world.createEntity(expectedA, expectedB);
        var archetype = world.getEntityArchetype(entity.id());
        var actualA = archetype.getComponent(entity.id(), TestComponentA.class);
        var actualB = archetype.getComponent(entity.id(), TestComponentB.class);

        assertEquals(expectedA, actualA);
        assertEquals(expectedB, actualB);
    }

    @Test
    void allArchetypesWithType() {
        var componentAofAB = new TestComponentA();
        var componentBofAB = new TestComponentB();
        var componentAofA = new TestComponentA();

        var entityWithAB = world.createEntity(componentAofAB, componentBofAB);
        var entityWithA = world.createEntity(componentAofA);

        assertEquals(1, world.query(TestComponentA.class, TestComponentB.class).archetypes().size());
        assertEquals(2, world.query(TestComponentA.class).archetypes().size());

        var archetypeAB = world.getEntityArchetype(entityWithAB.id());
        var archetypeA = world.getEntityArchetype(entityWithA.id());
        assertEquals(archetypeA.getComponent(entityWithA.id(), TestComponentA.class), componentAofA);
        assertEquals(archetypeAB.getComponent(entityWithAB.id(), TestComponentA.class), componentAofAB);
        assertEquals(archetypeAB.getComponent(entityWithAB.id(), TestComponentB.class), componentBofAB);
    }

    @Test
    void getComponentsOfType() {
        world.createEntity(new TestComponentA().withName("A1"), new TestComponentB().withName("B1"));
        world.createEntity(new TestComponentA().withName("A2"));
        world.createEntity(new TestComponentA().withName("A3"));
        world.createEntity(new TestComponentB().withName("B2"));

        var archetypeAB = archetypeFor(Set.of(TestComponentA.class, TestComponentB.class));
        var archetypeA = archetypeFor(Set.of(TestComponentA.class));
        var archetypeB = archetypeFor(Set.of(TestComponentB.class));

        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component.name, "A1")));
        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component.name, "A2")));
        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component.name, "A3")));

        assertTrue(archetypeAB.getComponentsOfType(TestComponentB.class).stream().anyMatch(component -> Objects.equals(component.name, "B1")));
        assertTrue(archetypeAB.getComponentsOfType(TestComponentB.class).stream().noneMatch(component -> Objects.equals(component.name, "B2")));

        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component.name, "A2")));
        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component.name, "A3")));
        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component.name, "A1")));

        assertTrue(archetypeB.getComponentsOfType(TestComponentB.class).stream().anyMatch(component -> Objects.equals(component.name, "B2")));
        assertTrue(archetypeB.getComponentsOfType(TestComponentB.class).stream().noneMatch(component -> Objects.equals(component.name, "B1")));
    }

    @Test
    void addComponents() {
        var entity = world.createEntity(new TestComponentA().withName("A1"), new TestComponentB().withName("B1"));
        world.addComponent(entity.id(), new TestComponentA().withName("A2"));
        world.addComponent(entity.id(), new TestComponentB().withName("B2"));
        world.addComponent(entity.id(), new TestComponentC().withName("C1"));

        Archetype archetype = world.getEntityArchetype(entity.id());
        var aComponents = archetype.getComponentsOfType(TestComponentA.class);
        var bComponents = archetype.getComponentsOfType(TestComponentB.class);
        var cComponents = archetype.getComponentsOfType(TestComponentC.class);

        assertTrue(aComponents.stream().anyMatch(component -> component.name.equals("A2")));
        assertTrue(bComponents.stream().anyMatch(component -> component.name.equals("B2")));
        assertTrue(cComponents.stream().anyMatch(component -> component.name.equals("C1")));
        assertFalse(aComponents.stream().anyMatch(component -> component.name.equals("A1")));
        assertFalse(bComponents.stream().anyMatch(component -> component.name.equals("B1")));
    }

    private Archetype archetypeFor(Set<Class<? extends ComponentBase>> componentTypes) {
        for (Archetype archetype : world.query(componentTypes.toArray(Class[]::new)).archetypes()) {
            if (archetype.signature().componentTypes().equals(componentTypes)) {
                return archetype;
            }
        }
        throw new IllegalStateException("Archetype not found for " + componentTypes);
    }
}
