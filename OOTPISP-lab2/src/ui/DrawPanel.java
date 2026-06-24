package ui;

import javax.swing.*;
import java.awt.*;

import manager.ShapeList;
import render.DefaultShapeRenderer;
import render.ShapeRenderer;
import shapes.Drawable;
import shapes.Shape;


public class DrawPanel extends JPanel {

    private ShapeList list;
    private ShapeRenderer renderer;

    public DrawPanel(ShapeList list) {
        this.list = list;
        this.renderer = new DefaultShapeRenderer();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);


        for (Drawable s : list) {
            s.accept(renderer, g);
        }
    }
}