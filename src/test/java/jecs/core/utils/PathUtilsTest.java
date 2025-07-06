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
                Arguments.of(Set.of("clocks", "system", "utils", "annotation"), "src/main/java/jecs/core")
        );
    }

    @ParameterizedTest
    @MethodSource("directories")
    void getAllDirectoriesInProjectPackage(Set<String> expected, String packagePath) {
        assertEquals(expected, PathUtils.getAllDirectoriesInPackage(packagePath));
    }

    @Test
    void getAllDirectoriesInProject() {
        assertEquals(Set.of("jecs.core.clocks", "jecs", "jecs.core.utils", "jecs.core", "jecs.core.system", "jecs.core.annotation"), PathUtils.getAllDirectoriesInProject());
    }

    @Test
    void getAllDirectoriesInJecsCore() {
        assertEquals(Set.of("jecs.core.clocks", "jecs", "jecs.core.utils", "jecs.core", "jecs.core.system", "jecs.core.annotation"), PathUtils.getAllDirectoriesInJecsCore());
    }
}