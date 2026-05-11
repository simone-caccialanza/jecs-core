package jecs.core.registry;

import jecs.core.ComponentBase;
import jecs.core.annotation.JecsComponent;
import jecs.core.config.JecsInitializationException;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Collection;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;

/**
 * Scans the classpath for {@link JecsComponent} types in a package.
 */
final class ComponentClassScanner {

    private ComponentClassScanner() {
    }

    @SuppressWarnings("unchecked")
    static Collection<Class<? extends ComponentBase>> scanPackage(String packageName) {
        String packagePath = packageName.replace('.', '/');
        ClassLoader classLoader = ComponentClassScanner.class.getClassLoader();
        Set<Class<? extends ComponentBase>> discovered = new LinkedHashSet<>();

        try {
            Enumeration<URL> resources = classLoader.getResources(packagePath);
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                if ("file".equals(resource.getProtocol())) {
                    discoverFromDirectory(packageName, new File(resource.toURI()), discovered, classLoader);
                } else if ("jar".equals(resource.getProtocol())) {
                    discoverFromJar(packagePath, resource, discovered, classLoader);
                }
            }
        } catch (Exception exception) {
            throw new JecsInitializationException("Failed to scan package " + packageName, exception);
        }

        return List.copyOf(discovered);
    }

    @SuppressWarnings("unchecked")
    private static void discoverFromDirectory(
            String packageName,
            File directory,
            Set<Class<? extends ComponentBase>> discovered,
            ClassLoader classLoader
    ) throws ClassNotFoundException {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                discoverFromDirectory(packageName + "." + file.getName(), file, discovered, classLoader);
                continue;
            }
            if (!file.getName().endsWith(".class") || file.getName().contains("$")) {
                continue;
            }
            String className = packageName + '.' + file.getName().substring(0, file.getName().length() - 6);
            registerIfComponent(className, discovered, classLoader);
        }
    }

    @SuppressWarnings("unchecked")
    private static void discoverFromJar(
            String packagePath,
            URL resource,
            Set<Class<? extends ComponentBase>> discovered,
            ClassLoader classLoader
    ) throws IOException, ClassNotFoundException {
        String jarPath = resource.getPath();
        int separator = jarPath.indexOf('!');
        if (separator < 0) {
            return;
        }

        String jarFilePath = jarPath.substring(jarPath.indexOf(':') + 1, separator);
        if (jarFilePath.startsWith("//")) {
            jarFilePath = jarFilePath.substring(2);
        }

        try (JarInputStream jarInputStream = new JarInputStream(new File(jarFilePath).toURI().toURL().openStream())) {
            JarEntry entry;
            while ((entry = jarInputStream.getNextJarEntry()) != null) {
                String entryName = entry.getName();
                if (!entryName.startsWith(packagePath) || !entryName.endsWith(".class") || entryName.contains("$")) {
                    continue;
                }
                String className = entryName.substring(0, entryName.length() - 6).replace('/', '.');
                registerIfComponent(className, discovered, classLoader);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerIfComponent(
            String className,
            Set<Class<? extends ComponentBase>> discovered,
            ClassLoader classLoader
    ) throws ClassNotFoundException {
        Class<?> loaded = Class.forName(className, false, classLoader);
        if (!ComponentBase.class.isAssignableFrom(loaded) || !loaded.isAnnotationPresent(JecsComponent.class)) {
            return;
        }
        discovered.add((Class<? extends ComponentBase>) loaded);
    }
}
