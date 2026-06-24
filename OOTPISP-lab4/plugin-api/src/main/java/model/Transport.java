package model;

import org.bson.Document;

/**
 * Base entity for all transport types in the application hierarchy.
 */
public abstract class Transport {

    protected String name;
    protected int speed;

    public Transport() {
    }

    public Transport(String name, int speed) {
        this.name = name;
        this.speed = speed;
    }

    /** Serializes transport state to a BSON document for persistence. */
    public abstract Document toBson();

    /** Restores transport state from a BSON document. */
    public abstract void fromBson(Document doc);

    /** Returns a stable type identifier used by the factory and plugins. */
    public abstract String getType();

    @Override
    public String toString() {
        return getType() + " | " + name + " | " + speed;
    }
}
