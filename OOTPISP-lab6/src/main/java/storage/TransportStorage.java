package storage;

import factory.TransportFactory;
import model.Transport;
import org.bson.Document;
import pattern.observer.StorageSubject;
import plugin.ProcessorPluginManager;
import plugin.StorageProcessor;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists transports with processor plugins and notifies observers (Lab 5–6).
 */
public class TransportStorage extends StorageSubject {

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
        notifyListeners();
    }

    public void insert(int index, Transport transport) {
        list.add(index, transport);
        notifyListeners();
    }

    public void remove(int index) {
        list.remove(index);
        notifyListeners();
    }

    public List<StorageProcessor> getProcessors() {
        return pipeline.getProcessors();
    }

    /**
     * Serializes the list, runs enabled processors (checksum, peer adapter, etc.), writes to file.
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
        notifyListeners();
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
        notifyListeners();
    }
}
