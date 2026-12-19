package io.myjava.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;

/**
 * Pure Java Fat-JAR bundler packaging all MyJava runtime modules and i18n resources into one standalone JAR.
 */
public final class FatJarPackager {
    private FatJarPackager() {}

    public static void buildFatJar(Path workspaceRoot, List<String> modules, String mainClass, Path outputJar) throws IOException {
        Files.createDirectories(outputJar.getParent());
        Manifest manifest = new Manifest();
        Attributes attrs = manifest.getMainAttributes();
        attrs.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        attrs.put(Attributes.Name.MAIN_CLASS, mainClass);

        Set<String> seen = new HashSet<>();
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(outputJar), manifest)) {
            for (String mod : modules) {
                Path classesDir = workspaceRoot.resolve(mod).resolve("target").resolve("classes");
                if (!Files.isDirectory(classesDir)) {
                    throw new IllegalStateException("Module not compiled: " + classesDir + " (run mvn compile first)");
                }
                try (Stream<Path> walk = Files.walk(classesDir)) {
                    for (Path p : walk.toList()) {
                        if (Files.isDirectory(p)) continue;
                        String rel = classesDir.relativize(p).toString().replace('\\', '/');
                        if (!seen.add(rel)) continue;
                        jos.putNextEntry(new JarEntry(rel));
                        Files.copy(p, jos);
                        jos.closeEntry();
                    }
                }
            }
        }
    }
}
