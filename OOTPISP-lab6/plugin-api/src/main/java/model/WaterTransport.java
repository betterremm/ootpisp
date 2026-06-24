package model;

/** Intermediate node for water-based transport types. */
public abstract class WaterTransport extends Transport {

    public WaterTransport() {
    }

    public WaterTransport(String name, int speed) {
        super(name, speed);
    }
}
