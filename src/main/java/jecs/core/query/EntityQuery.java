package jecs.core.query;

import jecs.core.Archetype;
import jecs.core.World;

import java.util.HashSet;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Query result over entities that match a component signature.
 */
public final class EntityQuery implements Iterable<Integer> {

    private final World world;
    private final Set<Archetype> archetypes;

    public EntityQuery(World world, Set<Archetype> archetypes) {
        this.world = world;
        this.archetypes = Set.copyOf(archetypes);
    }

    public Set<Integer> entityIds() {
        Set<Integer> entities = new HashSet<>();
        for (Archetype archetype : archetypes) {
            for (int entityId : archetype.entityIds()) {
                if (world.isEntityAlive(entityId)) {
                    entities.add(entityId);
                }
            }
        }
        return entities;
    }

    @Override
    public Iterator<Integer> iterator() {
        return entityIds().iterator();
    }

    public Set<Archetype> archetypes() {
        return archetypes;
    }
}
