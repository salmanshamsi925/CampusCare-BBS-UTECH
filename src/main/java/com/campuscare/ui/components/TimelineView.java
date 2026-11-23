package com.campuscare.ui.components;

import com.campuscare.model.TimelineEvent;
import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Visual 4-step vertical progress tracker matching the reference mockup (.steps, .step).
 * Displays icons, milestones, timestamps, and actor remarks.
 */
public class TimelineView extends JPanel {
    private List<TimelineEvent> events;

    public TimelineView(List<TimelineEvent> events) {
        this.events = events;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        rebuildSteps();
    }

    public void setEvents(List<TimelineEvent> events) {
        this.events = events;
        rebuildSteps();
    }

    private void rebuildSteps() {
        removeAll();
        if (events == null || events.isEmpty()) {
            JLabel lblEmpty = new JLabel("No timeline events available.");
            lblEmpty.setFont(UITheme.FONT_BODY);
            lblEmpty.setForeground(UITheme.TEXT_MUTED);
            add(lblEmpty);
            revalidate();
            repaint();
            return;
        }

        for (int i = 0; i < events.size(); i++) {
            TimelineEvent event = events.get(i);
            boolean isLast = (i == events.size() - 1);
            StepRow row = new StepRow(event, isLast);
            add(row);
        }
        revalidate();
        repaint();
    }

    private static class StepRow extends JPanel {
        public StepRow(TimelineEvent event, boolean isLast) {
            setOpaque(false);
            setLayout(new BorderLayout(14, 0));
            setBorder(BorderFactory.createEmptyBorder(0, 0, isLast ? 6 : 22, 0));

            // Left indicator column (Dot + connecting line)
            DotLineColumn indicator = new DotLineColumn(event, isLast);
            indicator.setPreferredSize(new Dimension(32, 60));
            add(indicator, BorderLayout.WEST);

            // Right content
            JPanel content = new JPanel();
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setOpaque(false);

            // Title row: Title + Timestamp
            JPanel titleRow = new JPanel(new BorderLayout());
            titleRow.setOpaque(false);

            JLabel lblTitle = new JLabel(event.getTitle());
            lblTitle.setFont(UITheme.FONT_BODY_BOLD);
            lblTitle.setForeground(event.isCompleted() ? UITheme.TEXT_INK : UITheme.TEXT_MUTED);

            JLabel lblTime = new JLabel(event.getTimestamp() != null ? event.getTimestamp() : "");
            lblTime.setFont(UITheme.FONT_SMALL);
            lblTime.setForeground(UITheme.TEXT_MUTED);

            titleRow.add(lblTitle, BorderLayout.WEST);
            titleRow.add(lblTime, BorderLayout.EAST);
            content.add(titleRow);

            // Subtitle / Actor note
            if (event.getSubtitle() != null && !event.getSubtitle().isEmpty()) {
                content.add(Box.createVerticalStrut(3));
                String subText = event.getSubtitle();
                if (event.getActor() != null && !event.getActor().isEmpty() && !event.getActor().equals("Pending")) {
                    subText += " · by " + event.getActor();
                }
                JLabel lblSub = new JLabel("<html><body style='width: 220px;'><p style='color: #64748B; font-family: Segoe UI, sans-serif; font-size: 11px; margin: 0; line-height: 1.25;'>" + subText + "</p></body></html>");
                content.add(lblSub);
            }

            add(content, BorderLayout.CENTER);
        }
    }

    private static class DotLineColumn extends JComponent {
        private final TimelineEvent event;
        private final boolean isLast;

        public DotLineColumn(TimelineEvent event, boolean isLast) {
            this.event = event;
            this.isLast = isLast;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIUtils.enableAntiAliasing(g2);

            int w = getWidth();
            int h = getHeight();
            int dotSize = 26;
            int dotX = (w - dotSize) / 2;
            int dotY = 0;

            // Draw connecting vertical line down to next step if not last
            if (!isLast) {
                g2.setColor(event.isCompleted() ? UITheme.PRIMARY_TEAL : UITheme.LINE_BORDER);
                g2.setStroke(new BasicStroke(2.0f));
                int lineX = w / 2;
                g2.drawLine(lineX, dotY + dotSize, lineX, h);
            }

            // Draw circle
            if (event.isCompleted()) {
                g2.setColor(UITheme.PRIMARY_TEAL);
                g2.fillOval(dotX, dotY, dotSize, dotSize);

                // Vector checkmark (100% guaranteed crisp render on all Windows/OS displays)
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = dotX + dotSize / 2;
                int cy = dotY + dotSize / 2;
                g2.drawLine(cx - 5, cy, cx - 1, cy + 4);
                g2.drawLine(cx - 1, cy + 4, cx + 5, cy - 4);
            } else if (event.isCurrent()) {
                g2.setColor(Color.WHITE);
                g2.fillOval(dotX, dotY, dotSize, dotSize);
                g2.setColor(UITheme.PRIMARY_TEAL);
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawOval(dotX, dotY, dotSize, dotSize);

                // Step number
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                String numStr = String.valueOf(event.getStepNumber());
                int cw = fm.stringWidth(numStr);
                int ch = fm.getAscent();
                g2.drawString(numStr, dotX + (dotSize - cw) / 2, dotY + (dotSize + ch) / 2 - 2);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillOval(dotX, dotY, dotSize, dotSize);
                g2.setColor(UITheme.LINE_BORDER);
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawOval(dotX, dotY, dotSize, dotSize);

                // Step number
                g2.setColor(UITheme.TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                String numStr = String.valueOf(event.getStepNumber());
                int cw = fm.stringWidth(numStr);
                int ch = fm.getAscent();
                g2.drawString(numStr, dotX + (dotSize - cw) / 2, dotY + (dotSize + ch) / 2 - 2);
            }

            g2.dispose();
        }
    }
}
