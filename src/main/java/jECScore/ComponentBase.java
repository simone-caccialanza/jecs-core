package jECScore;

public abstract class ComponentBase {

    protected void reset() {
        assert true;
    }

    public abstract <T extends ComponentBase> T castToChild(ComponentBase componentBase);
}
