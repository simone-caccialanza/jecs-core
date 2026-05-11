# jECScore

Java 17 archetype-based ECS library (`org.jecs:jecs-core`).

## Quick start

```java
World world = World.builder()
        .registerComponentsFrom(MyComponents.class)
        .addSystem(new MovementSystem())
        .build();

Entity entity = world.createEntity(new Position(), new Velocity());
world.updateSystems(1.0 / world.config().tickPerSecond());
```

## Component registration

Annotate component types with `@JecsComponent` and register them when building a `World`:

- `registerComponents(MyComponent.class, ...)`
- `registerComponentsFrom(AnchorClass.class)` to scan the anchor package on the classpath

## Configuration

Runtime limits and tick rate are loaded from `jecs-constants.properties` on the classpath.

## Build

```bash
./gradlew test check publishToMavenLocal
```
