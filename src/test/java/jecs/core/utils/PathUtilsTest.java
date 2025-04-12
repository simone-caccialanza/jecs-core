package jecs.core.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PathUtilsTest {

    public static Stream<Arguments> directories() {
        return Stream.of(
                Arguments.of(Set.of("clocks", "system", "utils"), "src/main/java/org/ECSlib")
        );
    }

    @ParameterizedTest
    @MethodSource("directories")
    void getAllDirectoriesInProjectPackage(Set<String> expected, String packagePath) {
        assertEquals(expected, PathUtils.getAllDirectoriesInPackage(packagePath));
    }

    @Test
    void getAllDirectoriesInProject() {
        assertEquals(Set.of("org", "org.annotationlib", "org.annotationlib.annotations", "org.ECSlib", "org.ECSlib.clocks", "org.ECSlib.system",
                "org.ECSlib.utils", "org.townsimulator", "org.townsimulator.components", "org.townsimulator.systems",
                "org.townsimulator.utils"), PathUtils.getAllDirectoriesInProject());
    }
}