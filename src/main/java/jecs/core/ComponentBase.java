package jecs.core;

@SuppressWarnings("unused")
public abstract class ComponentBase implements Comparable<ComponentBase> {

    public static int tableIndex() {
        throw new UnsupportedOperationException("This method should be overridden in subclasses.");
    }

    protected void reset() {
        assert true;
    }

    public abstract <T extends ComponentBase> T castToChild(ComponentBase componentBase);
}
