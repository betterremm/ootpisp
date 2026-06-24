package render;

import java.awt.Graphics;
import shapes.*;
import shapes3d.Cube3D;
import shapes3d.Sphere3D;
import shapes3d.Tetrahedron3D;

public interface ShapeRenderer {
    void draw(Line line, Graphics g);
    void draw(RectangleShape rect, Graphics g);
    void draw(EllipseShape ellipse, Graphics g);
    void draw(Triangle triangle, Graphics g);
    void draw(Cube3D cube3D, Graphics g);
    void draw(Sphere3D sphere3D, Graphics g);
    void draw(Tetrahedron3D tetrahedron3D, Graphics g);
}