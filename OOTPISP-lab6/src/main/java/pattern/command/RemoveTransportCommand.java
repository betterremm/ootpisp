package pattern.command;

import model.Transport;
import storage.TransportStorage;

/**
 * Command that removes a transport at an index and restores it on undo.
 */
public class RemoveTransportCommand implements Command {

    private final TransportStorage storage;
    private final int index;
    private Transport removed;

    public RemoveTransportCommand(TransportStorage storage, int index) {
        this.storage = storage;
        this.index = index;
    }

    @Override
    public void execute() {
        removed = storage.getList().get(index);
        storage.remove(index);
    }

    @Override
    public void undo() {
        if (removed != null) {
            storage.insert(index, removed);
        }
    }

    @Override
    public String description() {
        return "Remove at " + index;
    }
}
