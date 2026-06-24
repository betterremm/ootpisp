package peer;

/**
 * Foreign API from a classmate's plugin (Lab 6).
 * Declared in plugin-api so the host app can load implementations from a JAR via Adapter.
 * Not the same as {@link plugin.StorageProcessor} — methods are named seal/unseal.
 */
public interface PeerFileGuard {

    /** Classmate names this "seal" instead of beforeSave. */
    byte[] seal(byte[] plainData);

    /** Classmate names this "unseal" instead of afterLoad. */
    byte[] unseal(byte[] sealedData);
}
