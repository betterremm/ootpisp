package storage;

import factory.TransportFactory;
import model.Transport;
import org.bson.Document;

import java.io.*;
import java.util.*;

public class TransportStorage {

    private List<Transport> list = new ArrayList<>();

    public List<Transport> getList() {
        return list;
    }

    public void add(Transport t) {
        list.add(t);
    }

    public void remove(int i) {
        list.remove(i);
    }

    public void save(String f) throws Exception {
        List<Document> docs = new ArrayList<>();
        for (Transport t : list) docs.add(t.toBson());
        ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(f));
        o.writeObject(docs);
        o.close();
    }

    public void load(String f) throws Exception {
        ObjectInputStream i = new ObjectInputStream(new FileInputStream(f));
        List<Document> docs = (List<Document>) i.readObject();
        i.close();
        list.clear();
        for (Document d : docs) list.add(TransportFactory.create(d));
    }
}