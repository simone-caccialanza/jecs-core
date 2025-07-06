package jecs.core.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;
import java.util.stream.Collectors;

import static jecs.core.utils.GlobalConstants.PROJECT_PACKAGE;

/**
 * Utility class to work with paths and directories in the project.
 */
public class PathUtils {

    private static final List<String> FILTERED_CLASS_PATH_ENTRIES = Arrays.stream(System.getProperty("java.class.path")
                    .split(File.pathSeparator))
            .filter(p -> p.contains("build"))
            .toList();

    private PathUtils() {
    }

    /**
     * Provides all directories in the standard java project path src/main/java.
     *
     * @return a set of all directories in the project package.
     */
    public static Set<String> getAllDirectoriesInProject() {
        return getAllDirectoriesInPackage(PROJECT_PACKAGE);
    }
    public static Set<String> getAllDirectoriesInJecsCore() {
        return getAllDirectoriesInLibrary("jecs-core");
    }

    public static Set<String> getAllDirectoriesInLibrary(String packagePath) {
        Path cwd = null;
        try {
            cwd = Paths.get(jecs.core.Game.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        Path packageRoot = cwd.resolve(packagePath);

        if (!Files.exists(packageRoot) || !Files.isDirectory(packageRoot)) {
            return Set.of();
        }

        try (var fileWalk = Files.walk(packageRoot)) {
            return fileWalk
                    .filter(Files::isDirectory)
                    .map(packageRoot::relativize)
                    .map(Path::toString)
                    .filter(path -> !path.isEmpty())
                    .map(path -> path.replace(File.separator, "."))
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            return Set.of();
        }
    }

    /**
     * Provides all directories in the given package path.
     *
     * @param packagePath the path to the package.
     * @return a set of all directories in the given package path.
     */
    public static Set<String> getAllDirectoriesInPackage(String packagePath) {
        Path cwd = Paths.get(System.getProperty("user.dir"));
        Path packageRoot = cwd.resolve(packagePath);

        if (!Files.exists(packageRoot) || !Files.isDirectory(packageRoot)) {
            return Set.of();
        }

        try (var fileWalk = Files.walk(packageRoot)) {
            return fileWalk
                    .filter(Files::isDirectory)
                    .map(packageRoot::relativize)
                    .map(Path::toString)
                    .filter(path -> !path.isEmpty())
                    .map(path -> path.replace(File.separator, "/"))
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            return Set.of();
        }
    }

    /**
     * This is a magic function from stackoverflow that takes all files with .class extension in a package and returns a
     * list of those classes
     */
    @SuppressWarnings("java:S3776")
    static List<Class<?>> getClassesInPackage(String packageName) {
        String path = packageName.replace(".", File.separator);
        List<Class<?>> classes = new ArrayList<>();
        final String classExtension = ".class";

        String name;
        for (String classpathEntry : FILTERED_CLASS_PATH_ENTRIES) {
            if (classpathEntry.endsWith(".jar")) {
                File jar = new File(classpathEntry);
                try (JarInputStream is = new JarInputStream(new FileInputStream(jar))) {
                    JarEntry entry;
                    while ((entry = is.getNextJarEntry()) != null) {
                        name = entry.getName();
                        if (name.contains(path) && name.endsWith(classExtension)) {
                            String classPath = name.substring(0, entry.getName().length() - 6);
                            classPath = classPath.replaceAll("[|/]", ".");
                            classes.add(Class.forName(classPath));
                        }

                    }
                } catch (Exception ex) {
                    // Silence is gold
                }
            } else {
                try {
                    File base = new File(classpathEntry + File.separatorChar + path);
                    for (File file : Objects.requireNonNull(base.listFiles())) {
                        name = file.getName();
                        if (name.endsWith(classExtension)) {
                            name = name.substring(0, name.length() - 6);
                            classes.add(Class.forName(packageName + "." + name));
                        }
                    }
                } catch (Exception ex) {
                    // Silence is gold
                }
            }
        }

        return classes;
    }

    /**
     * Returns a collection of all classes in the given packages.
     *
     * @param packagesName collection of all packages to scan
     * @return collection of all classes in all given packages
     */
    public static Collection<Class<?>> getClassesInPackages(Collection<String> packagesName) {
        return packagesName.stream().map(PathUtils::getClassesInPackage).flatMap(Collection::stream).collect(Collectors.toSet()).stream().toList();
    }
}
