package shapes;

import java.awt.Graphics;

public class EllipseShape extends Shape {
    protected int width, height;

    public EllipseShape(int x, int y, int w, int h) {
        super(x, y);
        width = w;
        height = h;
    }

    @Override
    public void draw(Graphics g) {
        g.drawOval(x, y, width, height);
    }
}