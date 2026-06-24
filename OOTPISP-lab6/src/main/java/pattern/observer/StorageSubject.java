package pattern.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Observable subject for transport storage (Observer pattern).
 */
public class StorageSubject {

    private final List<StorageListener> listeners = new ArrayList<>();

    public void addListener(StorageListener listener) {
        listeners.add(listener);
    }

    public void removeListener(StorageListener listener) {
        listeners.remove(listener);
    }

    /** Notifies all observers that data changed. */
    public void notifyListeners() {
        for (StorageListener listener : List.copyOf(listeners)) {
            listener.onStorageChanged();
        }
    }
}
