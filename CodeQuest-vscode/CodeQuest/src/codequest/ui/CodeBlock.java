package codequest.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Riquadro di codice con una semplice evidenziazione della sintassi. */
final class CodeBlock extends JComponent implements Flex {
    private static final int PAD = 16;
    private static final Pattern TOKEN = Pattern.compile(
            "(?<blank>___)"
            + "|(?<string>\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')"
            + "|(?<number>\\b\\d+(?:\\.\\d+)?\\b)"
            + "|(?<keyword>\\b(?:int|float|double|char|bool|boolean|string|String|var|let|const|void|class|public|private"
            + "|static|new|return|if|else|elif|for|foreach|while|in|def|function|echo|print|using|namespace|include"
            + "|auto|true|false|True|False|None|null|this|extends|override|virtual|mov|add|sub|inc|dec|cmp|jmp|je|jne"
            + "|push|pop|call|ret|xor|mul|imul|div|loop|jg|jl|section|global|db)\\b)");

    private final List<String> lines;

    CodeBlock(List<String> lines) {
        this.lines = lines;
    }

    /** Riduce il font se la riga più lunga non entra nel riquadro. */
    private Font fontFor(int width) {
        for (int size = 17; size > 11; size--) {
            Font f = Theme.mono(Font.PLAIN, size);
            FontMetrics fm = getFontMetrics(f);
            boolean fits = true;
            for (String l : lines) fits &= fm.stringWidth(l) <= width - 2 * PAD;
            if (fits) return f;
        }
        return Theme.mono(Font.PLAIN, 11);
    }

    @Override
    public int heightFor(int width) {
        return lines.size() * (getFontMetrics(fontFor(width)).getHeight() + 3) + 2 * PAD;
    }

    @Override
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : 500;
        return new Dimension(w, heightFor(w));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(Theme.CODE_BG);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g2.setFont(fontFor(getWidth()));
        FontMetrics fm = g2.getFontMetrics();
        int y = PAD + fm.getAscent();
        for (String line : lines) {
            int x = PAD;
            Matcher m = TOKEN.matcher(line);
            int last = 0;
            while (m.find()) {
                x = draw(g2, line.substring(last, m.start()), x, y, new Color(0xE6EAF2));
                if (m.group("blank") != null) {
                    int w = fm.stringWidth("______");
                    g2.setColor(new Color(0x4A5368));
                    g2.fillRoundRect(x, y - fm.getAscent(), w, fm.getHeight(), 8, 8);
                    g2.setColor(Theme.GOLD);
                    g2.fillRect(x + 5, y + 2, w - 10, 2);
                    x += w;
                } else {
                    Color c = m.group("string") != null ? new Color(0x9BE08A)
                            : m.group("number") != null ? new Color(0xFFB86C) : new Color(0x82AAFF);
                    x = draw(g2, m.group(), x, y, c);
                }
                last = m.end();
            }
            draw(g2, line.substring(last), x, y, new Color(0xE6EAF2));
            y += fm.getHeight() + 3;
        }
        g2.dispose();
    }

    private static int draw(Graphics2D g, String s, int x, int y, Color c) {
        g.setColor(c);
        g.drawString(s, x, y);
        return x + g.getFontMetrics().stringWidth(s);
    }
}
