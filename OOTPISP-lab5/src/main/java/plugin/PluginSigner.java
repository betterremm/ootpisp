package plugin;

import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.Properties;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.stream.Stream;

/**
 * Utility that signs plugin JARs by embedding PLUGIN.SIG with activation time and HMAC.
 * Run from Gradle: {@code ./gradlew signBicyclePlugin}.
 */
public class PluginSigner {

    /**
     * Adds PLUGIN.SIG to a copy of the source JAR.
     *
     * @param sourceJar   unsigned plugin JAR
     * @param targetJar   output signed JAR
     * @param pluginId    identifier stored in the signature
     * @param activateAt  earliest moment the plugin may load (epoch millis)
     */
    public static void sign(Path sourceJar, Path targetJar, String pluginId, long activateAt)
            throws IOException {
        String hmac = PluginVerifier.computeHmac(sourceJar);
        Properties props = new Properties();
        props.setProperty("pluginId", pluginId);
        props.setProperty("activationTime", String.valueOf(activateAt));
        props.setProperty("hmac", hmac);

        try (JarFile jar = new JarFile(sourceJar.toFile());
             JarOutputStream out = new JarOutputStream(new FileOutputStream(targetJar.toFile()))) {

            jar.stream().forEach(entry -> copyEntry(jar, entry, out));

            JarEntry sigEntry = new JarEntry("PLUGIN.SIG");
            out.putNextEntry(sigEntry);
            props.store(out, "Plugin signature");
            out.closeEntry();
        }
    }

    private static void copyEntry(JarFile jar, JarEntry entry, JarOutputStream out) {
        try {
            out.putNextEntry(new JarEntry(entry.getName()));
            if (!entry.isDirectory()) {
                try (InputStream in = jar.getInputStream(entry)) {
                    in.transferTo(out);
                }
            }
            out.closeEntry();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** CLI entry point for manual signing. */
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: PluginSigner <input.jar> <output.jar> [pluginId]");
            return;
        }
        Path in = Path.of(args[0]);
        Path out = Path.of(args[1]);
        String id = args.length > 2 ? args[2] : in.getFileName().toString();
        sign(in, out, id, Instant.now().toEpochMilli());
        System.out.println("Signed: " + out);
    }
}
