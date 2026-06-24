package peer;

import java.io.IOException;
import java.util.zip.CRC32;

/**
 * Classmate's checksum implementation using CRC32 and a custom PEER: header.
 */
public class Crc32FileGuard implements PeerFileGuard {

    private static final String MAGIC = "PEER:CRC32:";

    @Override
    public byte[] seal(byte[] plainData) {
        CRC32 crc = new CRC32();
        crc.update(plainData);
        String header = MAGIC + crc.getValue() + "\n";
        byte[] head = header.getBytes();
        byte[] out = new byte[head.length + plainData.length];
        System.arraycopy(head, 0, out, 0, head.length);
        System.arraycopy(plainData, 0, out, head.length, plainData.length);
        return out;
    }

    @Override
    public byte[] unseal(byte[] sealedData) {
        String text = new String(sealedData);
        if (!text.startsWith(MAGIC)) {
            return sealedData;
        }
        int nl = text.indexOf('\n');
        if (nl < 0) {
            throw new IllegalArgumentException("Bad peer format");
        }
        long expected = Long.parseLong(text.substring(MAGIC.length(), nl));
        byte[] payload = new byte[sealedData.length - nl - 1];
        System.arraycopy(sealedData, nl + 1, payload, 0, payload.length);
        CRC32 crc = new CRC32();
        crc.update(payload);
        if (crc.getValue() != expected) {
            try {
                throw new IOException("Peer CRC32 mismatch");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return payload;
    }
}
