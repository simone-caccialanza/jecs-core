package jecs.core;

import jecs.core.clocks.GameClock;
import jecs.core.config.JecsConfig;

import java.util.function.BooleanSupplier;

/**
 * Runs {@link World} systems on a fixed timestep driven by {@link GameClock}.
 */
public final class FixedTimestepLoop {

    private final World world;
    private final GameClock clock;
    private final BooleanSupplier running;

    public FixedTimestepLoop(World world, JecsConfig config) {
        this(world, new GameClock(config), () -> true);
    }

    public FixedTimestepLoop(World world, GameClock clock, BooleanSupplier running) {
        this.world = world;
        this.clock = clock;
        this.running = running;
    }

    public void run() {
        while (running.getAsBoolean()) {
            clock.advanceFrame();
            while (clock.hasPendingTick()) {
                world.updateSystems(clock.timePerTick());
                clock.consumeTick();
            }
        }
    }

    public GameClock clock() {
        return clock;
    }
}
