package jecs.core;

import jecs.core.TestComponents.TestComponentA;
import jecs.core.TestComponents.TestComponentB;
import jecs.core.TestComponents.TestComponentC;
import jecs.core.TestComponents.TestComponentD;

final class WorldTestSupport {

    private WorldTestSupport() {
    }

    static World newWorldWithTestComponents() {
        return World.builder()
                .registerComponents(TestComponentA.class, TestComponentB.class, TestComponentC.class, TestComponentD.class)
                .build();
    }
}
