package jecs.core.clocks;

import jecs.core.config.JecsConfig;

/**
 * Decouples real time from fixed virtual ticks.
 */
public final class GameClock {

    private final double timePerTick;
    private long ticks;
    private double delta;
    private long lastTime;

    public GameClock(JecsConfig config) {
        this.timePerTick = 1.0 / config.tickPerSecond();
        this.lastTime = System.nanoTime();
    }

    public double timePerTick() {
        return timePerTick;
    }

    public long ticks() {
        return ticks;
    }

    public double delta() {
        return delta;
    }

    public void update() {
        long now = System.nanoTime();
        delta += (now - lastTime) / 1_000_000_000.0;
        lastTime = now;
        ticks++;
    }

    public boolean shouldTick() {
        return delta >= timePerTick;
    }

    public void tick() {
        delta -= timePerTick;
    }
}
