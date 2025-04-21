package jecs.core;

import java.util.ArrayList;
import java.util.List;

/**
 * SparseComponentStorage is a storage class for components that allows for sparse storage of components.
 * It uses an ArrayList to store components, and allows for setting, getting, removing, and moving components.
 *
 * @param <T> the type of component to be stored
 */
@SuppressWarnings("unused")
public class SparseComponentStorage<T extends ComponentBase> {

    /**
     * The components are stored in a list, where the index of the list is the entity id.
     * The list is sparse, meaning that it can have gaps in it.
     */
    private final List<T> components = new ArrayList<>();

    /**
     * Sets a component at the specified index.
     * If the index is greater than the current size of the list, it will be expanded to accommodate the new component.
     *
     * @param index     the index at which to set the component
     * @param component the component to set
     */
    public void set(int index, T component) {
        while (components.size() <= index) {
            components.add(null);
        }
        components.set(index, component);
    }

    /**
     * Gets a component at the specified index.
     * If the index is out of bounds, null is returned.
     *
     * @param index the index at which to get the component
     * @return the component at the specified index, or null if not found
     */
    public T get(int index) {
        return index < components.size() ? components.get(index) : null;
    }

    /**
     * Removes a component at the specified index.
     * The component is set to null, but the index remains in the list.
     *
     * @param index the index at which to remove the component
     */
    public void remove(int index) {
        if (index < components.size()) {
            components.set(index, null);
        }
    }

    /**
     * Moves a component from one index to another.
     * The component at the fromIndex is set to the toIndex, and the fromIndex is set to null.
     *
     * @param fromIndex the index from which to move the component
     * @param toIndex   the index to which to move the component
     */
    public void move(int fromIndex, int toIndex) {
        set(toIndex, get(fromIndex));
        remove(fromIndex);
    }

    /**
     * Gets all components in the storage.
     * This returns a list of all components, including null values for empty slots.
     *
     * @return a list of all components
     */
    public List<T> getAll() {
        return components;
    }
}
