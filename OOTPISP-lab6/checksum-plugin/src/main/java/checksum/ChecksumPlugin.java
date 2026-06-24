package checksum;

import plugin.StorageProcessor;
import plugin.StorageProcessorPlugin;

import java.util.Map;

/** Plugin entry that exposes checksum storage processing. */
public class ChecksumPlugin implements StorageProcessorPlugin {

    @Override
    public String getPluginName() {
        return "Checksum Storage Plugin";
    }

    @Override
    public StorageProcessor createProcessor(Map<String, String> settings) {
        return new ChecksumProcessor(settings);
    }
}
