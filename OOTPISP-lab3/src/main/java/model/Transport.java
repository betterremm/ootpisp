package model;

import org.bson.Document;

public abstract class Transport {

    protected String name;
    protected int speed;

    public Transport() {}

    public Transport(String name, int speed) {
        this.name = name;
        this.speed = speed;
    }

    public abstract Document toBson();
    public abstract void fromBson(Document doc);
    public abstract String getType();

    public String toString() {
        return getType() + " | " + name + " | " + speed;
    }
}