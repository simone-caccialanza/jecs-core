# Changelog

## 0.1.0-SNAPSHOT

### Breaking changes

- ECS state is scoped to `World` instead of static managers.
- Component table indices are assigned by `ComponentRegistry` during bootstrap.
- `ComponentBase` no longer requires `castToChild`, `compareTo`, or manual `tableIndex()`.
- `GameClock` is instance-based and no longer writes ticks to stdout.
- `SystemEngine.run` now receives `World` and `deltaSeconds`.
- `MAP_WIDTH` and `MAP_LENGTH` were removed from core configuration.

### Added

- `JecsConfig`, `ComponentRegistry`, `EntityQuery`, `SystemRunner`, and `FixedTimestepLoop`.
- Entity destruction and automatic cleanup when the last component is removed.
