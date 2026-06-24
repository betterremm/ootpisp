package plugin;

import adapter.PeerAdapterLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

/**
 * Loads storage processor plugins from JARs (same folder as transport plugins).
 */
public class ProcessorPluginManager {

    private static final ProcessorPluginManager INSTANCE = new ProcessorPluginManager();

    private final List<StorageProcessor> processors = new ArrayList<>();
    private final Map<String, String> settings = new HashMap<>();

    private ProcessorPluginManager() {
        settings.put("checksum.algorithm", "SHA-256");
    }

    public static ProcessorPluginManager getInstance() {
        return INSTANCE;
    }

    /**
     * Discovers {@link StorageProcessorPlugin} services inside each JAR in the directory.
     */
    public void loadFromDirectory(Path pluginsDir) throws IOException {
        processors.clear();
        if (!Files.isDirectory(pluginsDir)) {
            return;
        }
        try (Stream<Path> paths = Files.list(pluginsDir)) {
            paths.filter(p -> p.toString().endsWith(".jar")).forEach(this::loadJarSafe);
        }
    }

    public void loadJar(Path jarPath) throws IOException {
        loadJarInternal(jarPath);
    }

    private void loadJarSafe(Path jarPath) {
        try {
            loadJarInternal(jarPath);
        } catch (Exception ex) {
            System.err.println("Processor plugin error " + jarPath + ": " + ex.getMessage());
        }
    }

    private void loadJarInternal(Path jarPath) throws IOException {
        java.net.URL[] urls = {jarPath.toUri().toURL()};
        try (java.net.URLClassLoader cl = new java.net.URLClassLoader(urls, getClass().getClassLoader())) {
            ServiceLoader<StorageProcessorPlugin> loader =
                    ServiceLoader.load(StorageProcessorPlugin.class, cl);
            for (StorageProcessorPlugin plugin : loader) {
                processors.add(plugin.createProcessor(settings));
                System.out.println("Loaded storage plugin: " + plugin.getPluginName());
            }
        }
        processors.addAll(PeerAdapterLoader.loadAdaptersFromJar(jarPath));
    }

    public List<StorageProcessor> getProcessors() {
        return List.copyOf(processors);
    }

    public Map<String, String> getSettings() {
        return settings;
    }

    public void putSetting(String key, String value) {
        settings.put(key, value);
    }
}
