package jecs.core;

public class TestComponents {
    public static class TestComponentA extends ComponentBase {
        public String name;

        @Override
        public TestComponentA castToChild(ComponentBase componentBase) {
            return (TestComponentA) componentBase;
        }

        public TestComponentA withName(String name) {
            this.name = name;
            return this;
        }
    }

    public static class TestComponentB extends ComponentBase {
        public String name;

        @Override
        public TestComponentB castToChild(ComponentBase componentBase) {
            return (TestComponentB) componentBase;
        }

        public TestComponentB withName(String name) {
            this.name = name;
            return this;
        }
    }

    public static class TestComponentC extends ComponentBase {
        public String name;

        @Override
        public TestComponentC castToChild(ComponentBase componentBase) {
            return (TestComponentC) componentBase;
        }

        public TestComponentC withName(String name) {
            this.name = name;
            return this;
        }
    }

    public static class TestComponentD extends ComponentBase {
        public String name;

        @Override
        public TestComponentD castToChild(ComponentBase componentBase) {
            return (TestComponentD) componentBase;
        }

        public TestComponentD withName(String name) {
            this.name = name;
            return this;
        }
    }
}
