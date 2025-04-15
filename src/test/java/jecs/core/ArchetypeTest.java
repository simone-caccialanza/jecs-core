package jecs.core;

import jecs.core.TestComponents.TestComponentA;
import jecs.core.TestComponents.TestComponentC;
import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.Set;

import static jecs.core.TestComponents.TestComponentB;
import static org.junit.jupiter.api.Assertions.*;

class ArchetypeTest {


    @Test
    void getNewInstance() {
        var expectedA = new TestComponentA();
        var expectedB = new TestComponentB();
        var entityId = EntityManager.createEntity(expectedA, expectedB);
        var archetype = EntityManager.getEntityArchetype(entityId);
        var actualA = archetype.getComponent(entityId, TestComponentA.class);
        var actualB = archetype.getComponent(entityId, TestComponentB.class);

        assertEquals(expectedA, actualA);
        assertEquals(expectedB, actualB);

    }

    @Test
    void allArchetypesWithType() {

        var componentAofAB = new TestComponentA();
        var componentBofAB = new TestComponentB();
        var componentAofA = new TestComponentA();

        var idEntityWithAB = EntityManager.createEntity(componentAofAB, componentBofAB);
        var idEntityWithA = EntityManager.createEntity(componentAofA);

        assertEquals(1, ArchetypeManager.allArchetypesWithType(TestComponentA.class, TestComponentB.class).size());
        assertEquals(2, ArchetypeManager.allArchetypesWithType(TestComponentA.class).size());

        var archetypeAB = ArchetypeManager.getOrCreateArchetype(Set.of(TestComponentA.class, TestComponentB.class));
        var archetypeA = ArchetypeManager.getOrCreateArchetype(Set.of(TestComponentA.class));
        assertEquals(archetypeA.getComponent(idEntityWithA, TestComponentA.class), componentAofA);
        assertEquals(archetypeAB.getComponent(idEntityWithAB, TestComponentA.class), componentAofAB);
        assertEquals(archetypeAB.getComponent(idEntityWithAB, TestComponentB.class), componentBofAB);


    }

    @Test
    void getComponentsOfType() {
        EntityManager.createEntity(new TestComponentA().withName("A1"), new TestComponentB().withName("B1"));
        EntityManager.createEntity(new TestComponentA().withName("A2"));
        EntityManager.createEntity(new TestComponentA().withName("A3"));
        EntityManager.createEntity(new TestComponentB().withName("B2"));

        var archetypeAB = ArchetypeManager.getOrCreateArchetype(Set.of(TestComponentA.class, TestComponentB.class));
        var archetypeA = ArchetypeManager.getOrCreateArchetype(Set.of(TestComponentA.class));
        var archetypeB = ArchetypeManager.getOrCreateArchetype(Set.of(TestComponentB.class));

        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component != null ? component.name : "", "A1")));
        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component != null ? component.name : "", "A2")));
        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component != null ? component.name : "", "A3")));

        assertTrue(archetypeAB.getComponentsOfType(TestComponentB.class).stream().anyMatch(component -> Objects.equals(component != null ? component.name : "", "B1")));
        assertTrue(archetypeAB.getComponentsOfType(TestComponentB.class).stream().noneMatch(component -> Objects.equals(component != null ? component.name : "", "B2")));


        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component != null ? component.name : "", "A2")));
        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component != null ? component.name : "", "A3")));
        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component != null ? component.name : "", "A1")));

        assertTrue(archetypeB.getComponentsOfType(TestComponentB.class).stream().anyMatch(component -> Objects.equals(component != null ? component.name : "", "B2")));
        assertTrue(archetypeB.getComponentsOfType(TestComponentB.class).stream().noneMatch(component -> Objects.equals(component != null ? component.name : "", "B1")));

    }

    @Test
    void addComponents() {
        int entityId = EntityManager.createEntity(new TestComponentA().withName("A1"), new TestComponentB().withName("B1"));
        EntityManager.addComponent(entityId, new TestComponentA().withName("A2"));
        EntityManager.addComponent(entityId, new TestComponentB().withName("B2"));
        EntityManager.addComponent(entityId, new TestComponentC().withName("C1"));

        Archetype a = EntityManager.getEntityArchetype(entityId);
        var aComponents = a.getComponentsOfType(TestComponentA.class);
        var bComponents = a.getComponentsOfType(TestComponentB.class);
        var cComponents = a.getComponentsOfType(TestComponentC.class);

        assertTrue(aComponents.stream().anyMatch(c -> (c!=null?c.name:"").equals("A1")));
        assertTrue(bComponents.stream().anyMatch(c -> (c!=null?c.name:"").equals("B1")));
        assertTrue(cComponents.stream().anyMatch(c -> (c!=null?c.name:"").equals("C1")));
        assertFalse(aComponents.stream().anyMatch(c -> (c!=null?c.name:"").equals("A2")));
        assertFalse(bComponents.stream().anyMatch(c -> (c!=null?c.name:"").equals("B2")));

    }
}