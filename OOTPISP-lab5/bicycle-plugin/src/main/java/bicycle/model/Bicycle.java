package bicycle.model;

import model.LandTransport;
import org.bson.Document;

/**
 * Plugin-provided land transport: extends the shared hierarchy without modifying core sources.
 */
public class Bicycle extends LandTransport {

    private int gears;

    public Bicycle() {
    }

    public Bicycle(String name, int speed, int gears) {
        super(name, speed);
        this.gears = gears;
    }

    @Override
    public Document toBson() {
        return new Document("type", getType())
                .append("name", name)
                .append("speed", speed)
                .append("gears", gears);
    }

    @Override
    public void fromBson(Document document) {
        name = document.getString("name");
        speed = document.getInteger("speed");
        gears = document.getInteger("gears");
    }

    @Override
    public String getType() {
        return "Bicycle";
    }

    @Override
    public String toString() {
        return super.toString() + " | gears=" + gears;
    }
}
