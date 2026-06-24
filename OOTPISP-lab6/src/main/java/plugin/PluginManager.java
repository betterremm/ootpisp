package plugin;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Singleton-style coordinator for all loaded transport plugins (Facade for the UI).
 */
public class PluginManager {

    private static final PluginManager INSTANCE = new PluginManager();

    private final PluginLoader loader = new PluginLoader();
    private final List<TransportPlugin> plugins = new ArrayList<>();

    private PluginManager() {
    }

    public static PluginManager getInstance() {
        return INSTANCE;
    }

    /** Loads every JAR from the default {@code plugins} folder next to the working directory. */
    public void loadDefaultDirectory() throws IOException {
        plugins.clear();
        plugins.addAll(loader.loadFromDirectory(Path.of("plugins")));
    }

    /** Loads an extra plugin selected by the user or passed on the command line. */
    public void loadJar(Path jarPath) throws IOException {
        plugins.addAll(loader.loadFromJar(jarPath));
    }

    public List<TransportPlugin> getPlugins() {
        return List.copyOf(plugins);
    }

    /**
     * Delegates instance creation to the plugin that owns the given type name.
     */
    public Optional<model.Transport> create(String typeName, String name, int speed, int extra) {
        for (TransportPlugin plugin : plugins) {
            if (plugin.getProvidedTypes().contains(typeName)) {
                return Optional.of(plugin.create(typeName, name, speed, extra));
            }
        }
        return Optional.empty();
    }

    /** Collects extra field labels from plugins (first match wins per type). */
    public String getExtraLabelFor(String typeName) {
        for (TransportPlugin plugin : plugins) {
            if (plugin.getProvidedTypes().contains(typeName)) {
                return plugin.getExtraFieldLabel();
            }
        }
        return "Extra";
    }
}
