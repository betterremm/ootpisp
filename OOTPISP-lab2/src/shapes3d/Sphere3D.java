package shapes3d;

import java.awt.Graphics;
import render.*;

public class Sphere3D extends Shape3D {

    private Point3D center;
    private int radius;

    public Sphere3D(int x, int y, int r) {
        center = new Point3D(x, y, 0);
        radius = r;
    }

    public Point3D getCenter() { return center; }
    public int getRadius() { return radius; }

    @Override
    public void accept(ShapeRenderer renderer, Graphics g) {
        renderer.draw(this, g);
    }
}