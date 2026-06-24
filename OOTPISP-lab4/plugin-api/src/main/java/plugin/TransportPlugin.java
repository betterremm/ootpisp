package plugin;

/**
 * Contract for dynamic modules that extend the transport hierarchy.
 * Implementations are discovered via Java ServiceLoader inside plugin JARs.
 */
public interface TransportPlugin {

    /** Human-readable plugin name shown in the UI. */
    String getPluginName();

    /** Registers new transport types with {@link factory.TransportFactory}. */
    void registerTypes();

    /** Label for the extra numeric field in the add-transport form. */
    String getExtraFieldLabel();

    /**
     * Creates a transport instance for the UI.
     *
     * @param typeName selected type from the combo box
     * @param name     vehicle name
     * @param speed    speed value
     * @param extra    type-specific attribute (seats, gears, tonnage, etc.)
     */
    model.Transport create(String typeName, String name, int speed, int extra);

    /** Returns transport type names owned by this plugin. */
    java.util.List<String> getProvidedTypes();
}
