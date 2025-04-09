package jECScore;

import jECScore.TestComponents.TestComponentA;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static jECScore.TestComponents.TestComponentB;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ArchetypeTest {

    private static final ArchetypeManager archetypeManager = new ArchetypeManager();
    private static final EntityManager entityManager = new EntityManager(archetypeManager);

    @Test
    void getNewInstance() {
        var expectedA = new TestComponentA();
        var expectedB = new TestComponentB();
        var entityId = entityManager.createEntity(expectedA, expectedB);
        var archetype = entityManager.getEntityArchetype(entityId);
        var actualA = archetype.getComponent(entityId, TestComponentA.class);
        var actualB = archetype.getComponent(entityId, TestComponentB.class);

        assertEquals(expectedA, actualA);
        assertEquals(expectedB, actualB);

    }

//    @Test
//    void getNewInstance1() {
//
//        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A1"), new TestComponentB().withName("B1")));
//        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A2"), new TestComponentB().withName("B2")));
//        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A3"), new TestComponentB().withName("B3")));
//        var a = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class, TestComponentB.class)));
//
//        System.out.println();
//
//    }

    @Test
    void allArchetypesWithType() {

        var componentAofAB = new TestComponentA();
        var componentBofAB = new TestComponentB();
        var componentAofA = new TestComponentA();

        var idEntityWithAB = entityManager.createEntity(componentAofAB, componentBofAB);
        var idEntityWithA = entityManager.createEntity(componentAofA);

        assertEquals(1, ArchetypeManager.allArchetypesWithType(List.of(TestComponentA.class, TestComponentB.class)).size());
        assertEquals(2, ArchetypeManager.allArchetypesWithType(List.of(TestComponentA.class)).size());

        var archetypeAB = archetypeManager.getOrCreateArchetype(Set.of(TestComponentA.class, TestComponentB.class));
        var archetypeA = archetypeManager.getOrCreateArchetype(Set.of(TestComponentA.class));
        assertEquals(archetypeA.getComponent(idEntityWithA, TestComponentA.class), componentAofA);
        assertEquals(archetypeAB.getComponent(idEntityWithAB, TestComponentA.class), componentAofAB);
        assertEquals(archetypeAB.getComponent(idEntityWithAB, TestComponentB.class), componentBofAB);


    }

//    @Test
//    void allCombinationsOf() {
//        var expectedCombinations = List.of(
//                List.of(1, 2, 3),
//                List.of(1, 2),
//                List.of(1, 3),
//                List.of(2, 3),
//                List.of(1),
//                List.of(2),
//                List.of(3)
//        );
//        var actualCombinations = Archetype.allCombinationsOf(List.of(1, 2, 3));
//
//        assertTrue(actualCombinations.containsAll(expectedCombinations));
//
//    }

//    @Test
//    void getComponentsOfType() {
//        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A1"), new TestComponentB().withName("B1")));
//        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A2")));
//        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A3")));
//        GameLogic.addEntityWithComponents(List.of(new TestComponentB().withName("B2")));
//
//        var archetypeAB = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class, TestComponentB.class)));
//        var archetypeA = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class)));
//        var archetypeB = Archetype.getArchetype(new Vector<>(List.of(TestComponentB.class)));
//
//        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component.name, "A1")));
//        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component.name, "A2")));
//        assertTrue(archetypeAB.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component.name, "A3")));
//
//        assertTrue(archetypeAB.getComponentsOfType(TestComponentB.class).stream().anyMatch(component -> Objects.equals(component.name, "B1")));
//        assertTrue(archetypeAB.getComponentsOfType(TestComponentB.class).stream().noneMatch(component -> Objects.equals(component.name, "B2")));
//
//
//        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component.name, "A2")));
//        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().anyMatch(component -> Objects.equals(component.name, "A3")));
//        assertTrue(archetypeA.getComponentsOfType(TestComponentA.class).stream().noneMatch(component -> Objects.equals(component.name, "A1")));
//
//        assertTrue(archetypeB.getComponentsOfType(TestComponentB.class).stream().anyMatch(component -> Objects.equals(component.name, "B2")));
//        assertTrue(archetypeB.getComponentsOfType(TestComponentB.class).stream().noneMatch(component -> Objects.equals(component.name, "B1")));
//
//    }

    @Test
    void getComponentsOfTypes() {
        // TODO understand how
//        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A1"), new TestComponentB().withName("B1"), new TestComponentC().withName("C1"), new TestComponentD().withName("D1")));
//        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A2"), new TestComponentB().withName("B2"), new TestComponentC().withName("C2"), new TestComponentD().withName("D2")));
//
//        var archetypeABCD = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class, TestComponentB.class, TestComponentC.class, TestComponentD.class)));
//
//        assertTrue(archetypeABCD.getComponentsOfTypes(List.of(TestComponentA.class)).stream().anyMatch(component-> Objects.equals(component.castToChild(component), "A1")));
//        assertTrue(archetypeABCD.getComponentsOfTypes(List.of(TestComponentA.class)).stream().anyMatch(component-> Objects.equals(component.name, "A2")));

    }

//    @Test
//    void addComponents() {
//        Archetype a = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class, TestComponentB.class)));
//        var result = a.addComponents(List.of(
//                new TestComponentA().withName("A1"),
//                new TestComponentA().withName("A2"),
//                new TestComponentB().withName("B2")
//        ));
//        var aComponents = a.getComponentsOfType(TestComponentA.class);
//        var bComponents = a.getComponentsOfType(TestComponentB.class);
//
//        assertTrue(result);
//        assertTrue(aComponents.stream().anyMatch(c -> c.name.equals("A1")));
//        assertTrue(aComponents.stream().anyMatch(c -> c.name.equals("A2")));
//        assertTrue(bComponents.stream().anyMatch(c -> c.name.equals("B2")));
//
//    }
}