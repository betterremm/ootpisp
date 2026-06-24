package pattern.command;

import model.Transport;
import storage.TransportStorage;

/**
 * Command that adds a transport and can undo the insertion.
 */
public class AddTransportCommand implements Command {

    private final TransportStorage storage;
    private final Transport transport;
    private int insertedIndex = -1;

    public AddTransportCommand(TransportStorage storage, Transport transport) {
        this.storage = storage;
        this.transport = transport;
    }

    @Override
    public void execute() {
        storage.add(transport);
        insertedIndex = storage.getList().size() - 1;
    }

    @Override
    public void undo() {
        if (insertedIndex >= 0) {
            storage.remove(insertedIndex);
            insertedIndex = -1;
        }
    }

    @Override
    public String description() {
        return "Add " + transport;
    }
}
