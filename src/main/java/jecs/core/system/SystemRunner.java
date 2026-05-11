package jecs.core.system;

import jecs.core.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Executes registered systems in priority order.
 */
public final class SystemRunner {

    private final List<RegisteredSystem> systems = new ArrayList<>();

    public SystemRunner addSystem(ECSSystem system) {
        return addSystem(system, 0);
    }

    public SystemRunner addSystem(ECSSystem system, int priority) {
        systems.add(new RegisteredSystem(system, priority));
        systems.sort(Comparator.comparingInt(RegisteredSystem::priority));
        return this;
    }

    public List<ECSSystem> systems() {
        return systems.stream().map(RegisteredSystem::system).toList();
    }

    public void run(World world, double deltaSeconds) {
        for (RegisteredSystem registeredSystem : systems) {
            registeredSystem.system().run(world, deltaSeconds);
        }
    }

    private record RegisteredSystem(ECSSystem system, int priority) {
    }
}
