package ui;

import javax.swing.JPanel;
import java.awt.Graphics;
import manager.ShapeList;

public class DrawPanel extends JPanel {
    private ShapeList list;

    public DrawPanel(ShapeList list) {
        this.list = list;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        list.drawAll(g);
    }
}