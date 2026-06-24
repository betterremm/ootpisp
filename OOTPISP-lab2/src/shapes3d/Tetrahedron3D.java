package shapes3d;

import java.awt.Graphics;
import render.*;

public class Tetrahedron3D extends Shape3D {

    private Point3D[] points;

    public Tetrahedron3D(int x, int y, int size) {

        points = new Point3D[] {
                new Point3D(x, y, 0),
                new Point3D(x + size, y, 0),
                new Point3D(x + size / 2, y - size, 0),
                new Point3D(x + size / 2, y - size / 2, size)
        };
    }

    public Point3D[] getPoints() {
        return points;
    }

    @Override
    public void accept(ShapeRenderer renderer, Graphics g) {
        renderer.draw(this, g);
    }
}