package codequest.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/** Bit, il robottino mascotte di CodeQuest. */
final class Mascot {
    enum Mood { NEUTRAL, HAPPY, SAD }

    private Mascot() { }

    /** Disegna il robot in un quadrato di lato s con angolo in alto a sinistra (x, y). */
    static void paint(Graphics2D source, int x, int y, int s, Mood mood) {
        Graphics2D g = (Graphics2D) source.create();
        g.translate(x, y);
        g.scale(s / 100.0, s / 100.0);

        // antenna
        g.setColor(Theme.darker(Theme.PRIMARY, 0.75));
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(50, 20, 50, 8);
        g.setColor(mood == Mood.SAD ? Theme.RED : mood == Mood.HAPPY ? Theme.GREEN : Theme.GOLD);
        g.fillOval(43, 1, 14, 14);

        // orecchie e testa
        g.setColor(Theme.darker(Theme.PRIMARY, 0.75));
        g.fillRoundRect(5, 40, 14, 24, 8, 8);
        g.fillRoundRect(81, 40, 14, 24, 8, 8);
        g.fillRoundRect(13, 22, 74, 64, 28, 28);
        g.setColor(Theme.PRIMARY);
        g.fillRoundRect(13, 18, 74, 64, 28, 28);

        // schermo
        g.setColor(Theme.CODE_BG);
        g.fillRoundRect(22, 28, 56, 42, 18, 18);

        Color glow = new Color(0x6FF3D6);
        g.setColor(glow);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (mood == Mood.HAPPY) {
            g.drawArc(31, 39, 12, 12, 0, 180);
            g.drawArc(57, 39, 12, 12, 0, 180);
            g.drawArc(39, 47, 22, 15, 180, 180);
        } else if (mood == Mood.SAD) {
            g.fillOval(33, 41, 9, 9);
            g.fillOval(58, 41, 9, 9);
            g.drawArc(40, 57, 20, 12, 0, 180);
        } else {
            g.fillOval(32, 40, 10, 12);
            g.fillOval(58, 40, 10, 12);
            g.drawLine(43, 60, 57, 60);
        }

        // piedi
        g.setColor(Theme.darker(Theme.PRIMARY, 0.75));
        g.fillRoundRect(27, 85, 18, 11, 8, 8);
        g.fillRoundRect(55, 85, 18, 11, 8, 8);
        g.dispose();
    }
}
