package jecs.core.system;

/**
 * The SystemEngine interface is used to define a system engine that can be run.
 * It is a marker interface that does not define any methods or properties.
 * <p>
 * This interface is used to mark classes that are intended to be used as system engines in the ECS framework.
 * Classes implementing this interface should provide their own implementation of the run() method.
 */
@SuppressWarnings("unused")
public interface SystemEngine {
    void run();
}
