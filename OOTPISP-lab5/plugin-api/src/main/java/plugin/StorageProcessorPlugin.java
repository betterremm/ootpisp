package plugin;

import java.util.Map;

/**
 * Factory entry point for storage processor plugins (ServiceLoader).
 */
public interface StorageProcessorPlugin {

    String getPluginName();

    /** Creates a processor instance; may read {@code settings} for configuration. */
    StorageProcessor createProcessor(Map<String, String> settings);
}
