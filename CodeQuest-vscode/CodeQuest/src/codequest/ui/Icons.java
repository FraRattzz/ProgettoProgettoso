package codequest.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Icone vettoriali disegnate a mano (le emoji non sono affidabili in Swing). */
final class Icons {
    private Icons() { }

    static void heart(Graphics2D g, double x, double y, double s, Color c) {
        Path2D p = new Path2D.Double();
        p.moveTo(x + s / 2, y + s * 0.92);
        p.curveTo(x - s * 0.25, y + s * 0.45, x + s * 0.08, y - s * 0.08, x + s / 2, y + s * 0.28);
        p.curveTo(x + s * 0.92, y - s * 0.08, x + s * 1.25, y + s * 0.45, x + s / 2, y + s * 0.92);
        p.closePath();
        g.setColor(c);
        g.fill(p);
    }

    static void star(Graphics2D g, double cx, double cy, double r, Color c) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double radius = i % 2 == 0 ? r : r * 0.46;
            double px = cx + Math.cos(a) * radius;
            double py = cy + Math.sin(a) * radius;
            if (i == 0) p.moveTo(px, py);
            else p.lineTo(px, py);
        }
        p.closePath();
        g.setColor(c);
        g.fill(p);
    }

    static void flame(Graphics2D g, double x, double y, double s, Color c) {
        Path2D p = new Path2D.Double();
        p.moveTo(x + s * 0.55, y);
        p.curveTo(x + s * 0.6, y + s * 0.3, x + s * 0.95, y + s * 0.4, x + s * 0.88, y + s * 0.68);
        p.curveTo(x + s * 0.82, y + s * 1.08, x + s * 0.18, y + s * 1.08, x + s * 0.12, y + s * 0.68);
        p.curveTo(x + s * 0.08, y + s * 0.45, x + s * 0.22, y + s * 0.34, x + s * 0.3, y + s * 0.22);
        p.curveTo(x + s * 0.34, y + s * 0.42, x + s * 0.4, y + s * 0.45, x + s * 0.46, y + s * 0.44);
        p.curveTo(x + s * 0.62, y + s * 0.32, x + s * 0.52, y + s * 0.14, x + s * 0.55, y);
        p.closePath();
        g.setColor(c);
        g.fill(p);
        g.setColor(new Color(0xFFD54A));
        g.fillOval((int) (x + s * 0.34), (int) (y + s * 0.6), (int) (s * 0.32), (int) (s * 0.32));
    }

    static void check(Graphics2D g, double cx, double cy, double r, Color c) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx - r * 0.55, cy);
        p.lineTo(cx - r * 0.12, cy + r * 0.42);
        p.lineTo(cx + r * 0.6, cy - r * 0.38);
        g.setColor(c);
        g.setStroke(new BasicStroke((float) (r * 0.28), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(p);
    }

    static void lock(Graphics2D g, double cx, double cy, double r, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke((float) (r * 0.2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc((int) (cx - r * 0.32), (int) (cy - r * 0.62), (int) (r * 0.64), (int) (r * 0.8), 0, 180);
        g.drawLine((int) (cx - r * 0.32), (int) (cy - r * 0.22), (int) (cx - r * 0.32), (int) cy);
        g.drawLine((int) (cx + r * 0.32), (int) (cy - r * 0.22), (int) (cx + r * 0.32), (int) cy);
        g.fill(new RoundRectangle2D.Double(cx - r * 0.52, cy - r * 0.08, r * 1.04, r * 0.72, r * 0.2, r * 0.2));
    }
}
