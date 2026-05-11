package jecs.core.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathUtilsTest {

    public static Stream<Arguments> directories() {
        return Stream.of(
                Arguments.of(
                        Set.of("clocks", "system", "utils", "annotation", "config", "registry", "query"),
                        "src/main/java/jecs/core"
                )
        );
    }

    @ParameterizedTest
    @MethodSource("directories")
    void getAllDirectoriesInProjectPackage(Set<String> expected, String packagePath) {
        assertEquals(expected, PathUtils.getAllDirectoriesInPackage(packagePath));
    }

    @Test
    void getAllDirectoriesInProject() {
        Set<String> directories = PathUtils.getAllDirectoriesInProject();
        assertTrue(directories.contains("config"));
        assertTrue(directories.contains("registry"));
        assertTrue(directories.contains("query"));
    }

    @Test
    void getAllDirectoriesInJecsCore() {
        Set<String> directories = PathUtils.getAllDirectoriesInJecsCore();
        assertTrue(directories.isEmpty() || directories.contains("jecs.core"));
    }
}
