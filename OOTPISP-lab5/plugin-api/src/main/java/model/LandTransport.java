package model;

/** Intermediate node for ground-based transport types. */
public abstract class LandTransport extends Transport {

    public LandTransport() {
    }

    public LandTransport(String name, int speed) {
        super(name, speed);
    }
}
