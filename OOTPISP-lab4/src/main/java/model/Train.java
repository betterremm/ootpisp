package model;

import org.bson.Document;

public class Train extends LandTransport {

    private int wagons;

    public Train() {}

    public Train(String n, int s, int w) {
        super(n, s);
        wagons = w;
    }

    public Document toBson() {
        return new Document("type", getType())
                .append("name", name)
                .append("speed", speed)
                .append("wagons", wagons);
    }

    public void fromBson(Document d) {
        name = d.getString("name");
        speed = d.getInteger("speed");
        wagons = d.getInteger("wagons");
    }

    public String getType() { return "Train"; }

    public String toString() {
        return super.toString() + " | wagons=" + wagons;
    }
}