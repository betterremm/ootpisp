package model;

import org.bson.Document;

public class Car extends LandTransport {

    private int seats;

    public Car() {}

    public Car(String n, int s, int seats) {
        super(n, s);
        this.seats = seats;
    }

    public Document toBson() {
        return new Document("type", getType())
                .append("name", name)
                .append("speed", speed)
                .append("seats", seats);
    }

    public void fromBson(Document d) {
        name = d.getString("name");
        speed = d.getInteger("speed");
        seats = d.getInteger("seats");
    }

    public String getType() { return "Car"; }

    public String toString() {
        return super.toString() + " | seats=" + seats;
    }
}