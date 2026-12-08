package codequest.ui;

import codequest.model.LessonSession;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Random;

/** Schermata finale: lezione superata (con coriandoli) o fallita. */
final class ResultPanel extends JPanel {
    ResultPanel(LessonSession session, Runnable onContinue, Runnable onRetry) {
        super(new BorderLayout());
        setBackground(Theme.BG);
        boolean won = !session.isFailed();
        add(new Scene(session, won), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 24));
        buttons.setBackground(Theme.BG);
        if (!won) {
            GameButton retry = GameButton.primary("RIPROVA", Theme.PRIMARY);
            retry.addActionListener(e -> onRetry.run());
            buttons.add(retry);
        }
        GameButton next = GameButton.primary(won ? "CONTINUA" : "TORNA AL PERCORSO", Theme.GREEN);
        next.addActionListener(e -> onContinue.run());
        buttons.add(next);
        add(buttons, BorderLayout.SOUTH);
    }

    private static final class Scene extends JComponent {
        private static final Color[] CONFETTI = {
                Theme.PRIMARY, Theme.GREEN, Theme.RED, Theme.BLUE, Theme.GOLD, Theme.ORANGE
        };
        private final LessonSession session;
        private final boolean won;
        private final float[][] bits = new float[120][4]; // x (0-1), y, velocità, colore
        private int tick;
        private final Timer timer;

        Scene(LessonSession session, boolean won) {
            this.session = session;
            this.won = won;
            Random random = new Random();
            for (float[] b : bits) {
                b[0] = random.nextFloat();
                b[1] = -random.nextFloat() * 600;
                b[2] = 2 + random.nextFloat() * 3;
                b[3] = random.nextInt(CONFETTI.length);
            }
            timer = new Timer(30, e -> {
                tick++;
                for (float[] b : bits) b[1] += b[2];
                repaint();
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            timer.start();
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            int cx = getWidth() / 2;
            int top = Math.max(20, getHeight() / 2 - 210);
            int bounce = won ? (int) (Math.abs(Math.sin(tick / 9.0)) * 14) : 0;
            Mascot.paint(g2, cx - 80, top + 14 - bounce, 160, won ? Mascot.Mood.HAPPY : Mascot.Mood.SAD);

            centered(g2, won ? "Lezione completata!" : "Hai finito le vite", cx, top + 225,
                    Theme.font(Font.BOLD, 30), won ? Theme.PRIMARY : Theme.RED);
            if (won) {
                for (int i = 0; i < 3; i++) {
                    Icons.star(g2, cx - 70 + i * 70, top + 275 - (i == 1 ? 8 : 0), 28,
                            i < session.stars() ? Theme.GOLD : Theme.LOCKED);
                }
                tile(g2, cx - 170, top + 325, "XP GUADAGNATI", "+" + session.xpEarned(), Theme.GOLD);
                tile(g2, cx + 10, top + 325, "PRECISIONE", session.accuracyPercent() + "%", Theme.GREEN);
                for (float[] b : bits) {
                    if (b[1] > getHeight()) continue;
                    g2.setColor(CONFETTI[(int) b[3]]);
                    g2.fillRect((int) (b[0] * getWidth() + Math.sin(tick / 8.0 + b[2] * 3) * 12), (int) b[1], 8, 12);
                }
            } else {
                centered(g2, "Gli errori servono per imparare: riprova!", cx, top + 270,
                        Theme.font(Font.PLAIN, 17), Theme.MUTED);
            }
            g2.dispose();
        }

        private static void tile(Graphics2D g, int x, int y, String title, String value, Color c) {
            g.setColor(c);
            g.fillRoundRect(x, y, 160, 82, 20, 20);
            g.setColor(Color.WHITE);
            g.fillRoundRect(x + 3, y + 28, 154, 51, 16, 16);
            centered(g, title, x + 80, y + 20, Theme.font(Font.BOLD, 12), Color.WHITE);
            centered(g, value, x + 80, y + 63, Theme.font(Font.BOLD, 24), Theme.darker(c, 0.8));
        }

        private static void centered(Graphics2D g, String s, int cx, int y, Font f, Color c) {
            g.setFont(f);
            g.setColor(c);
            g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
        }
    }
}
