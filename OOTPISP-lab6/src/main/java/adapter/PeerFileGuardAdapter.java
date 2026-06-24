package adapter;

import peer.PeerFileGuard;
import plugin.StorageProcessor;

/**
 * Adapter pattern (Lab 6): maps classmate's {@link PeerFileGuard} API to host {@link StorageProcessor}.
 */
public class PeerFileGuardAdapter implements StorageProcessor {

    private final PeerFileGuard delegate;
    private boolean enabled = false;

    public PeerFileGuardAdapter(PeerFileGuard delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getId() {
        return "peer-crc32-adapter";
    }

    @Override
    public String getDisplayName() {
        return "Classmate CRC32 (via Adapter)";
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public byte[] beforeSave(byte[] raw) {
        return delegate.seal(raw);
    }

    @Override
    public byte[] afterLoad(byte[] fileBytes) {
        return delegate.unseal(fileBytes);
    }
}
