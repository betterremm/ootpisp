package adapter;

import peer.PeerFileGuard;
import plugin.StorageProcessor;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

/**
 * Discovers foreign {@link PeerFileGuard} services in plugin JARs and wraps them with {@link PeerFileGuardAdapter}.
 */
public class PeerAdapterLoader {

    private PeerAdapterLoader() {
    }

    /**
     * Scans one JAR for peer.PeerFileGuard and returns adapter instances.
     */
    public static List<StorageProcessor> loadAdaptersFromJar(Path jarPath) throws IOException {
        List<StorageProcessor> result = new ArrayList<>();
        URL[] urls = {jarPath.toUri().toURL()};
        ClassLoader parent = PeerFileGuard.class.getClassLoader();
        try (URLClassLoader cl = new URLClassLoader(urls, parent)) {
            ServiceLoader<PeerFileGuard> loader = ServiceLoader.load(PeerFileGuard.class, cl);
            for (PeerFileGuard guard : loader) {
                result.add(new PeerFileGuardAdapter(guard));
                System.out.println("Adapter registered for: " + guard.getClass().getName());
            }
        }
        return result;
    }
}
