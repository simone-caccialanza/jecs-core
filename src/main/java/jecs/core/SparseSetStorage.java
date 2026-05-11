package jecs.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dense column storage indexed by archetype slot.
 */
final class SparseSetStorage<T extends ComponentBase> {

    private final List<T> dense = new ArrayList<>();

    void set(int index, T component) {
        ensureCapacity(index + 1);
        dense.set(index, component);
    }

    T get(int index) {
        if (index < 0 || index >= dense.size()) {
            return null;
        }
        return dense.get(index);
    }

    void removeSwapWithLast(int index, int lastIndex) {
        if (index < 0 || index >= dense.size()) {
            return;
        }
        if (index == lastIndex) {
            dense.set(index, null);
            trimTrailingNulls();
            return;
        }
        dense.set(index, dense.get(lastIndex));
        dense.set(lastIndex, null);
        trimTrailingNulls();
    }

    int size() {
        return dense.size();
    }

    List<T> asList() {
        return Collections.unmodifiableList(dense);
    }

    private void ensureCapacity(int capacity) {
        while (dense.size() < capacity) {
            dense.add(null);
        }
    }

    private void trimTrailingNulls() {
        while (!dense.isEmpty() && dense.get(dense.size() - 1) == null) {
            dense.remove(dense.size() - 1);
        }
    }
}
