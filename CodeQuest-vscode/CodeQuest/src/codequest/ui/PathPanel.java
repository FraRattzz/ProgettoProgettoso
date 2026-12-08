package codequest.ui;

import codequest.model.Course;
import codequest.model.Progress;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.function.IntConsumer;

/** Percorso a tappe di un corso. */
final class PathPanel extends JPanel {
    private static final int STEP = 150;
    private static final int TOP = 90;
    private static final int RADIUS = 40;

    PathPanel(Course course, Progress progress, Runnable onBack, IntConsumer onStart) {
        super(new BorderLayout());
        setBackground(Theme.BG);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(course.color);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        GameButton back = GameButton.option("< Corsi", false);
        back.addActionListener(e -> onBack.run());
        header.add(back, BorderLayout.WEST);
        header.add(new TextBlock("Corso di " + course.name, Theme.font(Font.BOLD, 24),
                Theme.on(course.color), true), BorderLayout.CENTER);
        JPanel stats = new JPanel(new BorderLayout());
        stats.setBackground(Theme.BG);
        stats.add(new StatsBar(progress));
        header.add(stats, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        Trail trail = new Trail(course, progress, onStart);
        JScrollPane scroll = new JScrollPane(trail);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        add(scroll, BorderLayout.CENTER);
    }

    private static final class Trail extends JPanel implements Scrollable {
        private final Course course;
        private final Progress progress;
        private int hover = -1;

        Trail(Course course, Progress progress, IntConsumer onStart) {
            this.course = course;
            this.progress = progress;
            setBackground(Theme.BG);
            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int i = nodeAt(e.getPoint());
                    if (i != hover) {
                        hover = i;
                        setCursor(Cursor.getPredefinedCursor(
                                unlocked(i) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = -1;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    int i = nodeAt(e.getPoint());
                    if (unlocked(i)) onStart.accept(i);
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        private boolean unlocked(int i) {
            return i >= 0 && i <= progress.completed(course);
        }

        private Point center(int i) {
            int[] offsets = { 0, 90, 0, -90 };
            return new Point(getWidth() / 2 + offsets[i % 4], TOP + i * STEP);
        }

        private int nodeAt(Point p) {
            for (int i = 0; i < course.lessons.size(); i++) {
                if (center(i).distance(p) <= RADIUS + 4) return i;
            }
            return -1;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Theme.smooth(g);
            int n = course.lessons.size();
            int done = progress.completed(course);

            // sentiero tratteggiato tra le tappe
            for (int i = 0; i + 1 < n; i++) {
                Point a = center(i);
                Point b = center(i + 1);
                Path2D path = new Path2D.Double();
                path.moveTo(a.x, a.y);
                path.curveTo(a.x, a.y + STEP / 2.0, b.x, b.y - STEP / 2.0, b.x, b.y);
                g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        10, new float[] { 2, 16 }, 0));
                g2.setColor(i < done ? course.color : Theme.LOCKED);
                g2.draw(path);
            }

            for (int i = 0; i < n; i++) {
                paintNode(g2, i, done);
            }

            int end = TOP + n * STEP - 30;
            Mascot.paint(g2, getWidth() / 2 - 45, end - 40, 90,
                    done == n ? Mascot.Mood.HAPPY : Mascot.Mood.NEUTRAL);
            String message = done == n ? "Corso completato, complimenti!" : "Completa le tappe per arrivare in fondo!";
            g2.setFont(Theme.font(Font.BOLD, 15));
            g2.setColor(Theme.MUTED);
            g2.drawString(message, getWidth() / 2 - g2.getFontMetrics().stringWidth(message) / 2, end + 76);
            g2.dispose();
        }

        private void paintNode(Graphics2D g2, int i, int done) {
            Point c = center(i);
            boolean complete = i < done;
            boolean open = unlocked(i);
            Color color = !open ? Theme.LOCKED : complete ? Theme.GOLD : course.color;
            int r = RADIUS + (open && hover == i ? 3 : 0);

            if (i == done) { // anello attorno alla prossima lezione
                g2.setStroke(new BasicStroke(5));
                g2.setColor(new Color(course.color.getRed(), course.color.getGreen(), course.color.getBlue(), 90));
                g2.drawOval(c.x - r - 9, c.y - r - 9, 2 * r + 18, 2 * r + 18);
            }
            g2.setColor(Theme.darker(color, 0.75));
            g2.fillOval(c.x - r, c.y - r + 7, 2 * r, 2 * r);
            g2.setColor(color);
            g2.fillOval(c.x - r, c.y - r, 2 * r, 2 * r);

            if (complete) Icons.check(g2, c.x, c.y, 28, Color.WHITE);
            else if (!open) Icons.lock(g2, c.x, c.y, 28, Color.WHITE);
            else Icons.star(g2, c.x, c.y, 23, Theme.on(color));

            if (complete) {
                int stars = progress.stars(course, i);
                for (int s = 0; s < 3; s++) {
                    Icons.star(g2, c.x - 24 + s * 24, c.y + r + 19, 10, s < stars ? Theme.GOLD : Theme.LOCKED);
                }
            }

            // titolo accanto alla tappa, dal lato con più spazio
            String number = "LEZIONE " + (i + 1);
            String title = course.lessons.get(i).title;
            boolean onRight = c.x <= getWidth() / 2;
            g2.setFont(Theme.font(Font.BOLD, 17));
            FontMetrics fm = g2.getFontMetrics();
            int tx = onRight ? c.x + r + 24 : c.x - r - 24 - fm.stringWidth(title);
            g2.setColor(open ? Theme.TEXT : Theme.MUTED);
            g2.drawString(title, tx, c.y + 14);
            g2.setFont(Theme.font(Font.BOLD, 12));
            int nx = onRight ? c.x + r + 24 : c.x - r - 24 - g2.getFontMetrics().stringWidth(number);
            g2.setColor(open ? Theme.darker(course.color.equals(new Color(0xF7DF1E))
                    ? Theme.GOLD : course.color, 0.85) : Theme.MUTED);
            g2.drawString(number, nx, c.y - 8);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(700, TOP + course.lessons.size() * STEP + 80);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }
}
