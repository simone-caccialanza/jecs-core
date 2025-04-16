package jecs.core;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class SparseComponentStorage<T extends ComponentBase> {
    private final List<T> components = new ArrayList<>();

    public void set(int index, T component) {
        while (components.size() <= index) {
            components.add(null);
        }
        components.set(index, component);
    }

    public T get(int index) {
        return index < components.size() ? components.get(index) : null;
    }

    public void remove(int index) {
        if (index < components.size()) {
            components.set(index, null);
        }
    }

    public void move(int fromIndex, int toIndex) {
        set(toIndex, get(fromIndex));
        remove(fromIndex);
    }

    public List<T> getAll() {
        return components;
    }
}
