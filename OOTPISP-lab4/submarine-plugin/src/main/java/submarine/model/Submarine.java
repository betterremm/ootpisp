package submarine.model;

import model.WaterTransport;
import org.bson.Document;

/**
 * Plugin-provided water transport with maximum dive depth.
 */
public class Submarine extends WaterTransport {

    private int maxDepth;

    public Submarine() {
    }

    public Submarine(String name, int speed, int maxDepth) {
        super(name, speed);
        this.maxDepth = maxDepth;
    }

    @Override
    public Document toBson() {
        return new Document("type", getType())
                .append("name", name)
                .append("speed", speed)
                .append("maxDepth", maxDepth);
    }

    @Override
    public void fromBson(Document document) {
        name = document.getString("name");
        speed = document.getInteger("speed");
        maxDepth = document.getInteger("maxDepth");
    }

    @Override
    public String getType() {
        return "Submarine";
    }

    @Override
    public String toString() {
        return super.toString() + " | maxDepth=" + maxDepth;
    }
}
