package com.campuscare.ui.components;

import com.campuscare.model.Role;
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
 * Chip selector for user roles (Student, Teacher, Admin),
 * exactly matching the mockup login screen design.
 */
public class RoleChipGroup extends JPanel {
    private final List<RoleChip> chips = new ArrayList<>();
    private Role selectedRole = Role.STUDENT;
    private Consumer<Role> onRoleChanged;

    public RoleChipGroup() {
        this(Role.STUDENT);
    }

    public RoleChipGroup(Role initialRole) {
        this.selectedRole = initialRole;
        setLayout(new GridLayout(1, 3, 8, 0));
        setOpaque(false);

        for (Role r : Role.values()) {
            RoleChip chip = new RoleChip(r);
            chips.add(chip);
            add(chip);
        }
        updateSelection();
    }

    public void setOnRoleChanged(Consumer<Role> listener) {
        this.onRoleChanged = listener;
    }

    public Role getSelectedRole() {
        return selectedRole;
    }

    public void setSelectedRole(Role role) {
        this.selectedRole = role;
        updateSelection();
        if (onRoleChanged != null) {
            onRoleChanged.accept(role);
        }
    }

    private void updateSelection() {
        for (RoleChip chip : chips) {
            chip.setSelected(chip.role == selectedRole);
        }
        repaint();
    }

    private class RoleChip extends JComponent {
        private final Role role;
        private boolean selected = false;
        private boolean hovered = false;

        public RoleChip(Role role) {
            this.role = role;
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
                    setSelectedRole(role);
                }
            });
        }

        public void setSelected(boolean sel) {
            this.selected = sel;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(110, 36);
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
                bg = new Color(0xF1, 0xF5, 0xF9);
                border = UITheme.LINE_BORDER;
                text = UITheme.TEXT_MUTED;
            }

            // Rounded tab background
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);

            // Border
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

            // Text
            g2.setColor(text);
            g2.setFont(selected ? UITheme.FONT_BODY_BOLD : UITheme.FONT_BODY_MEDIUM);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(role.getDisplayName());
            int th = fm.getAscent();
            int x = (w - tw) / 2;
            int y = (h + th) / 2 - 2;
            g2.drawString(role.getDisplayName(), x, y);

            g2.dispose();
        }
    }
}
