package jecs.core;

import jecs.core.system.ECSSystem;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FixedTimestepGameLoopTest {

    @Test
    void runsSimulationAndRenderSystemsPerFrame() {
        AtomicInteger simulationRuns = new AtomicInteger();
        AtomicInteger renderRuns = new AtomicInteger();

        World world = World.builder()
                .registerComponents(jecs.core.TestComponents.TestComponentA.class)
                .addSystem(new ECSSystem() {
                    @Override
                    public void run(World world, double deltaSeconds) {
                        simulationRuns.incrementAndGet();
                    }
                })
                .addRenderSystem(new ECSSystem() {
                    @Override
                    public void run(World world, double deltaSeconds) {
                        renderRuns.incrementAndGet();
                    }
                })
                .build();

        FixedTimestepGameLoop gameLoop = new FixedTimestepGameLoop(world);
        gameLoop.loop().runFrame();

        assertEquals(0, simulationRuns.get());
        assertEquals(1, renderRuns.get());
    }
}
