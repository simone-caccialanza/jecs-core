package jECScore;

import org.jECScore.TestComponents.TestComponentA;
import org.jECScore.TestComponents.TestComponentB;
import org.jECScore.TestComponents.TestComponentC;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameLogicTest {

    @Test
    void addEntityWithComponents() {
        int entityId = GameLogic.addEntityWithComponents(List.of(
                new TestComponentA().withName("A1"),
                new TestComponentB().withName("B1"),
                new TestComponentC().withName("C1")
        ));

        var entity = GameLogic.entityIndex.get(entityId);
        assertEquals(1, entity.components.get(TestComponentA.class).stream().filter(c -> ((TestComponentA) c).name.equals("A1")).toList().size());
        assertEquals(1, entity.components.get(TestComponentB.class).stream().filter(c -> ((TestComponentB) c).name.equals("B1")).toList().size());
        assertEquals(1, entity.components.get(TestComponentC.class).stream().filter(c -> ((TestComponentC) c).name.equals("C1")).toList().size());
    }

    @Test
    void retrieveArchetype() {
        GameLogic.addEntityWithComponents(List.of(
                new TestComponentA().withName("A1"),
                new TestComponentB().withName("B1"),
                new TestComponentC().withName("C1")
        ));
        int entityId = GameLogic.addEntityWithComponents(List.of(
                new TestComponentA().withName("A2"),
                new TestComponentC().withName("C2")
        ));
        var entity = GameLogic.entityIndex.get(entityId);
        var archetype = GameLogic.retrieveArchetype(List.of(TestComponentA.class, TestComponentC.class));

        assert archetype != null;

        assertSame(archetype.type, entity.type);

        assertEquals(1, archetype.components.get(TestComponentA.class).stream().filter(c -> ((TestComponentA) c).name.equals("A2")).toList().size());
        assertEquals(1, archetype.components.get(TestComponentC.class).stream().filter(c -> ((TestComponentC) c).name.equals("C2")).toList().size());

        assertNull(archetype.components.get(TestComponentB.class));
    }
}