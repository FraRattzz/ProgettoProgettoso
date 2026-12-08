package codequest.ui;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;

final class Separator extends JComponent {
    Separator() {
        setPreferredSize(new Dimension(10, 2));
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Theme.BORDER);
        g.fillRect(0, 0, getWidth(), 2);
    }
}
