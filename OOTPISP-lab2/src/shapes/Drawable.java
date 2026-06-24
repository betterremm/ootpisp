package shapes;

import java.awt.Graphics;
import render.ShapeRenderer;


public interface Drawable {
    void accept(ShapeRenderer renderer, Graphics g);
}