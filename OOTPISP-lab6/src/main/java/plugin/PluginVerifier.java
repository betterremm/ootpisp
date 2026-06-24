package plugin;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.Optional;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Validates plugin integrity (HMAC) and activation time for signed JARs.
 * Unsigned plugins are accepted for local development.
 */
public class PluginVerifier {

    /** Shared secret for HMAC; in production store outside the repository. */
    public static final String HMAC_SECRET = "OOTPISP-lab4-plugin-secret";

    /**
     * Verifies signature when PLUGIN.SIG exists; otherwise skips verification.
     */
    public void verify(Path jarPath) throws IOException {
        Optional<PluginSignature> signature = PluginLoader.readSignature(jarPath);
        if (signature.isEmpty()) {
            return;
        }
        PluginSignature sig = signature.get();
        long now = Instant.now().toEpochMilli();
        if (now < sig.getActivationTimeMillis()) {
            throw new SecurityException("Plugin not yet active: " + sig.getPluginId());
        }
        String expected = computeHmac(jarPath);
        if (!expected.equalsIgnoreCase(sig.getHmacHex())) {
            throw new SecurityException("Plugin integrity check failed: " + sig.getPluginId());
        }
    }

    /** Computes HMAC-SHA256 over all JAR entry bytes except PLUGIN.SIG. */
    public static String computeHmac(Path jarPath) throws IOException {
        MessageDigest digest = sha256Digest();
        try (JarFile jar = new JarFile(jarPath.toFile())) {
            jar.stream()
                    .filter(e -> !e.isDirectory())
                    .filter(e -> !"PLUGIN.SIG".equals(e.getName()))
                    .sorted(Comparator.comparing(JarEntry::getName))
                    .forEach(entry -> updateDigest(jar, entry, digest));
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(HMAC_SECRET.getBytes(), "HmacSHA256"));
            mac.update(digest.digest());
            return HexFormat.of().formatHex(mac.doFinal());
        } catch (Exception e) {
            throw new IOException("HMAC computation failed", e);
        }
    }

    private static MessageDigest sha256Digest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static void updateDigest(JarFile jar, JarEntry entry, MessageDigest digest) {
        try (InputStream in = jar.getInputStream(entry)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
