package jecs.core.clocks;

import jecs.core.config.JecsConfig;

/**
 * Fixed-timestep clock with a nanosecond accumulator and render interpolation alpha.
 */
public final class GameClock {

    private final long nanosPerTick;
    private long accumulatedNanos;
    private long simulationTicks;
    private long frames;
    private long lastNanos;

    public GameClock(JecsConfig config) {
        this(1_000_000_000L / config.tickPerSecond());
    }

    public GameClock(long nanosPerTick) {
        if (nanosPerTick <= 0) {
            throw new IllegalArgumentException("nanosPerTick must be positive");
        }
        this.nanosPerTick = nanosPerTick;
        this.lastNanos = System.nanoTime();
    }

    public long nanosPerTick() {
        return nanosPerTick;
    }

    public double timePerTick() {
        return nanosPerTick / 1_000_000_000.0;
    }

    public long simulationTicks() {
        return simulationTicks;
    }

    public long frames() {
        return frames;
    }

    public long accumulatedNanos() {
        return accumulatedNanos;
    }

    public double accumulatedSeconds() {
        return accumulatedNanos / 1_000_000_000.0;
    }

    public void advanceFrame() {
        advanceFrame(System.nanoTime());
    }

    public void advanceFrame(long currentNanos) {
        long elapsed = currentNanos - lastNanos;
        if (elapsed > 0) {
            accumulatedNanos += elapsed;
        }
        lastNanos = currentNanos;
        frames++;
    }

    public boolean hasPendingTick() {
        return accumulatedNanos >= nanosPerTick;
    }

    public void consumeTick() {
        if (!hasPendingTick()) {
            throw new IllegalStateException("No pending simulation tick to consume");
        }
        accumulatedNanos -= nanosPerTick;
        simulationTicks++;
    }

    public double alpha() {
        if (nanosPerTick == 0) {
            return 0.0;
        }
        return Math.min(1.0, (double) accumulatedNanos / nanosPerTick);
    }
}
