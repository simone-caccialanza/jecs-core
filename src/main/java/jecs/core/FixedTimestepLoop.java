package jecs.core;

import jecs.core.clocks.GameClock;
import jecs.core.clocks.LoopPacer;
import jecs.core.config.JecsConfig;

import java.util.function.BooleanSupplier;

/**
 * Runs {@link World} systems on a fixed timestep driven by {@link GameClock}.
 */
public final class FixedTimestepLoop {

    private final World world;
    private final JecsConfig config;
    private final GameClock clock;
    private final LoopPacer pacer;
    private final BooleanSupplier running;
    private final boolean pacingEnabled;

    public FixedTimestepLoop(World world, JecsConfig config) {
        this(world, config, new GameClock(config), new LoopPacer(), () -> true, true);
    }

    public FixedTimestepLoop(World world, GameClock clock, BooleanSupplier running) {
        this(world, JecsConfig.load(), clock, new LoopPacer(), running, false);
    }

    FixedTimestepLoop(
            World world,
            JecsConfig config,
            GameClock clock,
            LoopPacer pacer,
            BooleanSupplier running,
            boolean pacingEnabled
    ) {
        this.world = world;
        this.config = config;
        this.clock = clock;
        this.pacer = pacer;
        this.running = running;
        this.pacingEnabled = pacingEnabled;
    }

    public void run() {
        while (running.getAsBoolean()) {
            long frameStartNanos = System.nanoTime();
            clock.advanceFrame();
            runSimulationTicks();
            world.renderSystems(clock.alpha());
            if (pacingEnabled) {
                pacer.pace(frameStartNanos, config);
            }
        }
    }

    public void runFrame() {
        clock.advanceFrame();
        runSimulationTicks();
        world.renderSystems(clock.alpha());
    }

    public int runSimulationTicks() {
        int processedTicks = 0;
        while (clock.hasPendingTick() && processedTicks < config.maxTicksPerFrame()) {
            world.updateSystems(clock.timePerTick());
            clock.consumeTick();
            processedTicks++;
        }
        return processedTicks;
    }

    public GameClock clock() {
        return clock;
    }

    public JecsConfig config() {
        return config;
    }
}
