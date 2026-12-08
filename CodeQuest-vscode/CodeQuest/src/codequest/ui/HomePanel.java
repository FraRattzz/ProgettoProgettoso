package codequest.ui;

import codequest.model.Course;
import codequest.model.Progress;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

/** Schermata iniziale con la scelta del linguaggio. */
final class HomePanel extends JPanel {
    HomePanel(List<Course> courses, Progress progress, Consumer<Course> onOpen, Runnable onReset) {
        super(new BorderLayout());
        setBackground(Theme.BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG);
        header.setBorder(BorderFactory.createEmptyBorder(14, 24, 6, 24));
        header.add(new Title(), BorderLayout.CENTER);
        header.add(new StatsBar(progress), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
        grid.setOpaque(false);
        for (Course c : courses) {
            Card card = new Card(c, progress);
            card.addActionListener(e -> onOpen.accept(c));
            grid.add(card);
        }
        VStack body = new VStack(900, 18, 24);
        body.add(new TextBlock("Quale linguaggio vuoi imparare oggi?",
                Theme.font(Font.BOLD, 22), Theme.TEXT, true));
        grid.setPreferredSize(new Dimension(900, ((courses.size() + 2) / 3) * 176));
        body.add(grid);
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 8));
        footer.setBackground(Theme.BG);
        GameButton reset = GameButton.option("Azzera progressi", false);
        reset.setFont(Theme.font(Font.PLAIN, 12));
        reset.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Cancellare tutti i progressi, gli XP e la serie?", "Azzera progressi",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) onReset.run();
        });
        footer.add(reset);
        add(footer, BorderLayout.SOUTH);
    }

    private static final class Title extends JComponent {
        Title() {
            setPreferredSize(new Dimension(300, 56));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            Mascot.paint(g2, 0, 2, 52, Mascot.Mood.HAPPY);
            g2.setFont(Theme.font(Font.BOLD, 28));
            g2.setColor(Theme.PRIMARY);
            g2.drawString("CodeQuest", 64, 38);
            g2.dispose();
        }
    }

    /** Scheda di un corso. */
    private static final class Card extends JButton {
        private final Course course;
        private final Progress progress;

        Card(Course course, Progress progress) {
            this.course = course;
            this.progress = progress;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName("Corso " + course.name);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            int w = getWidth();
            int h = getHeight() - 5;
            boolean hover = getModel().isRollover() || isFocusOwner();
            int lift = getModel().isPressed() ? 3 : 0;
            g2.setColor(hover ? course.color : Theme.BORDER);
            g2.fillRoundRect(0, 5, w, h, 24, 24);
            g2.fillRoundRect(0, lift, w, h, 24, 24);
            g2.setColor(Theme.BG);
            g2.fillRoundRect(2, lift + 2, w - 4, h - 4, 21, 21);

            g2.setColor(course.color);
            g2.fillRoundRect(16, lift + 18, 56, 56, 18, 18);
            g2.setColor(Theme.on(course.color));
            g2.setFont(Theme.mono(Font.BOLD, course.badge.length() > 3 ? 15 : 19));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(course.badge, 44 - fm.stringWidth(course.badge) / 2, lift + 52);

            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(Font.BOLD, 19));
            g2.drawString(course.name, 84, lift + 40);
            int done = progress.completed(course);
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.font(Font.PLAIN, 13));
            g2.drawString(done + " / " + course.lessons.size() + " lezioni", 84, lift + 62);

            List<String> lines = TextBlock.wrap(course.description, g2.getFontMetrics(), w - 32);
            int y = lift + 98;
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                g2.drawString(lines.get(i), 16, y);
                y += g2.getFontMetrics().getHeight();
            }

            g2.setColor(Theme.BORDER);
            g2.fillRoundRect(16, lift + h - 22, w - 32, 9, 9, 9);
            if (done > 0) {
                g2.setColor(course.color);
                g2.fillRoundRect(16, lift + h - 22, (w - 32) * done / course.lessons.size(), 9, 9, 9);
            }
            g2.dispose();
        }
    }
}
