import javax.swing.*;
import java.awt.*;
import manager.ShapeList;
import ui.DrawPanel;
import shapes.*;
import shapes3d.*;

public class Main {

    public static void main(String[] args) {

        ShapeList list = new ShapeList();
        DrawPanel drawPanel = new DrawPanel(list);

        JFrame frame = new JFrame("Graphic Editor");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());


        JPanel control = new JPanel();
        control.setLayout(new GridLayout(3, 1));


        String[] types = {
                "Line", "Rectangle", "Circle",
                "Cube3D", "Sphere3D", "Tetrahedron3D"
        };

        JComboBox<String> shapeBox = new JComboBox<>(types);


        JTextField x1 = new JTextField(5);
        JTextField y1 = new JTextField(5);
        JTextField x2 = new JTextField(5);
        JTextField y2 = new JTextField(5);
        JTextField size = new JTextField(5);

        JPanel inputs = new JPanel();
        inputs.add(new JLabel("x1")); inputs.add(x1);
        inputs.add(new JLabel("y1")); inputs.add(y1);
        inputs.add(new JLabel("x2")); inputs.add(x2);
        inputs.add(new JLabel("y2")); inputs.add(y2);
        inputs.add(new JLabel("size")); inputs.add(size);


        JButton addBtn = new JButton("Add Shape");

        addBtn.addActionListener(e -> {
            try {
                String type = (String) shapeBox.getSelectedItem();

                int ix1 = Integer.parseInt(x1.getText());
                int iy1 = Integer.parseInt(y1.getText());
                int ix2 = x2.getText().isEmpty() ? 0 : Integer.parseInt(x2.getText());
                int iy2 = y2.getText().isEmpty() ? 0 : Integer.parseInt(y2.getText());
                int s = size.getText().isEmpty() ? 50 : Integer.parseInt(size.getText());

                switch (type) {
                    case "Line" -> list.addShape(new Line(ix1, iy1, ix2, iy2));
                    case "Rectangle" -> list.addShape(new RectangleShape(ix1, iy1, ix2, iy2));
                    case "Circle" -> list.addShape(new Circle(ix1, iy1, s));

                    case "Cube3D" -> list.addShape(new Cube3D(ix1, iy1, 50, s));
                    case "Sphere3D" -> list.addShape(new Sphere3D(ix1, iy1, s));
                    case "Tetrahedron3D" -> list.addShape(new Tetrahedron3D(ix1, iy1, s));
                }

                drawPanel.repaint();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid input");
            }
        });


        control.add(shapeBox);
        control.add(inputs);
        control.add(addBtn);

        frame.add(control, BorderLayout.NORTH);
        frame.add(drawPanel, BorderLayout.CENTER);

        frame.setVisible(true);
    }
}