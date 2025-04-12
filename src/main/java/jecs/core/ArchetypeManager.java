package jecs.core;

import java.util.*;
import java.util.stream.Collectors;

public class ArchetypeManager {
    // Key: Set of component types (normalized), Value: Archetype instance
    private static final Map<Set<Class<? extends ComponentBase>>, Archetype> archetypes = new HashMap<>();
    protected static Map<Class<? extends ComponentBase>, Set<Archetype>> archetypeTable = new HashMap<>();

    public static Archetype getOrCreateArchetype(Set<Class<? extends ComponentBase>> componentTypes) {
        Set<Class<? extends ComponentBase>> key = normalize(componentTypes);

        // Reuse existing archetype if it exists
        Archetype existing = archetypes.get(key);
        if (existing != null) return existing;

        // Otherwise, create a new one
        Archetype newArchetype = new Archetype(key);
        archetypes.put(key, newArchetype);
        updateArchetypeTable(componentTypes);
        return newArchetype;
    }

    public static Archetype getArchetype(Set<Class<? extends ComponentBase>> componentTypes) {
        Set<Class<? extends ComponentBase>> key = normalize(componentTypes);
        return archetypes.get(key);
    }

    // Normalize the set so the key is consistent
    private static Set<Class<? extends ComponentBase>> normalize(Set<Class<? extends ComponentBase>> componentTypes) {
        // Return an immutable sorted set for consistent hashing
        return componentTypes.stream()
                .sorted(Comparator.comparing(Class::getName))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * @param components the rows to pick up from the archetype table
     * @return the intersection of the archetype table rows specified in components parameter
     */
    public static Set<Archetype> allArchetypesWithType(List<Class<? extends ComponentBase>> components) {

        if (Objects.isNull(components) || components.isEmpty()) return Collections.emptySet();

        // pick the row of each component from the archetype table
        var rows = components.stream()
                .map(component -> archetypeTable.get(component))
                .filter(Objects::nonNull)
                .toList();

        // early returns
        if (rows.isEmpty()) return Collections.emptySet();
        if (rows.size() == 1) return rows.getFirst();

        // do set intersections
        return rows.stream().reduce((row1, row2) -> {
            Set<Archetype> copyRow1 = new HashSet<>(row1);
            copyRow1.retainAll(row2);
            return copyRow1;
        }).orElse(new HashSet<>()).stream().filter(Objects::nonNull).collect(Collectors.toSet()); // TODO explain this line
    }

    /**
     * Takes the archetype and adds all its combination to the archetype set
     *
     * @param archetypeType the new type to add to the archetype table
     */
    private static void updateArchetypeTable(Set<Class<? extends ComponentBase>> archetypeType) {
        var allCombinations = allCombinationsOf(archetypeType.stream().toList()); // big-O is n^2
        allCombinations.forEach(combination -> { // big-O is n^2
            var archetypeRetrieved = getArchetype(new HashSet<>(combination));
            if (archetypeRetrieved != null) {
                combination.forEach(componentType -> {

                    archetypeTable.computeIfAbsent(componentType, key ->
                            new HashSet<>(List.of(archetypeRetrieved)));

                    if (archetypeTable.containsKey(componentType)) {
                        archetypeTable.get(componentType).add(archetypeRetrieved);
                    }
                });
            }
        });
    }

    /**
     * @param input list of objects to combine
     * @param <T>   type of the input
     * @return List of all combinations of input
     */
    public static <T> List<List<T>> allCombinationsOf(List<T> input) {
        List<List<T>> allCombinations = new ArrayList<>();
        generateCombinations(input, 0, new ArrayList<>(), allCombinations);
        return allCombinations;
    }

    //This is recursive
    private static <T> void generateCombinations(List<T> input, int startIndex, List<T> currentCombination, List<List<T>> allCombinations) {

        // Check following elements
        for (int i = startIndex; i < input.size(); i++) {
            currentCombination.add(input.get(i));
            generateCombinations(input, i + 1, currentCombination, allCombinations);
            currentCombination.removeLast(); // <- backtracking logic o.O
        }

        // Add current combination
        // Moving this before the for loop, also produces the empty result (if currentCombination is empty at the beginnig)
        if (!currentCombination.isEmpty()) allCombinations.add(new ArrayList<>(currentCombination));
    }
}
