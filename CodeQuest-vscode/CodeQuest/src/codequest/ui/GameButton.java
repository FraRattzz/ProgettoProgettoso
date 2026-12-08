package codequest.ui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

/** Pulsante "in rilievo" disegnato interamente con Graphics2D. */
final class GameButton extends JButton implements Flex {
    enum State { NORMAL, SELECTED, CORRECT, WRONG, GHOST }

    private static final int DEPTH = 4;

    // Il testo sta in un campo proprio: con setText Swing interpreterebbe i tag HTML.
    private String label;
    private final Color fill; // null = pulsante bianco con bordo (risposte e tessere)
    private State state = State.NORMAL;

    GameButton(String label, Color fill, Font font) {
        this.label = label;
        this.fill = fill;
        setFont(font);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(label);
    }

    static GameButton primary(String label, Color color) {
        return new GameButton(label, color, Theme.font(Font.BOLD, 15));
    }

    static GameButton option(String label, boolean code) {
        return new GameButton(label, null, code ? Theme.mono(Font.PLAIN, 16) : Theme.font(Font.PLAIN, 16));
    }

    String label() { return label; }

    void relabel(String text) {
        label = text;
        revalidate();
        repaint();
    }

    void setState(State s) {
        state = s;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(label) + 40, fm.getHeight() + 22 + DEPTH);
    }

    @Override
    public int heightFor(int width) {
        FontMetrics fm = getFontMetrics(getFont());
        return TextBlock.wrap(label, fm, width - 28).size() * fm.getHeight() + 24 + DEPTH;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        boolean pressed = getModel().isArmed() && getModel().isPressed() && isEnabled();
        boolean hover = getModel().isRollover() && isEnabled();
        Color face;
        Color edge;
        Color text;
        if (fill != null) {
            face = !isEnabled() ? Theme.LOCKED : hover ? Theme.darker(fill, 0.93) : fill;
            edge = !isEnabled() ? Theme.darker(Theme.LOCKED, 0.92) : Theme.darker(fill, 0.75);
            text = !isEnabled() ? Theme.MUTED : Theme.on(fill);
        } else {
            switch (state) {
                case SELECTED: face = Theme.BLUE_BG; edge = Theme.BLUE; break;
                case CORRECT: face = Theme.GREEN_BG; edge = Theme.GREEN; break;
                case WRONG: face = Theme.RED_BG; edge = Theme.RED; break;
                case GHOST: face = Theme.BORDER; edge = Theme.BORDER; break;
                default: face = hover ? new Color(0xF4F6F9) : Color.WHITE; edge = Theme.BORDER;
            }
            text = state == State.GHOST ? Theme.BORDER : Theme.TEXT;
        }
        int offset = pressed ? DEPTH - 1 : 0;
        int h = getHeight() - DEPTH;
        g2.setColor(edge);
        g2.fillRoundRect(0, DEPTH, getWidth(), h, 18, 18);
        if (fill == null) {
            g2.fillRoundRect(0, offset, getWidth(), h, 18, 18);
            g2.setColor(face);
            g2.fillRoundRect(2, offset + 2, getWidth() - 4, h - 4, 15, 15);
        } else {
            g2.setColor(face);
            g2.fillRoundRect(0, offset, getWidth(), h, 18, 18);
        }
        g2.setFont(getFont());
        g2.setColor(text);
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = TextBlock.wrap(label, fm, Math.max(10, getWidth() - 20));
        int y = offset + (h - lines.size() * fm.getHeight()) / 2 + fm.getAscent();
        for (String line : lines) {
            g2.drawString(line, (getWidth() - fm.stringWidth(line)) / 2, y);
            y += fm.getHeight();
        }
        g2.dispose();
    }
}
