import javax.swing.JFrame;

import shapes.*;
import manager.ShapeList;
import ui.DrawPanel;

public class Main {
    public static void main(String[] args) {
        ShapeList list = new ShapeList();

        list.addShape(new Line(10, 10, 100, 100));
        list.addShape(new RectangleShape(120, 50, 80, 40));
        list.addShape(new Square(220, 50, 50));
        list.addShape(new EllipseShape(50, 150, 100, 60));
        list.addShape(new Circle(200, 150, 60));
        list.addShape(new Triangle(300, 200, 350, 100, 400, 200));

        JFrame frame = new JFrame("Shapes");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(new DrawPanel(list));
        frame.setVisible(true);
    }
}