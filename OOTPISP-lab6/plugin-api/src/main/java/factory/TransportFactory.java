package factory;

import model.Transport;
import org.bson.Document;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * Central registry for creating transport instances by type name or numeric id.
 */
public class TransportFactory {

    /** Creates a new empty instance (fields filled later via fromBson). */
    public interface Creator {
        Transport create();
    }

    /** Creates an instance from console input. */
    public interface InputCreator {
        Transport create(Scanner scanner);
    }

    private static final Map<String, Creator> REGISTRY = new HashMap<>();
    private static final Map<Integer, InputCreator> INPUT_REGISTRY = new HashMap<>();
    private static final Map<Integer, String> NAMES = new HashMap<>();

    /**
     * Registers a transport type. Called from Main and from transport plugins.
     */
    public static void register(String name, int id, Creator creator, InputCreator inputCreator) {
        REGISTRY.put(name, creator);
        INPUT_REGISTRY.put(id, inputCreator);
        NAMES.put(id, name);
    }

    /** Builds a transport object from a persisted BSON document. */
    public static Transport create(Document document) {
        String type = document.getString("type");
        Creator creator = REGISTRY.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Unknown transport type: " + type);
        }
        Transport transport = creator.create();
        transport.fromBson(document);
        return transport;
    }

    public static Set<Integer> getIds() {
        return Collections.unmodifiableSet(NAMES.keySet());
    }

    public static String getName(int id) {
        return NAMES.get(id);
    }

    /** Returns all registered type names (core + plugins). */
    public static Set<String> getTypeNames() {
        return Collections.unmodifiableSet(REGISTRY.keySet());
    }

    public static boolean isRegistered(String typeName) {
        return REGISTRY.containsKey(typeName);
    }
}
