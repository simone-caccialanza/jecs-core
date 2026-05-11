package jecs.core;

import jecs.core.annotation.JecsComponent;

public final class TestComponents {

    private TestComponents() {
    }

    @JecsComponent
    public static final class TestComponentA extends ComponentBase {
        public String name;

        public TestComponentA withName(String name) {
            this.name = name;
            return this;
        }
    }

    @JecsComponent
    public static final class TestComponentB extends ComponentBase {
        public String name;

        public TestComponentB withName(String name) {
            this.name = name;
            return this;
        }
    }

    @JecsComponent
    public static final class TestComponentC extends ComponentBase {
        public String name;

        public TestComponentC withName(String name) {
            this.name = name;
            return this;
        }
    }

    @JecsComponent
    public static final class TestComponentD extends ComponentBase {
        public String name;

        public TestComponentD withName(String name) {
            this.name = name;
            return this;
        }
    }
}
