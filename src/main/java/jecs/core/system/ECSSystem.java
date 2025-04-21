package jecs.core.system;

import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ECSSystem is a base class for all ECS systems.
 * It provides a singleton instance of each system.
 *
 * @param <T> The type of the system
 */
@SuppressWarnings("unused")
public abstract class ECSSystem<T extends ECSSystem<T>> implements SystemEngine {
    private static final Map<Class<? extends ECSSystem<?>>, ECSSystem<?>> INSTANCES = new ConcurrentHashMap<>();

    protected ECSSystem(Class<T> clazz) {
        if (INSTANCES.containsKey(getClass())) {
            throw new IllegalStateException("Instance already exists!");
        }
        INSTANCES.put(clazz, this);
    }

    @SuppressWarnings({"unchecked", "java:S3011"})
    protected static <T extends ECSSystem<T>> T getInstanceOf(Class<T> clazz) {
        return (T) INSTANCES.computeIfAbsent(clazz, key -> {
            try {
                Constructor<T> constructor = clazz.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Exception _) {
                return null;
            }
        });
    }
}
