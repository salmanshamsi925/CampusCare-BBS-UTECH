package com.campuscare.ui.components;

import com.campuscare.model.ComplaintCategory;
import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A modern horizontal chip selector group for complaint categories,
 * styled after the modern pill tags in the reference mockup.
 */
public class CategoryChipGroup extends JPanel {
    private final List<ChipButton> chipButtons = new ArrayList<>();
    private ComplaintCategory selectedCategory = ComplaintCategory.MAINTENANCE;
    private Consumer<ComplaintCategory> onCategoryChanged;

    public CategoryChipGroup() {
        this(ComplaintCategory.MAINTENANCE);
    }

    public CategoryChipGroup(ComplaintCategory initialCategory) {
        this.selectedCategory = initialCategory;
        setLayout(new GridLayout(2, 3, 8, 8));
        setOpaque(false);
        setPreferredSize(new Dimension(0, 76));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        for (ComplaintCategory cat : ComplaintCategory.values()) {
            ChipButton chip = new ChipButton(cat);
            chipButtons.add(chip);
            add(chip);
        }
        updateSelection();
    }

    public void setOnCategoryChanged(Consumer<ComplaintCategory> listener) {
        this.onCategoryChanged = listener;
    }

    public ComplaintCategory getSelectedCategory() {
        return selectedCategory;
    }

    public void setSelectedCategory(ComplaintCategory category) {
        this.selectedCategory = category;
        updateSelection();
        if (onCategoryChanged != null) {
            onCategoryChanged.accept(category);
        }
    }

    private void updateSelection() {
        for (ChipButton chip : chipButtons) {
            chip.setSelected(chip.category == selectedCategory);
        }
        repaint();
    }

    private class ChipButton extends JComponent {
        private final ComplaintCategory category;
        private boolean selected = false;
        private boolean hovered = false;

        public ChipButton(ComplaintCategory category) {
            this.category = category;
            setFont(UITheme.FONT_BODY_MEDIUM);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    setSelectedCategory(category);
                }
            });
        }

        public void setSelected(boolean sel) {
            this.selected = sel;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            int w = fm.stringWidth(category.getLabel()) + 26;
            int h = Math.max(32, fm.getHeight() + 12);
            return new Dimension(w, h);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIUtils.enableAntiAliasing(g2);

            int w = getWidth();
            int h = getHeight();

            Color bg;
            Color border;
            Color text;

            if (selected) {
                bg = UITheme.PRIMARY_TEAL;
                border = UITheme.PRIMARY_TEAL;
                text = Color.WHITE;
            } else if (hovered) {
                bg = UITheme.SOFT_TEAL;
                border = UITheme.PRIMARY_TEAL;
                text = UITheme.PRIMARY_TEAL;
            } else {
                bg = Color.WHITE;
                border = UITheme.LINE_BORDER;
                text = UITheme.TEXT_INK;
            }

            // Clean 10px rounded rectangle
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);

            // Border
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

            // Text
            g2.setColor(text);
            g2.setFont(selected ? UITheme.FONT_SMALL_BOLD : UITheme.FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(category.getLabel());
            int th = fm.getAscent();
            int x = (w - tw) / 2;
            int y = (h + th) / 2 - 2;
            g2.drawString(category.getLabel(), x, y);

            g2.dispose();
        }
    }
}
