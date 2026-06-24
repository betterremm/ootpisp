package model;

import org.bson.Document;

public class Ship extends WaterTransport {

    private int tonnage;

    public Ship() {}

    public Ship(String n, int s, int t) {
        super(n, s);
        tonnage = t;
    }

    public Document toBson() {
        return new Document("type", getType())
                .append("name", name)
                .append("speed", speed)
                .append("tonnage", tonnage);
    }

    public void fromBson(Document d) {
        name = d.getString("name");
        speed = d.getInteger("speed");
        tonnage = d.getInteger("tonnage");
    }

    public String getType() { return "Ship"; }

    public String toString() {
        return super.toString() + " | tonnage=" + tonnage;
    }
}