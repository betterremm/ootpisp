package plugin;

/**
 * Transforms serialized file bytes before writing to disk and after reading.
 * Used by Lab 5 functional plugins (e.g. checksum).
 */
public interface StorageProcessor {

    /** Unique id for settings persistence. */
    String getId();

    /** Name shown in the Settings menu. */
    String getDisplayName();

    boolean isEnabled();

    void setEnabled(boolean enabled);

    /**
     * Called after Java serialization of transport documents, before file write.
     *
     * @param raw serialized bytes from {@link storage.TransportStorage}
     * @return bytes actually written to the file (may include checksum header)
     */
    byte[] beforeSave(byte[] raw) throws Exception;

    /**
     * Called immediately after reading bytes from disk, before deserialization.
     *
     * @param fileBytes bytes read from the file
     * @return original serialized payload
     */
    byte[] afterLoad(byte[] fileBytes) throws Exception;
}
