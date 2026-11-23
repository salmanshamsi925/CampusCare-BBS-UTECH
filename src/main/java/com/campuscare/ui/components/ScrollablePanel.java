package com.campuscare.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * A responsive JPanel that implements Scrollable to strictly track viewport width.
 * This guarantees 100% responsive "Fix-Fit" behavior inside JScrollPane,
 * completely eliminating any horizontal scrolling or off-screen clipping.
 */
public class ScrollablePanel extends JPanel implements Scrollable {

    public ScrollablePanel() {
        super();
    }

    public ScrollablePanel(LayoutManager layout) {
        super(layout);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 48;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        // ALWAYS track viewport width: ensures 100% responsive horizontal fix-fit!
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        // Allow vertical scrolling when content exceeds screen height
        return false;
    }
}
