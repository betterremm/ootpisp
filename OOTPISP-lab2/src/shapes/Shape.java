package shapes;

import render.ShapeRenderer;

import java.awt.Graphics;

public abstract class Shape implements Drawable {
    protected int x, y;

    public abstract void accept(ShapeRenderer renderer, Graphics g);

    public Shape(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }


    //    public abstract void draw(Graphics g);
}