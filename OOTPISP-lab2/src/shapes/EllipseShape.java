package shapes;

import render.ShapeRenderer;

import java.awt.Graphics;

public class EllipseShape extends Shape {
    protected int width, height;

    public void accept(ShapeRenderer renderer, Graphics g) {
        renderer.draw(this, g);
    }

    public EllipseShape(int x, int y, int w, int h) {
        super(x, y);
        width = w;
        height = h;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    //    @Override
//    public void draw(Graphics g) {
//        g.drawOval(x, y, width, height);
//    }
}