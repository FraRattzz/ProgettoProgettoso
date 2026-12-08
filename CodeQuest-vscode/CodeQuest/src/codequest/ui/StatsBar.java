package codequest.ui;

import codequest.model.Progress;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Serie di giorni consecutivi e punti esperienza. */
final class StatsBar extends JComponent {
    private final Progress progress;

    StatsBar(Progress progress) {
        this.progress = progress;
        setPreferredSize(new Dimension(220, 36));
        setToolTipText("Giorni consecutivi di studio e punti esperienza");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setFont(Theme.font(Font.BOLD, 17));
        int cy = getHeight() / 2;
        int streak = progress.streak();
        Icons.flame(g2, 10, cy - 13, 24, streak > 0 ? Theme.ORANGE : Theme.LOCKED);
        g2.setColor(streak > 0 ? Theme.ORANGE : Theme.MUTED);
        g2.drawString(String.valueOf(streak), 40, cy + 6);
        Icons.star(g2, 110, cy, 13, Theme.GOLD);
        g2.setColor(Theme.darker(Theme.GOLD, 0.8));
        g2.drawString(progress.xp() + " XP", 130, cy + 6);
        g2.dispose();
    }
}
