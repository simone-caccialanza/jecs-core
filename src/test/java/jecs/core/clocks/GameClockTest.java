package jecs.core.clocks;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameClockTest {

    @Test
    @DisplayName("advanceFrame tracks frames without consuming simulation ticks")
    void advanceFrameTracksFrames() {
        GameClock clock = new GameClock(50_000_000L);
        clock.advanceFrame(1_000_000_000L);
        clock.advanceFrame(1_010_000_000L);

        assertEquals(2, clock.frames());
        assertEquals(0, clock.simulationTicks());
        assertFalse(clock.hasPendingTick());
    }

    @Test
    @DisplayName("consumeTick advances simulation ticks and reduces the accumulator")
    void consumeTickAdvancesSimulation() {
        GameClock clock = new GameClock(50_000_000L);
        clock.advanceFrame(1_000_000_000L);
        clock.advanceFrame(1_100_000_000L);

        clock.consumeTick();
        clock.consumeTick();

        assertEquals(2, clock.simulationTicks());
        assertEquals(0, clock.accumulatedNanos());
        assertFalse(clock.hasPendingTick());
    }

    @Test
    @DisplayName("alpha reflects remaining time until the next simulation tick")
    void alphaReflectsRemainingTime() {
        GameClock clock = new GameClock(100L);
        clock.advanceFrame(0L);
        clock.advanceFrame(25L);

        assertEquals(0.25, clock.alpha(), 0.0001);
    }

    @Test
    @DisplayName("consumeTick fails when no simulation tick is pending")
    void consumeTickRequiresPendingTick() {
        GameClock clock = new GameClock(100L);
        assertThrows(IllegalStateException.class, clock::consumeTick);
    }
}
