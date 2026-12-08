package codequest.ui;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import javax.swing.Scrollable;

/** Pila verticale centrata, con larghezza massima; si adatta alla finestra e può scorrere. */
final class VStack extends JPanel implements Flex, Scrollable {
    private final int maxWidth;
    private final int gap;
    private final int padding;

    VStack(int maxWidth, int gap, int padding) {
        this.maxWidth = maxWidth;
        this.gap = gap;
        this.padding = padding;
        setOpaque(false);
        setLayout(new Layout());
    }

    private int contentWidth(int width) {
        return Math.max(50, Math.min(maxWidth, width - 2 * padding));
    }

    private static int childHeight(Component c, int width) {
        return c instanceof Flex ? ((Flex) c).heightFor(width) : c.getPreferredSize().height;
    }

    @Override
    public int heightFor(int width) {
        int w = contentWidth(width);
        int h = 2 * padding;
        for (int i = 0; i < getComponentCount(); i++) {
            h += childHeight(getComponent(i), w) + (i > 0 ? gap : 0);
        }
        return h;
    }

    private final class Layout implements LayoutManager {
        @Override public void addLayoutComponent(String name, Component comp) { }
        @Override public void removeLayoutComponent(Component comp) { }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            int w = parent.getWidth() > 0 ? parent.getWidth() : maxWidth + 2 * padding;
            return new Dimension(w, heightFor(w));
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return new Dimension(100, 50);
        }

        @Override
        public void layoutContainer(Container parent) {
            int w = contentWidth(parent.getWidth());
            int x = (parent.getWidth() - w) / 2;
            int y = padding;
            for (Component c : parent.getComponents()) {
                int h = childHeight(c, w);
                c.setBounds(x, y, w, h);
                y += h + gap;
            }
        }
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > heightFor(getParent().getWidth());
    }
}
