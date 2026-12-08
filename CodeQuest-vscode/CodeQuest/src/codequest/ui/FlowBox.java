package codequest.ui;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;

/** Dispone i figli da sinistra a destra andando a capo (tessere degli esercizi "ordina"). */
final class FlowBox extends JPanel implements Flex {
    private static final int GAP = 8;
    private final int minHeight;

    FlowBox(int minHeight) {
        super(null);
        this.minHeight = minHeight;
        setOpaque(false);
    }

    private int arrange(int width, boolean apply) {
        int x = 0;
        int y = 0;
        int row = 0;
        for (Component c : getComponents()) {
            Dimension d = c.getPreferredSize();
            int w = Math.min(d.width, width);
            if (x > 0 && x + w > width) {
                x = 0;
                y += row + GAP;
                row = 0;
            }
            if (apply) c.setBounds(x, y, w, d.height);
            x += w + GAP;
            row = Math.max(row, d.height);
        }
        return Math.max(minHeight, y + row);
    }

    @Override public int heightFor(int width) { return arrange(width, false); }
    @Override public void doLayout() { arrange(getWidth(), true); }
}
