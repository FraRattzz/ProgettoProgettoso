package codequest.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Colori, font e utilità di disegno comuni. */
final class Theme {
    static final Color BG = Color.WHITE;
    static final Color TEXT = new Color(0x2F3640);
    static final Color MUTED = new Color(0x7F8896);
    static final Color BORDER = new Color(0xE1E5EA);
    static final Color PRIMARY = new Color(0x6C5CE7);
    static final Color GREEN = new Color(0x2EAD5B);
    static final Color GREEN_BG = new Color(0xDDF6E5);
    static final Color RED = new Color(0xE0454B);
    static final Color RED_BG = new Color(0xFDE3E4);
    static final Color BLUE = new Color(0x2D8CEB);
    static final Color BLUE_BG = new Color(0xE3F1FD);
    static final Color GOLD = new Color(0xF5B301);
    static final Color ORANGE = new Color(0xFF8A1F);
    static final Color LOCKED = new Color(0xD5D9DF);
    static final Color CODE_BG = new Color(0x1F2430);

    private Theme() { }

    static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    static Font mono(int style, int size) {
        return new Font(Font.MONOSPACED, style, size);
    }

    /** Copia del contesto grafico con antialiasing attivo (va chiamato dispose()). */
    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    static Color darker(Color c, double factor) {
        return new Color((int) (c.getRed() * factor), (int) (c.getGreen() * factor), (int) (c.getBlue() * factor));
    }

    /** Testo bianco o scuro in base alla luminosità dello sfondo. */
    static Color on(Color bg) {
        double lum = 0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue();
        return lum > 165 ? TEXT : Color.WHITE;
    }
}
