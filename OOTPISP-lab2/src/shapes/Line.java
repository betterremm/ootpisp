package shapes;

import render.ShapeRenderer;

import java.awt.Graphics;

public class Line extends Shape {
    private int x2, y2;

    public void accept(ShapeRenderer renderer, Graphics g) {
        renderer.draw(this, g);
    }

    public Line(int x1, int y1, int x2, int y2) {
        super(x1, y1);
        this.x2 = x2;
        this.y2 = y2;
    }

    public int getX2() {
        return x2;
    }

    public int getY2() {
        return y2;
    }

//    @Override
//    public void draw(Graphics g) {
//        g.drawLine(x, y, x2, y2);
//    }
}