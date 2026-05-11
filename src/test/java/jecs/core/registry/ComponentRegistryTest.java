package jecs.core.registry;

import jecs.core.TestComponents.TestComponentA;
import jecs.core.TestComponents.TestComponentB;
import jecs.core.config.JecsInitializationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ComponentRegistryTest {

    @Test
    void assignsMonotonicTableIndexes() {
        ComponentRegistry registry = new ComponentRegistry();
        registry.register(TestComponentA.class);
        registry.register(TestComponentB.class);

        assertEquals(0, registry.tableIndexOf(TestComponentA.class));
        assertEquals(1, registry.tableIndexOf(TestComponentB.class));
    }

    @Test
    void rejectsDuplicateRegistration() {
        ComponentRegistry registry = new ComponentRegistry();
        registry.register(TestComponentA.class);
        assertThrows(JecsInitializationException.class, () -> registry.register(TestComponentA.class));
    }
}
