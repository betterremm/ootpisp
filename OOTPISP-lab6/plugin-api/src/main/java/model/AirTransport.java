package model;

/** Intermediate node for air-based transport types. */
public abstract class AirTransport extends Transport {

    public AirTransport() {
    }

    public AirTransport(String name, int speed) {
        super(name, speed);
    }
}
