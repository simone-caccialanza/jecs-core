package jecs.core.registry;

import jecs.core.ComponentBase;

/**
 * Metadata for a registered component type.
 */
public final class ComponentType<T extends ComponentBase> {

    private final Class<T> componentClass;
    private final int tableIndex;

    ComponentType(Class<T> componentClass, int tableIndex) {
        this.componentClass = componentClass;
        this.tableIndex = tableIndex;
    }

    public Class<T> componentClass() {
        return componentClass;
    }

    public int tableIndex() {
        return tableIndex;
    }
}
