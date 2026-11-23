package com.campuscare.ui.components;

import com.campuscare.model.ComplaintCategory;
import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Modern custom-painted Horizontal Bar Chart displaying Complaints by Category
 * matching the HCI layout from the reference mockup (.hbar).
 */
public class CategoryBarChart extends RoundedPanel {
    private Map<ComplaintCategory, Integer> categoryCounts;
    private int totalComplaints = 0;

    public CategoryBarChart(Map<ComplaintCategory, Integer> categoryCounts) {
        super(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
        this.categoryCounts = categoryCounts;
        calculateTotal();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel lblTitle = new JLabel("Complaints by Category");
        lblTitle.setFont(UITheme.FONT_SECTION_TITLE);
        lblTitle.setForeground(UITheme.TEXT_INK);
        add(lblTitle, BorderLayout.NORTH);

        ChartPanel chartPanel = new ChartPanel();
        add(chartPanel, BorderLayout.CENTER);
    }

    private void calculateTotal() {
        totalComplaints = 0;
        if (categoryCounts != null) {
            for (int count : categoryCounts.values()) {
                totalComplaints += count;
            }
        }
    }

    public void updateData(Map<ComplaintCategory, Integer> newCounts) {
        this.categoryCounts = newCounts;
        calculateTotal();
        repaint();
    }

    private class ChartPanel extends JComponent {
        public ChartPanel() {
            setPreferredSize(new Dimension(300, 220));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIUtils.enableAntiAliasing(g2);

            int w = getWidth();
            int h = getHeight();

            if (categoryCounts == null || categoryCounts.isEmpty()) {
                g2.setColor(UITheme.TEXT_MUTED);
                g2.setFont(UITheme.FONT_BODY);
                g2.drawString("No complaint data to display.", 20, h / 2);
                g2.dispose();
                return;
            }

            ComplaintCategory[] categories = ComplaintCategory.values();
            int rowHeight = 36;
            int startY = 16;

            int labelColW = 130;
            int pctColW = 48;
            int barAreaW = Math.max(80, w - labelColW - pctColW - 20);

            for (ComplaintCategory cat : categories) {
                int count = categoryCounts.getOrDefault(cat, 0);
                double pct = totalComplaints > 0 ? ((double) count / totalComplaints) : 0.0;
                int pctInt = (int) Math.round(pct * 100);

                // 1. Draw Category Label
                g2.setColor(UITheme.TEXT_INK);
                g2.setFont(UITheme.FONT_BODY_MEDIUM);
                g2.drawString(cat.getLabel(), 0, startY + 16);

                // 2. Draw Bar Track & Fill
                int barX = labelColW;
                int barY = startY + 6;
                int barH = 12;

                // Track
                g2.setColor(UITheme.LINE_BORDER);
                g2.fillRoundRect(barX, barY, barAreaW, barH, 999, 999);

                // Fill
                int fillW = (int) (barAreaW * pct);
                if (fillW > 0) {
                    g2.setColor(UITheme.PRIMARY_TEAL);
                    g2.fillRoundRect(barX, barY, fillW, barH, 999, 999);
                }

                // 3. Draw Percentage & Count
                g2.setColor(UITheme.TEXT_MUTED);
                g2.setFont(UITheme.FONT_BODY_BOLD);
                String pctText = pctInt + "% (" + count + ")";
                g2.drawString(pctText, barX + barAreaW + 10, startY + 17);

                startY += rowHeight;
            }

            g2.dispose();
        }
    }
}
