package jecs.core;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable, ordered component-type signature used as an archetype key.
 */
public final class ComponentSignature implements Comparable<ComponentSignature> {

    private final Class<? extends ComponentBase>[] componentTypes;

    @SafeVarargs
    public ComponentSignature(Class<? extends ComponentBase>... componentTypes) {
        Class<? extends ComponentBase>[] sorted = componentTypes.clone();
        Arrays.sort(sorted, (left, right) -> left.getName().compareTo(right.getName()));
        this.componentTypes = sorted;
    }

    public ComponentSignature(Collection<Class<? extends ComponentBase>> componentTypes) {
        this(componentTypes.toArray(Class[]::new));
    }

    public Set<Class<? extends ComponentBase>> componentTypes() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(componentTypes)));
    }

    public boolean contains(Class<? extends ComponentBase> componentType) {
        for (Class<? extends ComponentBase> type : componentTypes) {
            if (type.equals(componentType)) {
                return true;
            }
        }
        return false;
    }

    public ComponentSignature withAdded(Class<? extends ComponentBase> componentType) {
        if (contains(componentType)) {
            return this;
        }
        Class<? extends ComponentBase>[] updated = Arrays.copyOf(componentTypes, componentTypes.length + 1);
        updated[componentTypes.length] = componentType;
        return new ComponentSignature(updated);
    }

    public ComponentSignature withRemoved(Class<? extends ComponentBase> componentType) {
        Class<? extends ComponentBase>[] updated = Arrays.stream(componentTypes)
                .filter(type -> !type.equals(componentType))
                .toArray(Class[]::new);
        return new ComponentSignature(updated);
    }

    public boolean isEmpty() {
        return componentTypes.length == 0;
    }

    @Override
    public int compareTo(ComponentSignature other) {
        int lengthComparison = Integer.compare(componentTypes.length, other.componentTypes.length);
        if (lengthComparison != 0) {
            return lengthComparison;
        }
        for (int index = 0; index < componentTypes.length; index++) {
            int comparison = componentTypes[index].getName().compareTo(other.componentTypes[index].getName());
            if (comparison != 0) {
                return comparison;
            }
        }
        return 0;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        ComponentSignature signature = (ComponentSignature) object;
        return Arrays.equals(componentTypes, signature.componentTypes);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(componentTypes);
    }
}
