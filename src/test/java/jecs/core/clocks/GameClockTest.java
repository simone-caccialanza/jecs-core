package jecs.core.clocks;

import jecs.core.config.JecsConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameClockTest {

    @Test
    @DisplayName("GameClock increments ticks by one when update")
    void update() {
        GameClock clock = new GameClock(JecsConfig.load());
        long startTicks = clock.ticks();
        double startDelta = clock.delta();
        clock.update();

        assertTrue(startTicks < clock.ticks());
        assertEquals(startTicks, clock.ticks() - 1);
        assertTrue(startDelta < clock.delta());
    }
}
