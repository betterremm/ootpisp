package storage;

import plugin.StorageProcessor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Applies enabled storage processors in registration order (Chain of Responsibility style).
 */
public class ProcessorPipeline {

    private final List<StorageProcessor> processors = new ArrayList<>();

    public void setProcessors(List<StorageProcessor> list) {
        processors.clear();
        processors.addAll(list);
        processors.sort(Comparator.comparing(StorageProcessor::getId));
    }

    public List<StorageProcessor> getProcessors() {
        return List.copyOf(processors);
    }

    /** Runs all enabled processors on data before persisting to disk. */
    public byte[] runBeforeSave(byte[] raw) throws Exception {
        byte[] current = raw;
        for (StorageProcessor processor : processors) {
            if (processor.isEnabled()) {
                current = processor.beforeSave(current);
            }
        }
        return current;
    }

    /** Reverses processor chain after reading bytes from disk. */
    public byte[] runAfterLoad(byte[] fileBytes) throws Exception {
        byte[] current = fileBytes;
        List<StorageProcessor> enabled = processors.stream()
                .filter(StorageProcessor::isEnabled)
                .toList();
        for (int i = enabled.size() - 1; i >= 0; i--) {
            current = enabled.get(i).afterLoad(current);
        }
        return current;
    }
}
