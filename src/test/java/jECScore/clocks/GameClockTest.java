package jECScore.clocks;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
class GameClockTest {

    @Test
    @DisplayName("GameClock increments ticks by one when update")
    void update() {
        var startTicks = GameClock.ticks;
        var startDelta = GameClock.delta;
        GameClock.update();

        assertTrue(startTicks < GameClock.ticks);
        assertEquals(startTicks, GameClock.ticks - 1);

        assertTrue(startDelta < GameClock.delta);
    }
}