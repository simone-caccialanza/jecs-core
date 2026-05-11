package jecs.core;

import jecs.core.config.JecsInitializationException;
import jecs.core.registry.ComponentRegistry;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages archetypes and the archetype lookup table for a single {@link World}.
 */
public final class ArchetypeManager {

    private final ComponentRegistry componentRegistry;
    private final Map<ComponentSignature, Archetype> archetypes = new HashMap<>();
    private final Set<Archetype>[] archetypeTable;

    @SuppressWarnings("unchecked")
    ArchetypeManager(ComponentRegistry componentRegistry) {
        this.componentRegistry = componentRegistry;
        this.archetypeTable = new Set[Math.max(componentRegistry.componentCount(), 1)];
        for (int index = 0; index < archetypeTable.length; index++) {
            archetypeTable[index] = new HashSet<>();
        }
    }

    public Archetype getOrCreateArchetype(ComponentSignature signature) {
        Archetype existing = archetypes.get(signature);
        if (existing != null) {
            return existing;
        }

        Archetype created = new Archetype(signature);
        archetypes.put(signature, created);
        updateArchetypeTable(created);
        return created;
    }

    public Archetype getArchetype(ComponentSignature signature) {
        return archetypes.get(signature);
    }

    @SafeVarargs
    public final Set<Archetype> archetypesWithTypes(Class<? extends ComponentBase>... componentTypes) {
        if (componentTypes == null || componentTypes.length == 0) {
            return Collections.emptySet();
        }

        Set<Archetype> matches = null;
        for (Class<? extends ComponentBase> componentType : componentTypes) {
            int tableIndex = componentRegistry.tableIndexOf(componentType);
            if (tableIndex < 0 || tableIndex >= archetypeTable.length) {
                return Collections.emptySet();
            }
            Set<Archetype> row = archetypeTable[tableIndex];
            if (matches == null) {
                matches = new HashSet<>(row);
            } else {
                matches.retainAll(row);
            }
        }
        return matches == null ? Collections.emptySet() : Set.copyOf(matches);
    }

    public Collection<Archetype> archetypes() {
        return Collections.unmodifiableCollection(archetypes.values());
    }

    private void updateArchetypeTable(Archetype archetype) {
        for (Class<? extends ComponentBase> componentType : archetype.signature().componentTypes()) {
            int tableIndex = componentRegistry.tableIndexOf(componentType);
            if (tableIndex < 0 || tableIndex >= archetypeTable.length) {
                throw new JecsInitializationException("Component table index out of bounds: " + componentType.getName());
            }
            archetypeTable[tableIndex].add(archetype);
        }
    }
}
