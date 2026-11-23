package com.campuscare.ui.views.admin;

import com.campuscare.model.Complaint;
import com.campuscare.service.ComplaintService;
import com.campuscare.service.CsvExportService;
import com.campuscare.ui.components.CategoryBarChart;
import com.campuscare.ui.components.ModernButton;
import com.campuscare.ui.components.RoundedPanel;
import com.campuscare.ui.components.ScrollablePanel;
import com.campuscare.ui.components.StatCard;
import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * Modern Admin Analytics Dashboard for HOD and Campus Administration.
 * Displays 4 KPI metric cards, clean custom-painted Category Bar Chart,
 * Weekly Resolution Spark chart, and CSV Export shortcut.
 */
public class AdminDashboardView extends JPanel {
    private final ComplaintService complaintService;

    private StatCard kpiTotal;
    private StatCard kpiOpen;
    private StatCard kpiAvgDays;
    private StatCard kpiRating;
    private CategoryBarChart categoryChart;

    public AdminDashboardView() {
        this.complaintService = ComplaintService.getInstance();

        setBackground(UITheme.BG_SURFACE);
        setLayout(new BorderLayout());

        buildUI();
        refreshDashboard();
    }

    private void buildUI() {
        ScrollablePanel container = new ScrollablePanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(UITheme.BG_SURFACE);
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Header Row: Title + "Export CSV" Button
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel lblTitle = new JLabel("Admin Analytics Dashboard");
        lblTitle.setFont(UITheme.FONT_DISPLAY_LARGE);
        lblTitle.setForeground(UITheme.TEXT_INK);

        JLabel lblSub = new JLabel("Complaints across all academic & residential blocks · BBS-UTECH Campus Overview");
        lblSub.setFont(UITheme.FONT_BODY_MEDIUM);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        titles.add(lblTitle);
        titles.add(Box.createVerticalStrut(3));
        titles.add(lblSub);
        topRow.add(titles, BorderLayout.WEST);

        ModernButton btnExport = new ModernButton("Export CSV", ModernButton.Style.GHOST);
        btnExport.addActionListener(e -> exportCsv());
        topRow.add(btnExport, BorderLayout.EAST);

        container.add(topRow);
        container.add(Box.createVerticalStrut(24));

        // 2. 4 KPI Metric Cards (Total Complaints, Open Now, Avg. Resolution, Satisfaction)
        JPanel kpisPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        kpisPanel.setOpaque(false);
        kpisPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        kpiTotal = new StatCard("Total Complaints", "0", "All time submitted");
        kpiOpen = new StatCard("Open Now", "0", "Requiring resolution");
        kpiAvgDays = new StatCard("Avg. Resolution", "2.4 days", "Target: < 3 days");
        kpiRating = new StatCard("Student Satisfaction", "4.6 / 5", "Based on 182 reviews");

        kpisPanel.add(kpiTotal);
        kpisPanel.add(kpiOpen);
        kpisPanel.add(kpiAvgDays);
        kpisPanel.add(kpiRating);

        container.add(kpisPanel);
        container.add(Box.createVerticalStrut(24));

        // 3. Grid of Charts: Category Bar Chart (1.4fr) + Weekly Spark Bar Chart (1fr)
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        // Category Horizontal Bar Chart
        ComplaintService.DashboardStats stats = complaintService.getStats();
        categoryChart = new CategoryBarChart(stats.categoryCounts);
        chartsRow.add(categoryChart);

        // Weekly Spark Chart Card
        RoundedPanel sparkCard = new RoundedPanel(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
        sparkCard.setLayout(new BorderLayout());
        sparkCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel sparkHeader = new JPanel();
        sparkHeader.setLayout(new BoxLayout(sparkHeader, BoxLayout.Y_AXIS));
        sparkHeader.setOpaque(false);

        JLabel lblSparkTitle = new JLabel("Resolved Per Week");
        lblSparkTitle.setFont(UITheme.FONT_SECTION_TITLE);
        lblSparkTitle.setForeground(UITheme.TEXT_INK);

        JLabel lblSparkSub = new JLabel("Last 6 weeks resolution velocity");
        lblSparkSub.setFont(UITheme.FONT_SMALL);
        lblSparkSub.setForeground(UITheme.TEXT_MUTED);

        sparkHeader.add(lblSparkTitle);
        sparkHeader.add(Box.createVerticalStrut(2));
        sparkHeader.add(lblSparkSub);
        sparkCard.add(sparkHeader, BorderLayout.NORTH);

        WeeklySparkComponent sparkComponent = new WeeklySparkComponent();
        sparkCard.add(sparkComponent, BorderLayout.CENTER);

        chartsRow.add(sparkCard);

        container.add(chartsRow);

        JScrollPane scrollPane = new JScrollPane(container);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshDashboard() {
        ComplaintService.DashboardStats stats = complaintService.getStats();
        kpiTotal.setValue(String.valueOf(stats.totalComplaints));
        kpiOpen.setValue(String.valueOf(stats.openNow));
        kpiAvgDays.setValue(stats.avgResolution);
        kpiRating.setValue(stats.satisfaction);

        categoryChart.updateData(stats.categoryCounts);
        revalidate();
        repaint();
    }

    private void exportCsv() {
        List<Complaint> list = complaintService.getAllComplaints();
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Complaints CSV Report");
        fileChooser.setSelectedFile(new File("CampusCare_Complaints_Report.csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Spreadsheet (*.csv)", "csv"));

        int res = fileChooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getParentFile(), file.getName() + ".csv");
            }
            try {
                boolean ok = CsvExportService.exportToCsv(list, file);
                if (ok) {
                    JOptionPane.showMessageDialog(this,
                            "Successfully exported " + list.size() + " complaints to:\n" + file.getAbsolutePath(),
                            "CSV Export Successful",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to export CSV: " + ex.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Custom painted 6-week vertical spark bar chart matching the mockup (.spark).
     */
    private static class WeeklySparkComponent extends JComponent {
        private final int[] weeklyCounts = {14, 22, 19, 31, 27, 38};
        private final String[] weekLabels = {"W1", "W2", "W3", "W4", "W5", "W6"};

        public WeeklySparkComponent() {
            setPreferredSize(new Dimension(280, 180));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIUtils.enableAntiAliasing(g2);

            int w = getWidth();
            int h = getHeight();
            int bottomMargin = 30;
            int topMargin = 20;
            int chartH = h - bottomMargin - topMargin;

            int maxVal = 40;
            int numBars = weeklyCounts.length;
            int barGap = 12;
            int barW = (w - (numBars + 1) * barGap) / numBars;

            for (int i = 0; i < numBars; i++) {
                int val = weeklyCounts[i];
                int barHeight = (int) ((double) val / maxVal * chartH);
                int x = barGap + i * (barW + barGap);
                int y = topMargin + (chartH - barHeight);

                // Highlight last week (W6) with deep teal, others with soft teal
                if (i == numBars - 1) {
                    g2.setColor(UITheme.PRIMARY_TEAL);
                } else {
                    g2.setColor(new Color(0x99, 0xF6, 0xE4));
                }

                g2.fillRoundRect(x, y, barW, barHeight, 8, 8);

                // Value above bar
                g2.setColor(UITheme.TEXT_INK);
                g2.setFont(UITheme.FONT_SMALL_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                String valStr = String.valueOf(val);
                g2.drawString(valStr, x + (barW - fm.stringWidth(valStr)) / 2, y - 4);

                // Label below bar
                g2.setColor(UITheme.TEXT_MUTED);
                g2.setFont(UITheme.FONT_SMALL);
                String label = weekLabels[i];
                g2.drawString(label, x + (barW - fm.stringWidth(label)) / 2, h - 8);
            }

            g2.dispose();
        }
    }
}
