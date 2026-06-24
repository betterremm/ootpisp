package shapes3d;

import java.awt.Graphics;
import render.ShapeRenderer;
import shapes.Drawable;

public abstract class Shape3D implements Drawable {
    public abstract void accept(ShapeRenderer renderer, Graphics g);
}