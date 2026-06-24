package shapes3d;

import java.awt.Graphics;
import render.*;

public class Cube3D extends Shape3D {

    private Point3D[] points;

    public Cube3D(int x, int y, int z, int size) {

        points = new Point3D[] {
                new Point3D(x, y, z),
                new Point3D(x + size, y, z),
                new Point3D(x + size, y + size, z),
                new Point3D(x, y + size, z),

                new Point3D(x, y, z + size),
                new Point3D(x + size, y, z + size),
                new Point3D(x + size, y + size, z + size),
                new Point3D(x, y + size, z + size)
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