package jecs.core;

import jecs.core.config.JecsConfig;

import java.util.function.BooleanSupplier;

/**
 * {@link GameLoop} implementation backed by {@link FixedTimestepLoop}.
 */
public final class FixedTimestepGameLoop extends GameLoop {

    private final FixedTimestepLoop loop;

    public FixedTimestepGameLoop(World world) {
        this(new FixedTimestepLoop(world, world.config()));
    }

    public FixedTimestepGameLoop(World world, JecsConfig config) {
        this(new FixedTimestepLoop(world, config));
    }

    FixedTimestepGameLoop(FixedTimestepLoop loop) {
        this.loop = loop;
    }

    @Override
    public void start() {
        loop.run();
    }

    public FixedTimestepLoop loop() {
        return loop;
    }

    public static FixedTimestepGameLoop withRunning(World world, BooleanSupplier running) {
        return new FixedTimestepGameLoop(
                new FixedTimestepLoop(world, world.config(), new jecs.core.clocks.GameClock(world.config()), new jecs.core.clocks.LoopPacer(), running, true)
        );
    }
}
