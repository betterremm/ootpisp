package manager;

import shapes.Shape;
import java.awt.Graphics;

public class ShapeList {
    private Shape[] shapes;
    private int count;

    public ShapeList() {
        shapes = new Shape[4];
        count = 0;
    }

    private void resize() {
        Shape[] newArr = new Shape[shapes.length * 2];

        for (int i = 0; i < shapes.length; i++) {
            newArr[i] = shapes[i];
        }

        shapes = newArr;
    }

    public void addShape(Shape s) {
        if (count == shapes.length) {
            resize();
        }
        shapes[count] = s;
        count++;
    }

    public void drawAll(Graphics g) {
        for (int i = 0; i < count; i++) {
            shapes[i].draw(g);
        }
    }
}