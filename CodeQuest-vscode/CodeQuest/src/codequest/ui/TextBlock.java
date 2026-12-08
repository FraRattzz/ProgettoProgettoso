package codequest.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Testo con ritorno a capo automatico. Non si usa JLabel perché interpreterebbe
 * come HTML i testi che iniziano con il tag html (frequenti nel corso HTML).
 */
final class TextBlock extends JComponent implements Flex {
    private String text;
    private final boolean centered;

    TextBlock(String text, Font font, Color color, boolean centered) {
        this.text = text;
        this.centered = centered;
        setFont(font);
        setForeground(color);
    }

    void setText(String text) {
        this.text = text;
        revalidate();
        repaint();
    }

    static List<String> wrap(String text, FontMetrics fm, int width) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(candidate) <= width) {
                    line.setLength(0);
                    line.append(candidate);
                    continue;
                }
                if (line.length() > 0) lines.add(line.toString());
                line.setLength(0);
                // parole più larghe della riga: si spezzano carattere per carattere
                for (char ch : word.toCharArray()) {
                    if (line.length() > 0 && fm.stringWidth(line.toString() + ch) > width) {
                        lines.add(line.toString());
                        line.setLength(0);
                    }
                    line.append(ch);
                }
            }
            lines.add(line.toString());
        }
        return lines;
    }

    @Override
    public int heightFor(int width) {
        FontMetrics fm = getFontMetrics(getFont());
        return wrap(text, fm, width).size() * fm.getHeight() + 2;
    }

    @Override
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : 400;
        return new Dimension(w, heightFor(w));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setFont(getFont());
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int y = fm.getAscent();
        for (String line : wrap(text, fm, getWidth())) {
            int x = centered ? (getWidth() - fm.stringWidth(line)) / 2 : 0;
            g2.drawString(line, x, y);
            y += fm.getHeight();
        }
        g2.dispose();
    }
}
