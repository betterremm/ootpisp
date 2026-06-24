package checksum;

import plugin.StorageProcessor;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;

/**
 * Prepends a checksum header to serialized data before save; validates on load.
 */
public class ChecksumProcessor implements StorageProcessor {

    private static final String PREFIX = "CHK1:";
    private final String algorithm;
    private boolean enabled = true;

    public ChecksumProcessor(Map<String, String> settings) {
        this.algorithm = settings.getOrDefault("checksum.algorithm", "SHA-256");
    }

    @Override
    public String getId() {
        return "checksum";
    }

    @Override
    public String getDisplayName() {
        return "Checksum (" + algorithm + ")";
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
    public byte[] beforeSave(byte[] raw) throws Exception {
        String hex = digestHex(raw);
        String header = PREFIX + algorithm + ":" + hex + "\n";
        byte[] headerBytes = header.getBytes();
        byte[] result = new byte[headerBytes.length + raw.length];
        System.arraycopy(headerBytes, 0, result, 0, headerBytes.length);
        System.arraycopy(raw, 0, result, headerBytes.length, raw.length);
        return result;
    }

    @Override
    public byte[] afterLoad(byte[] fileBytes) throws Exception {
        String text = new String(fileBytes);
        if (!text.startsWith(PREFIX)) {
            return fileBytes;
        }
        int newline = text.indexOf('\n');
        if (newline < 0) {
            throw new IOException("Invalid checksum file format");
        }
        String header = text.substring(PREFIX.length(), newline);
        String[] parts = header.split(":", 2);
        String algo = parts[0];
        String expectedHex = parts[1];
        byte[] payload = new byte[fileBytes.length - (newline + 1)];
        System.arraycopy(fileBytes, newline + 1, payload, 0, payload.length);
        String actual = digestHexWithAlgorithm(payload, algo);
        if (!actual.equalsIgnoreCase(expectedHex)) {
            throw new SecurityException("Checksum mismatch: data corrupted");
        }
        return payload;
    }

    private String digestHex(byte[] data) throws Exception {
        return digestHexWithAlgorithm(data, algorithm);
    }

    private static String digestHexWithAlgorithm(byte[] data, String algo) throws Exception {
        MessageDigest digest = MessageDigest.getInstance(algo);
        return HexFormat.of().formatHex(digest.digest(data)).toUpperCase(Locale.ROOT);
    }
}
