package shapes;

import render.ShapeRenderer;

import java.awt.Graphics;

public class RectangleShape extends Shape {
    protected int width, height;

    public RectangleShape(int x, int y, int w, int h) {
        super(x, y);
        width = w;
        height = h;
    }

    @Override
    public void accept(ShapeRenderer renderer, Graphics g) {
        renderer.draw(this, g);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

//    @Override
//    public void draw(Graphics g) {
//        g.drawRect(x, y, width, height);
//    }
}