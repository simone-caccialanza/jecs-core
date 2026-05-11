package jecs.core;

/**
 * Stable entity handle scoped to a {@link World}.
 */
public final class Entity {

    private final World world;
    private final int id;

    Entity(World world, int id) {
        this.world = world;
        this.id = id;
    }

    public int id() {
        return id;
    }

    public World world() {
        return world;
    }

    public boolean isAlive() {
        return world.isEntityAlive(id);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Entity entity = (Entity) object;
        return id == entity.id && world == entity.world;
    }

    @Override
    public int hashCode() {
        return 31 * world.hashCode() + id;
    }
}
