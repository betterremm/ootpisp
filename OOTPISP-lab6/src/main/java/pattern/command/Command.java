package pattern.command;

/**
 * Command pattern (Lab 6): encapsulates an action with optional undo.
 */
public interface Command {

    void execute();

    void undo();

    String description();
}
