package jecs.core.registry;

import jecs.core.ComponentBase;
import jecs.core.annotation.JecsComponent;
import jecs.core.config.JecsInitializationException;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry of component types and their stable table indices.
 */
public final class ComponentRegistry {

    private final Map<Class<? extends ComponentBase>, ComponentType<?>> componentTypes = new LinkedHashMap<>();

    public <T extends ComponentBase> ComponentType<T> register(Class<T> componentClass) {
        if (!componentClass.isAnnotationPresent(JecsComponent.class)) {
            throw new JecsInitializationException("Component type must be annotated with @JecsComponent: " + componentClass.getName());
        }
        if (componentTypes.containsKey(componentClass)) {
            throw new JecsInitializationException("Component type already registered: " + componentClass.getName());
        }

        ComponentType<T> componentType = new ComponentType<>(componentClass, componentTypes.size());
        componentTypes.put(componentClass, componentType);
        return componentType;
    }

    @SafeVarargs
    public final void registerAll(Class<? extends ComponentBase>... componentClasses) {
        for (Class<? extends ComponentBase> componentClass : componentClasses) {
            register(componentClass);
        }
    }

    public void registerComponentsFrom(Class<?> anchorClass) {
        if (anchorClass.getPackage() == null) {
            throw new JecsInitializationException("Anchor class has no package: " + anchorClass.getName());
        }
        registerComponentsFromPackage(anchorClass.getPackage().getName());
    }

    public void registerComponentsFromPackage(String packageName) {
        for (Class<? extends ComponentBase> componentClass : ComponentClassScanner.scanPackage(packageName)) {
            register(componentClass);
        }
    }

    public int componentCount() {
        return componentTypes.size();
    }

    public int tableIndexOf(Class<? extends ComponentBase> componentClass) {
        ComponentType<?> componentType = componentTypes.get(componentClass);
        if (componentType == null) {
            throw new JecsInitializationException("Component type is not registered: " + componentClass.getName());
        }
        return componentType.tableIndex();
    }

    public boolean isRegistered(Class<? extends ComponentBase> componentClass) {
        return componentTypes.containsKey(componentClass);
    }

    public Collection<ComponentType<?>> componentTypes() {
        return Collections.unmodifiableCollection(componentTypes.values());
    }

    public Map<Class<? extends ComponentBase>, Integer> typeToIndexMap() {
        Map<Class<? extends ComponentBase>, Integer> indexes = new LinkedHashMap<>();
        for (Map.Entry<Class<? extends ComponentBase>, ComponentType<?>> entry : componentTypes.entrySet()) {
            indexes.put(entry.getKey(), entry.getValue().tableIndex());
        }
        return Collections.unmodifiableMap(indexes);
    }
}
