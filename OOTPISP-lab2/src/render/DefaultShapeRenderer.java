package render;

import java.awt.*;

import shapes.*;
import shapes3d.*;

public class DefaultShapeRenderer implements ShapeRenderer {

    @Override
    public void draw(Cube3D cube, Graphics g) {
        Point[] p = project(cube.getPoints());

        drawSquare(g, p, 0,1,2,3);

        drawSquare(g, p, 4,5,6,7);

        for (int i = 0; i < 4; i++) {
            g.drawLine(p[i].x, p[i].y, p[i+4].x, p[i+4].y);
        }
    }

    @Override
    public void draw(Sphere3D s, Graphics g) {
        Point p = Projection.project(s.getCenter());
        int r = s.getRadius();

        g.drawOval(p.x, p.y, r, r);
    }

    @Override
    public void draw(Tetrahedron3D t, Graphics g) {
        Point[] p = project(t.getPoints());

        for (int i = 0; i < 4; i++) {
            for (int j = i + 1; j < 4; j++) {
                g.drawLine(p[i].x, p[i].y, p[j].x, p[j].y);
            }
        }
    }

    private Point[] project(Point3D[] pts) {
        Point[] result = new Point[pts.length];
        for (int i = 0; i < pts.length; i++) {
            result[i] = Projection.project(pts[i]);
        }
        return result;
    }

    private void drawSquare(Graphics g, Point[] p, int a, int b, int c, int d) {
        g.drawLine(p[a].x, p[a].y, p[b].x, p[b].y);
        g.drawLine(p[b].x, p[b].y, p[c].x, p[c].y);
        g.drawLine(p[c].x, p[c].y, p[d].x, p[d].y);
        g.drawLine(p[d].x, p[d].y, p[a].x, p[a].y);
    }

    @Override
    public void draw(Line line, Graphics g) {
        g.drawLine(line.getX(), line.getY(), line.getX2(), line.getY2());
    }

    @Override
    public void draw(RectangleShape rect, Graphics g) {
        g.drawRect(rect.getX(), rect.getY(), rect.getWidth(), rect.getHeight());
    }

    @Override
    public void draw(EllipseShape e, Graphics g) {
        g.drawOval(e.getX(), e.getY(), e.getWidth(), e.getHeight());
    }

    @Override
    public void draw(Triangle t, Graphics g) {
        int[] xs = {t.getX(), t.getX2(), t.getX3()};
        int[] ys = {t.getY(), t.getY2(), t.getY3()};
        g.drawPolygon(xs, ys, 3);
    }
}