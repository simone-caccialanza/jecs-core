package jecs.core;

/**
 * Base class for all components in the ECS (Entity-Component-System) architecture.
 * This class provides a common interface for all components and defines methods
 * for casting and resetting components.
 * <p>
 * All components should extend this class to ensure they can be managed
 */
@SuppressWarnings("unused")
public abstract class ComponentBase implements Comparable<ComponentBase> {

    /**
     * Provides the static index of the component.
     * This method should be overridden in subclasses to return the
     * correct index for that component type.
     * It is used to store components in the same fixed index in arrays
     *
     * @return the index of the component
     */
    public static int tableIndex() {
        throw new UnsupportedOperationException("This method should be overridden in subclasses.");
    }

    /**
     * Resets the component to its default state.
     * Not mandatory to implement.
     */
    protected void reset() {
        assert true;
    }

    /**
     * Casts the given component base to the specific child component type.
     *
     * @param componentBase the component base to cast
     * @param <T>           the type of the component to cast to
     * @return the casted component of type T
     */
    public abstract <T extends ComponentBase> T castToChild(ComponentBase componentBase);
}
