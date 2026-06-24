package shapes3d;

import java.awt.Point;

public class Projection {

    private static final double DISTANCE = 300;

    /**
     * Perspective projection from 3D to 2D
     */
    public static Point project(Point3D p) {
        double factor = DISTANCE / (DISTANCE + p.z);

        int x = (int)(p.x * factor);
        int y = (int)(p.y * factor);

        return new Point(x, y);
    }
}