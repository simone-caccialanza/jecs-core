package jecs.core.system;

import jecs.core.World;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SystemRunnerTest {

    @Test
    void runsRegisteredSystemsInPriorityOrder() {
        AtomicInteger order = new AtomicInteger();
        ECSSystem first = new ECSSystem() {
            @Override
            public void run(World world, double deltaSeconds) {
                order.set(order.get() * 10 + 1);
            }
        };
        ECSSystem second = new ECSSystem() {
            @Override
            public void run(World world, double deltaSeconds) {
                order.set(order.get() * 10 + 2);
            }
        };

        SystemRunner runner = new SystemRunner()
                .addSystem(second, 10)
                .addSystem(first, 0);

        World world = World.builder()
                .registerComponents(jecs.core.TestComponents.TestComponentA.class)
                .build();
        runner.run(world, 0.5);

        assertEquals(12, order.get());
    }
}
