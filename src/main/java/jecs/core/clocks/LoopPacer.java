package jecs.core.clocks;

import jecs.core.config.JecsConfig;

import java.util.concurrent.locks.LockSupport;

/**
 * Limits how fast the outer loop spins by parking until the target frame budget elapses.
 */
public final class LoopPacer {

    public void pace(long frameStartNanos, JecsConfig config) {
        long elapsed = System.nanoTime() - frameStartNanos;
        long remaining = config.targetFrameNanos() - elapsed;
        if (remaining > 0) {
            LockSupport.parkNanos(remaining);
        }
    }
}
