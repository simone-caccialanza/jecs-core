package jecs.core.system;

import jecs.core.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Executes registered systems in priority order by phase.
 */
public final class SystemRunner {

    private final List<RegisteredSystem> systems = new ArrayList<>();

    public SystemRunner addSystem(ECSSystem system) {
        return addSystem(system, 0, SystemPhase.SIMULATION);
    }

    public SystemRunner addSystem(ECSSystem system, int priority) {
        return addSystem(system, priority, SystemPhase.SIMULATION);
    }

    public SystemRunner addSystem(ECSSystem system, int priority, SystemPhase phase) {
        systems.add(new RegisteredSystem(system, priority, phase));
        systems.sort(Comparator.comparingInt(RegisteredSystem::priority));
        return this;
    }

    public List<ECSSystem> systems() {
        return systems.stream().map(RegisteredSystem::system).toList();
    }

    public void run(World world, double deltaSeconds) {
        runSimulation(world, deltaSeconds);
    }

    public void runSimulation(World world, double deltaSeconds) {
        runPhase(world, deltaSeconds, SystemPhase.SIMULATION);
    }

    public void runRender(World world, double alpha) {
        runPhase(world, alpha, SystemPhase.RENDER);
    }

    private void runPhase(World world, double stepValue, SystemPhase phase) {
        for (RegisteredSystem registeredSystem : systems) {
            if (registeredSystem.phase() == phase) {
                registeredSystem.system().run(world, stepValue);
            }
        }
    }

    private record RegisteredSystem(ECSSystem system, int priority, SystemPhase phase) {
    }
}
