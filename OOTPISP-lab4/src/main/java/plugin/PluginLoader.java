package plugin;

import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Loads transport plugins from a directory or a single JAR path.
 * Uses URLClassLoader + ServiceLoader so the core application code stays unchanged.
 */
public class PluginLoader {

    private final PluginVerifier verifier = new PluginVerifier();
    private final List<TransportPlugin> loadedPlugins = new ArrayList<>();

    /**
     * Scans {@code pluginsDir} for {@code *.jar} files and loads each valid plugin.
     */
    public List<TransportPlugin> loadFromDirectory(Path pluginsDir) throws IOException {
        loadedPlugins.clear();
        if (!Files.isDirectory(pluginsDir)) {
            Files.createDirectories(pluginsDir);
            return loadedPlugins;
        }
        try (Stream<Path> paths = Files.list(pluginsDir)) {
            paths.filter(p -> p.toString().endsWith(".jar")).forEach(this::loadJarSafe);
        }
        return List.copyOf(loadedPlugins);
    }

    /** Loads one plugin JAR (CLI argument or file-picker path). */
    public List<TransportPlugin> loadFromJar(Path jarPath) throws IOException {
        if (!Files.exists(jarPath)) {
            return List.of();
        }
        List<TransportPlugin> found = loadJarInternal(jarPath);
        loadedPlugins.addAll(found);
        return found;
    }

    private void loadJarSafe(Path jarPath) {
        try {
            loadedPlugins.addAll(loadJarInternal(jarPath));
        } catch (Exception ex) {
            System.err.println("Failed to load plugin " + jarPath + ": " + ex.getMessage());
        }
    }

    private List<TransportPlugin> loadJarInternal(Path jarPath) throws IOException {
        verifier.verify(jarPath);

        URL[] urls = {jarPath.toUri().toURL()};
        URLClassLoader classLoader = new URLClassLoader(urls, getClass().getClassLoader());

        ServiceLoader<TransportPlugin> serviceLoader =
                ServiceLoader.load(TransportPlugin.class, classLoader);

        List<TransportPlugin> found = new ArrayList<>();
        for (TransportPlugin plugin : serviceLoader) {
            plugin.registerTypes();
            found.add(plugin);
            System.out.println("Loaded transport plugin: " + plugin.getPluginName());
        }
        if (found.isEmpty()) {
            classLoader.close();
        }
        return found;
    }

    /** Reads PLUGIN.SIG entry from a JAR if present (used by signing tool). */
    public static Optional<PluginSignature> readSignature(Path jarPath) throws IOException {
        try (JarFile jar = new JarFile(jarPath.toFile())) {
            JarEntry entry = jar.getJarEntry("PLUGIN.SIG");
            if (entry == null) {
                return Optional.empty();
            }
            try (InputStream in = jar.getInputStream(entry)) {
                Properties props = new Properties();
                props.load(in);
                return Optional.of(new PluginSignature(
                        props.getProperty("pluginId", "unknown"),
                        Long.parseLong(props.getProperty("activationTime", "0")),
                        props.getProperty("hmac", "")
                ));
            }
        }
    }

    public List<TransportPlugin> getLoadedPlugins() {
        return List.copyOf(loadedPlugins);
    }
}
