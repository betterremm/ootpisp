package model;

import org.bson.Document;

public class Plane extends AirTransport {

    private int altitude;

    public Plane() {}

    public Plane(String n, int s, int a) {
        super(n, s);
        altitude = a;
    }

    public Document toBson() {
        return new Document("type", getType())
                .append("name", name)
                .append("speed", speed)
                .append("altitude", altitude);
    }

    public void fromBson(Document d) {
        name = d.getString("name");
        speed = d.getInteger("speed");
        altitude = d.getInteger("altitude");
    }

    public String getType() { return "Plane"; }

    public String toString() {
        return super.toString() + " | altitude=" + altitude;
    }
}