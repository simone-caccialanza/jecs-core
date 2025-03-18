package jECScore;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Vector;

import static org.jECScore.TestComponents.TestComponentA;
import static org.jECScore.TestComponents.TestComponentB;
import static org.junit.jupiter.api.Assertions.*;

class ArchetypeTest {

    @Test
    void getNewInstance() {

        var entityIndex = GameLogic.addEntityWithComponents(List.of(new TestComponentA(), new TestComponentB()));
        var a = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class, TestComponentB.class)));
        assertEquals(GameLogic.entityIndex.get(entityIndex), a);

        var b = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class)));
        assertFalse(GameLogic.entityIndex.contains(b));

    }

    @Test
    void allArchetypesWithType() {

        assertEquals(Collections.emptySet(), Archetype.allArchetypesWithType(null));
        assertEquals(Collections.emptySet(), Archetype.allArchetypesWithType(Collections.emptyList()));
        var idEntityWithAB = GameLogic.addEntityWithComponents(List.of(new TestComponentA(), new TestComponentB()));
        var idEntityWithA = GameLogic.addEntityWithComponents(List.of(new TestComponentA()));
//        var idEntityWithB = GameLogic.addEntityWithComponents(List.of(new TestComponentB()));
        assertEquals(1, Archetype.allArchetypesWithType(List.of(TestComponentA.class, TestComponentB.class)).size());
        assertEquals(2, Archetype.allArchetypesWithType(List.of(TestComponentA.class)).size());

        var expectedEntitiesWithComponentA = List.of(
                GameLogic.entityIndex.get(idEntityWithAB),
                GameLogic.entityIndex.get(idEntityWithA)
        );
        assertTrue(Archetype.allArchetypesWithType(List.of(TestComponentA.class)).containsAll(expectedEntitiesWithComponentA));

    }

    @Test
    void allCombinationsOf() {
        var expectedCombinations = List.of(
                List.of(1, 2, 3),
                List.of(1, 2),
                List.of(1, 3),
                List.of(2, 3),
                List.of(1),
                List.of(2),
                List.of(3)
        );
        var actualCombinations = Archetype.allCombinationsOf(List.of(1, 2, 3));

        assertTrue(actualCombinations.containsAll(expectedCombinations));

    }

    @Test
    void getComponentsOfType() {
        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A1"), new TestComponentB().withName("B1")));
        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A2")));
        GameLogic.addEntityWithComponents(List.of(new TestComponentA().withName("A3")));
        GameLogic.addEntityWithComponents(List.of(new TestComponentB().withName("B2")));

        var archetypeAB = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class, TestComponentB.class)));
        var archetypeA = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class)));
        var archetypeB = Archetype.getArchetype(new Vector<>(List.of(TestComponentB.class)));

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

    @Test
    void addComponents() {
        Archetype a = Archetype.getArchetype(new Vector<>(List.of(TestComponentA.class, TestComponentB.class)));
        var result = a.addComponents(List.of(
                new TestComponentA().withName("A1"),
                new TestComponentA().withName("A2"),
                new TestComponentB().withName("B2")
        ));
        var aComponents = a.getComponentsOfType(TestComponentA.class);
        var bComponents = a.getComponentsOfType(TestComponentB.class);

        assertTrue(result);
        assertTrue(aComponents.stream().anyMatch(c -> c.name.equals("A1")));
        assertTrue(aComponents.stream().anyMatch(c -> c.name.equals("A2")));
        assertTrue(bComponents.stream().anyMatch(c -> c.name.equals("B2")));

    }
}