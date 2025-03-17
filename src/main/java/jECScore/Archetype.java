package jECScore;

import java.util.*;
import java.util.stream.Collectors;

import static jECScore.utils.GlobalConstants.MAX_COMPONENTS_OF_EACH_TYPE;
import static jECScore.utils.GlobalConstants.NUM_OF_COMPONENTS;

/**
 * This implementation does provide partitions of components universe.
 */
public class Archetype {

    //Each row is named with a component and contains a set of Archetypes having the component in their type
    protected static Map<Class<? extends ComponentBase>, Set<Archetype>> archetypeTable;
    //TODO add comment
    static Map<Vector<Class<? extends ComponentBase>>, Archetype> archetypeIndex = HashMap.newHashMap(NUM_OF_COMPONENTS);
    // Had come issues with generics (Archetype<T>), I'll try in the future
    public final Vector<Class<? extends ComponentBase>> type;
    // I want all components to be already grouped
    // Can be optimized using only a Vector and a fixed index key mapped for each possible archetype
    // (not efficient with arrays but probably efficient with Vector)
    public final Map<Class<? extends ComponentBase>, Vector<? extends ComponentBase>> components;

    /**
     * Index used to store components of same entity at same index
     */
    private int componentsIndex;

    static {
        archetypeTable = new HashMap<>(NUM_OF_COMPONENTS, 1);
    }

    private Archetype(Vector<Class<? extends ComponentBase>> type) {
        this.type = new Vector<>(type);
        components = new HashMap<>(type.size(), 1);
        componentsIndex = 0;
        type.forEach(t -> components.put(t, new Vector<>(MAX_COMPONENTS_OF_EACH_TYPE)));

        updateArchetypeTable(type);
    }

    /**
     * Custom initialization of Archetype
     *
     * @param type type of the new Archetype
     * @return a new Archetype of the given type otherwise
     */
    public static Archetype getArchetype(Vector<Class<? extends ComponentBase>> type) {
        if (archetypeIndex.containsKey(type)) return archetypeIndex.get(type);
        return new Archetype(type);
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

    /**
     * @param c   the class of the component
     * @param <T> the actual type of the component
     * @return a Vector of all components of the type T in this Archetype
     */
    public <T extends ComponentBase> Vector<T> getComponentsOfType(Class<T> c) {
        if (components.get(c) == null) return new Vector<>();
        return new Vector<>(components.get(c).stream().map(c::cast).toList());
    }


    public Vector<ComponentBase> getComponentsOfTypes(List<Class<? extends ComponentBase>> classes) {
        throw new UnsupportedOperationException("Not yet implemented");
//        var listOfComponentsByType = classes.stream()
//                .map(c -> new HashSet<>(getComponentsOfType(c)))
//                .toList();
//
//        if(listOfComponentsByType.isEmpty()) return new Vector<>();
//        if(listOfComponentsByType.size()==1) return new Vector<>(listOfComponentsByType.getFirst());
//        var intersectionSet = listOfComponentsByType.getFirst();
//        // Old but gold for loop just to skip the first element
//        // Do interception between all components set in order to get the components wit
//        for (int i = 1; i < intersectionSet.size(); i++) {
//            intersectionSet.retainAll(listOfComponentsByType.get(i));
//        }
//        return new Vector<>(intersectionSet);
    }

    /**
     * Takes the archetype and adds all its combination to the archetype set
     *
     * @param archetypeType the new type to add to the archetype table
     */
    private void updateArchetypeTable(Vector<Class<? extends ComponentBase>> archetypeType) {
        archetypeIndex.put(type, this);
        var allCombinations = allCombinationsOf(archetypeType); // big-O is n^2
        allCombinations.forEach(combination -> { // big-O is n^2
            var archetypeRetrieved = GameLogic.retrieveArchetype(new Vector<>(combination.stream().sorted(Comparator.comparing(Class::getName)).toList()));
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
     * Adds addingComponents to the components of this Archetype.
     * Components of same entity are stored at same index.
     *
     * @param addingComponents components to add
     * @return true if components are correctly added, false otherwise
     */
    public boolean addComponents(List<? extends ComponentBase> addingComponents) {
        boolean added = true;

        for (ComponentBase component : addingComponents) {
            //check if component can be added to this archetype
            int i = type.indexOf(component.getClass(), 0);
            if (i == -1) {
                added = false;
                continue;
            }

            //crucial line, all components are added at same index
            components.get(type.get(i)).add(componentsIndex, component.castToChild(component));
        }
        componentsIndex++;

        return added;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        components.entrySet().forEach(entry -> {
            sb.append("\n");
            sb.append(entry.getKey().getSimpleName())
                    .append(" -> ");
            entry.getValue().forEach(value -> sb.append(value).append(" "));
        });
        return sb.toString();
    }
}
