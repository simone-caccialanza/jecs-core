package jecs.core.system;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public abstract class ECSSystem<T extends ECSSystem<T>> implements SystemEngine {
    private static final Map<Class<? extends ECSSystem<?>>, ECSSystem<?>> INSTANCES = new ConcurrentHashMap<>();

    private static final Map<Class<? extends SystemEngine>, SystemEngine> SYSTEMS = new HashMap<>();

    protected ECSSystem(Class<T> clazz) {
        if (INSTANCES.containsKey(getClass())) {
            throw new IllegalStateException("Instance already exists!");
        }
        INSTANCES.put(clazz, this);
    }

    @SuppressWarnings({"unchecked", "java:S3011"})
    protected static <T extends ECSSystem<T>> T getInstanceOf(Class<T> clazz) {
        if (INSTANCES.containsKey(clazz)) return (T) INSTANCES.get(clazz);

        try {
            Constructor<T> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            T newInstance = constructor.newInstance();
            registerSystem(newInstance);
            return newInstance;
        } catch (Exception _) {
            return null;
        }
    }

    private static <T extends ECSSystem<T>> void registerSystem(T system) {
        if (SYSTEMS.putIfAbsent(system.getClass(), system) != null) throw new IllegalArgumentException();
    }
}
