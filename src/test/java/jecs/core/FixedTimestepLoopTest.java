package jecs.core;

import jecs.core.clocks.GameClock;
import jecs.core.clocks.LoopPacer;
import jecs.core.config.JecsConfig;
import jecs.core.system.ECSSystem;
import org.junit.jupiter.api.Test;

import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FixedTimestepLoopTest {

    @Test
    void capsSimulationTicksPerFrame() {
        Properties properties = new Properties();
        properties.setProperty("tick_per_second", "1");
        properties.setProperty("max_ticks_per_frame", "2");
        properties.setProperty("pacing_fps", "1");
        JecsConfig config = JecsConfig.load(properties);

        AtomicInteger simulationRuns = new AtomicInteger();
        World world = World.builder()
                .config(config)
                .registerComponents(jecs.core.TestComponents.TestComponentA.class)
                .addSystem(new ECSSystem() {
                    @Override
                    public void run(World world, double deltaSeconds) {
                        simulationRuns.incrementAndGet();
                    }
                })
                .build();

        GameClock clock = new GameClock(5L);
        clock.advanceFrame(0L);
        clock.advanceFrame(11L);

        FixedTimestepLoop loop = new FixedTimestepLoop(world, config, clock, new LoopPacer(), () -> true, false);
        int processedTicks = loop.runSimulationTicks();

        assertEquals(2, processedTicks);
        assertEquals(2, simulationRuns.get());
        assertEquals(1L, clock.accumulatedNanos());
        assertFalse(clock.hasPendingTick());
    }
}
