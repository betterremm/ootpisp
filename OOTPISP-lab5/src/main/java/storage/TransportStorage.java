package storage;

import factory.TransportFactory;
import model.Transport;
import org.bson.Document;
import plugin.ProcessorPluginManager;
import plugin.StorageProcessor;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists transports with an optional chain of storage processor plugins (Lab 5).
 */
public class TransportStorage {

    private final List<Transport> list = new ArrayList<>();
    private final ProcessorPipeline pipeline = new ProcessorPipeline();

    public TransportStorage() {
        refreshPipeline();
    }

    /** Rebuilds processor chain from currently loaded plugins. */
    public void refreshPipeline() {
        pipeline.setProcessors(ProcessorPluginManager.getInstance().getProcessors());
    }

    public List<Transport> getList() {
        return list;
    }

    public void add(Transport transport) {
        list.add(transport);
    }

    public void remove(int index) {
        list.remove(index);
    }

    public List<StorageProcessor> getProcessors() {
        return pipeline.getProcessors();
    }

    /**
     * Serializes the list, runs enabled processors (checksum, etc.), writes to file.
     */
    public void save(String fileName) throws Exception {
        List<Document> documents = new ArrayList<>();
        for (Transport transport : list) {
            documents.add(transport.toBson());
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(documents);
        }
        byte[] processed = pipeline.runBeforeSave(buffer.toByteArray());
        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            fos.write(processed);
        }
    }

    /**
     * Reads file, reverses processors, deserializes transports via factory.
     */
    @SuppressWarnings("unchecked")
    public void load(String fileName) throws Exception {
        byte[] fileBytes = new FileInputStream(fileName).readAllBytes();
        byte[] raw = pipeline.runAfterLoad(fileBytes);
        ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(raw));
        List<Document> documents = (List<Document>) in.readObject();
        in.close();
        list.clear();
        for (Document document : documents) {
            list.add(TransportFactory.create(document));
        }
    }
}
