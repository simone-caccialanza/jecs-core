package jecs.core.system;

import jecs.core.World;

/**
 * Contract for ECS systems executed by {@link SystemRunner}.
 *
 * @param deltaSeconds fixed simulation delta in the simulation phase, interpolation alpha in the render phase
 */
public interface SystemEngine {

    void run(World world, double deltaSeconds);
}
