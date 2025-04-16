package jecs.core;

import jecs.core.utils.GlobalConstants;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.stream.Collectors;

@SuppressWarnings({"unchecked","unused"})
public class ArchetypeManager {

    protected ArchetypeManager(){}
    // Key: Set of component types (normalized), Value: Archetype instance
    private static final Map<Set<Class<? extends ComponentBase>>, Archetype> archetypes = new HashMap<>();

    protected static Set<Archetype>[] archetypeTable = new HashSet[GlobalConstants.NUM_OF_COMPONENTS];

    static {
        for (int i = 0; i < archetypeTable.length; i++) {
            archetypeTable[i] = new HashSet<>();
        }
    }

    public static Archetype getOrCreateArchetype(Set<Class<? extends ComponentBase>> key) {

        // Reuse existing archetype if it exists
        Archetype existing = archetypes.get(key);
        if (existing != null) return existing;

        // Otherwise, create a new one
        Archetype newArchetype = new Archetype(key);
        archetypes.put(key, newArchetype);
        updateArchetypeTable(newArchetype);
        return newArchetype;
    }

    public static Archetype getArchetype(Set<Class<? extends ComponentBase>> key) {
        return archetypes.get(key);
    }

    /**
     * @param components the rows to pick up from the archetype table
     * @return the intersection of the archetype table rows specified in components parameter
     */
    public static Set<Archetype> allArchetypesWithType(Class<? extends ComponentBase>... components) {

        if (Objects.isNull(components) || components.length == 0) return Collections.emptySet();

        // pick the row of each component from the archetype table
        List<Set<Archetype>> rows = Arrays.stream(components)
                .map(component -> {
                    try {
                        return archetypeTable[getTableIndexOf(component)];
                    } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException _) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

        // early returns
        if (rows.isEmpty()) return Collections.emptySet();
        if (rows.size() == 1) return rows.getFirst();

        // do intersections
        return rows.stream().reduce((row1, row2) -> {
                    HashSet<Archetype> copyRow1 = new HashSet<>(row1);
                    copyRow1.retainAll(row2);
                    return copyRow1;
                }).orElse(new HashSet<>())
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }


    /**
     * Takes the archetype and adds all its combination to the archetype set
     *
     * @param archetype the new archetype to add to the archetype table
     */
    private static void updateArchetypeTable(Archetype archetype) {
        archetype.getComponentTypes().forEach(componentClass -> {

            int index;
            try {
                index = getTableIndexOf(componentClass);
            } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException _) {
                return;
            }

            if (archetypeTable[index] == null) {
                archetypeTable[index] = new HashSet<>();
            }

            archetypeTable[index].add(archetype);
        });
    }

    private static int getTableIndexOf(Class<? extends ComponentBase> componentType) throws IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        return (int) componentType.getDeclaredMethod("tableIndex").invoke(null);
    }
}


