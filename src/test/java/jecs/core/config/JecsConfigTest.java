package jecs.core.config;

import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JecsConfigTest {

    @Test
    void loadsLoopLimitsFromProperties() {
        Properties properties = new Properties();
        properties.setProperty("tick_per_second", "4");
        properties.setProperty("max_ticks_per_frame", "3");
        properties.setProperty("pacing_fps", "60");

        JecsConfig config = JecsConfig.load(properties);

        assertEquals(4, config.tickPerSecond());
        assertEquals(3, config.maxTicksPerFrame());
        assertEquals(1_000_000_000L / 60, config.targetFrameNanos());
    }
}
