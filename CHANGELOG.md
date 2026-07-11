# Changelog

## 0.1.0-SNAPSHOT

### Breaking changes

- ECS state is scoped to `World` instead of static managers.
- Component table indices are assigned by `ComponentRegistry` during bootstrap.
- `ComponentBase` no longer requires `castToChild`, `compareTo`, or manual `tableIndex()`.
- `GameClock` is instance-based and no longer writes ticks to stdout.
- `SystemEngine.run` now receives `World` and `deltaSeconds`.
- `MAP_WIDTH` and `MAP_LENGTH` were removed from core configuration.
- `GameLoop` is now an abstract `start()` entry point; use `FixedTimestepGameLoop` or `GameLogicLoop`.
- `GameClock.ticks()` and `GameClock.delta()` were replaced by `simulationTicks()`, `frames()`, and `accumulatedNanos()`.

### Added

- `JecsConfig`, `ComponentRegistry`, `EntityQuery`, `SystemRunner`, and `FixedTimestepLoop`.
- Entity destruction and automatic cleanup when the last component is removed.
- Loop pacing via `LoopPacer`, `max_ticks_per_frame`, and `pacing_fps`.
- `SystemPhase` with simulation and render system scheduling.
- `World.renderSystems(double alpha)` and `FixedTimestepGameLoop`.

