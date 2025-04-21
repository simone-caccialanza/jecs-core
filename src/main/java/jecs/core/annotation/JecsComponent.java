package jecs.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark a class as a Jecs component.
 * This annotation is used for automatic component detection and registration.
 * <p>
 * Classes annotated with this annotation should have a public no-argument constructor.
 * </p>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface JecsComponent {
}
