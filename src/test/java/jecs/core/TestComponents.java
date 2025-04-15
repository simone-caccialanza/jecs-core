package jecs.core;

import jecs.core.annotation.JecsComponent;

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

        @Override
        public int compareTo(ComponentBase o) {
            return TestComponentA.class.getName().compareTo(o.castToChild(o).getClass().getName());
        }

        public static int tableIndex() {
            return 0;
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

        @Override
        public int compareTo(ComponentBase o) {
            return TestComponentB.class.getName().compareTo(o.castToChild(o).getClass().getName());
        }

        public static int tableIndex() {
            return 1;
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

        @Override
        public int compareTo(ComponentBase o) {
            return TestComponentC.class.getName().compareTo(o.castToChild(o).getClass().getName());
        }

        public static int tableIndex() {
            return 2;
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

        @Override
        public int compareTo(ComponentBase o) {
            return TestComponentD.class.getName().compareTo(o.castToChild(o).getClass().getName());
        }

        public static int tableIndex() {
            return 3;
        }
    }
}
