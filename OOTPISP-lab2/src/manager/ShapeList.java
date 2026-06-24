package manager;

import shapes.Drawable;
import shapes.Shape;
import java.util.Iterator;


public class ShapeList implements Iterable<Drawable> {

    private Drawable[] shapes;
    private int count;

    public ShapeList() {
        shapes = new Drawable[4];
        count = 0;
    }


    private void resize() {
        Drawable[] newArr = new Drawable[shapes.length * 2];

        // Copy ONLY existing elements
        for (int i = 0; i < count; i++) {
            newArr[i] = shapes[i];
        }

        shapes = newArr;
    }


    public void addShape(Drawable s) {
        if (count == shapes.length) {
            resize();
        }
        shapes[count++] = s;
    }


    public Drawable get(int index) {
        if (index < 0 || index >= count) {
            throw new IndexOutOfBoundsException();
        }
        return shapes[index];
    }


    public void removeLast() {
        if (count > 0) {
            shapes[count - 1] = null;
            count--;
        }
    }


    public int getSize() {
        return count;
    }


    @Override
    public Iterator<Drawable> iterator() {
        return new Iterator<>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < count;
            }

            @Override
            public Drawable next() {
                return shapes[index++];
            }
        };
    }
}