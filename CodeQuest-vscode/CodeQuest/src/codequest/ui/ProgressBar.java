package codequest.ui;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Barra di avanzamento arrotondata e animata. */
final class ProgressBar extends JComponent {
    private double shown;
    private double target;
    private final Color color;
    private final Timer timer;

    ProgressBar(Color color) {
        this.color = color;
        setPreferredSize(new Dimension(200, 18));
        timer = new Timer(16, e -> {
            shown += (target - shown) * 0.18;
            if (Math.abs(target - shown) < 0.002) {
                shown = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
    }

    void setValue(double v) {
        target = Math.max(0, Math.min(1, v));
        timer.start();
    }

    /** Imposta il valore senza animazione. */
    void jumpTo(double v) {
        timer.stop();
        target = shown = Math.max(0, Math.min(1, v));
        repaint();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int h = Math.min(16, getHeight());
        int y = (getHeight() - h) / 2;
        g2.setColor(Theme.BORDER);
        g2.fillRoundRect(0, y, getWidth(), h, h, h);
        if (shown > 0) {
            int w = Math.max(h, (int) (getWidth() * shown));
            g2.setColor(color);
            g2.fillRoundRect(0, y, w, h, h, h);
            g2.setColor(new Color(255, 255, 255, 70));
            g2.fillRoundRect(h / 2, y + 4, Math.max(0, w - h), 4, 4, 4);
        }
        g2.dispose();
    }
}
