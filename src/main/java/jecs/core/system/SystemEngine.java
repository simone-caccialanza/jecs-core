package jecs.core.system;

import jecs.core.World;

/**
 * Contract for ECS systems executed by {@link SystemRunner}.
 */
public interface SystemEngine {

    void run(World world, double deltaSeconds);
}
