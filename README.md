# jECScore

Java 17 archetype-based ECS library (`org.jecs:jecs-core`).

## Quick start

```java
World world = World.builder()
        .registerComponentsFrom(MyComponents.class)
        .addSystem(new MovementSystem())
        .addRenderSystem(new RenderSystem())
        .build();

Game game = new Game(new MyLoader(), new FixedTimestepGameLoop(world));
game.start();
```

## Component registration

Annotate component types with `@JecsComponent` and register them when building a `World`:

- `registerComponents(MyComponent.class, ...)`
- `registerComponentsFrom(AnchorClass.class)` to scan the anchor package on the classpath

## Tick loop

`FixedTimestepGameLoop` drives simulation with a nanosecond accumulator:

- `max_ticks_per_frame` caps catch-up simulation steps per frame
- `pacing_fps` parks the outer loop to avoid busy spinning
- simulation systems receive a fixed `deltaSeconds`
- render systems receive interpolation `alpha` between ticks

`GameLogicLoop` remains available for simple non-ECS loops.

## Configuration

Runtime limits and tick rate are loaded from `jecs-constants.properties` on the classpath.

## Build

```bash
./gradlew test check publishToMavenLocal
```
