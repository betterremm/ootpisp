package factory;

import model.Transport;
import org.bson.Document;

import java.util.*;

public class TransportFactory {

    public interface Creator {
        Transport create();
    }

    public interface InputCreator {
        Transport create(java.util.Scanner sc);
    }

    private static final Map<String, Creator> registry = new HashMap<>();
    private static final Map<Integer, InputCreator> inputRegistry = new HashMap<>();
    private static final Map<Integer, String> names = new HashMap<>();

    public static void register(String name, int id, Creator c, InputCreator ic) {
        registry.put(name, c);
        inputRegistry.put(id, ic);
        names.put(id, name);
    }

    public static Transport create(Document d) {
        Transport t = registry.get(d.getString("type")).create();
        t.fromBson(d);
        return t;
    }

    public static Set<Integer> getIds() {
        return names.keySet();
    }

    public static String getName(int id) {
        return names.get(id);
    }
}