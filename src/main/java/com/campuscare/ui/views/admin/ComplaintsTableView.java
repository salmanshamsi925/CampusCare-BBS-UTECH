package com.campuscare.ui.views.admin;

import com.campuscare.model.Complaint;
import com.campuscare.model.ComplaintCategory;
import com.campuscare.model.ComplaintStatus;
import com.campuscare.model.User;
import com.campuscare.service.ComplaintService;
import com.campuscare.service.CsvExportService;
import com.campuscare.ui.components.ModernButton;
import com.campuscare.ui.components.ModernTextField;
import com.campuscare.ui.components.StatusBadge;
import com.campuscare.ui.theme.UITheme;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Management Table for Administrators.
 * Features real-time search, category & status dropdown filtering,
 * custom-rendered status pills, Anonymous student privacy protection,
 * CSV export, and double-click inspection dialog.
 */
public class ComplaintsTableView extends JPanel {
    private User currentUser;
    private final ComplaintService complaintService;

    private ModernTextField txtSearch;
    private JComboBox<String> cmbCategory;
    private JComboBox<String> cmbStatus;
    private JTable complaintsTable;
    private ComplaintsTableModel tableModel;
    private JLabel lblCount;

    private final List<Complaint> displayedComplaints = new ArrayList<>();

    public ComplaintsTableView(User currentUser) {
        this.currentUser = currentUser;
        this.complaintService = ComplaintService.getInstance();

        setBackground(UITheme.BG_SURFACE);
        setLayout(new BorderLayout());

        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel container = new JPanel(new BorderLayout(0, 16));
        container.setBackground(UITheme.BG_SURFACE);
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Section: Title & Subtitle + Count
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel lblTitle = new JLabel("All University Complaints");
        lblTitle.setFont(UITheme.FONT_DISPLAY_LARGE);
        lblTitle.setForeground(UITheme.TEXT_INK);

        lblCount = new JLabel("Loading complaints...");
        lblCount.setFont(UITheme.FONT_BODY_MEDIUM);
        lblCount.setForeground(UITheme.TEXT_MUTED);

        titles.add(lblTitle);
        titles.add(Box.createVerticalStrut(3));
        titles.add(lblCount);
        topHeader.add(titles, BorderLayout.WEST);

        // Action Buttons: "Export CSV", "Delete", and "Inspect & Resolve"
        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setOpaque(false);

        ModernButton btnDelete = new ModernButton("Delete", ModernButton.Style.DANGER);
        btnDelete.addActionListener(e -> deleteSelectedComplaint());

        ModernButton btnExport = new ModernButton("Export CSV", ModernButton.Style.GHOST);
        btnExport.addActionListener(e -> exportToCsv());

        ModernButton btnInspect = new ModernButton("Inspect & Resolve", ModernButton.Style.PRIMARY);
        btnInspect.addActionListener(e -> inspectSelectedComplaint());

        actionBtns.add(btnDelete);
        actionBtns.add(btnExport);
        actionBtns.add(btnInspect);
        topHeader.add(actionBtns, BorderLayout.EAST);

        container.add(topHeader, BorderLayout.NORTH);

        // 2. Center Section: Filter Controls + JTable in Card
        JPanel centerCard = new JPanel(new BorderLayout(0, 14));
        centerCard.setBackground(Color.WHITE);
        centerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.LINE_BORDER, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        // Filter Controls Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        txtSearch = new ModernTextField("Search by ID, title, submitter, location...", 10);
        txtSearch.setPreferredSize(new Dimension(320, 38));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refreshTable();
            }
        });

        // Category dropdown
        String[] catOptions = new String[ComplaintCategory.values().length + 1];
        catOptions[0] = "All Categories";
        for (int i = 0; i < ComplaintCategory.values().length; i++) {
            catOptions[i + 1] = ComplaintCategory.values()[i].getLabel();
        }
        cmbCategory = new JComboBox<>(catOptions);
        cmbCategory.setFont(UITheme.FONT_BODY);
        cmbCategory.setPreferredSize(new Dimension(170, 38));
        cmbCategory.addActionListener(e -> refreshTable());

        // Status dropdown
        String[] statusOptions = new String[ComplaintStatus.values().length + 1];
        statusOptions[0] = "All Statuses";
        for (int i = 0; i < ComplaintStatus.values().length; i++) {
            statusOptions[i + 1] = ComplaintStatus.values()[i].getLabel();
        }
        cmbStatus = new JComboBox<>(statusOptions);
        cmbStatus.setFont(UITheme.FONT_BODY);
        cmbStatus.setPreferredSize(new Dimension(150, 38));
        cmbStatus.addActionListener(e -> refreshTable());

        filterBar.add(txtSearch);
        filterBar.add(cmbCategory);
        filterBar.add(cmbStatus);

        centerCard.add(filterBar, BorderLayout.NORTH);

        // Table Setup
        tableModel = new ComplaintsTableModel();
        complaintsTable = new JTable(tableModel);
        complaintsTable.setRowHeight(44);
        complaintsTable.setShowGrid(false);
        complaintsTable.setIntercellSpacing(new Dimension(0, 0));
        complaintsTable.setSelectionBackground(UITheme.SOFT_TEAL);
        complaintsTable.setSelectionForeground(UITheme.TEXT_INK);
        complaintsTable.setFont(UITheme.FONT_BODY);
        complaintsTable.setFillsViewportHeight(true);

        // Header Styling
        JTableHeader header = complaintsTable.getTableHeader();
        header.setFont(UITheme.FONT_SMALL_BOLD);
        header.setForeground(UITheme.TEXT_MUTED);
        header.setBackground(UITheme.BG_SURFACE);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.LINE_BORDER));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        // Column widths & renderers
        setupTableRenderers();

        // Double click to inspect
        complaintsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    inspectSelectedComplaint();
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(complaintsTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(UITheme.LINE_BORDER, 1));
        tableScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        tableScroll.getViewport().setBackground(Color.WHITE);
        centerCard.add(tableScroll, BorderLayout.CENTER);

        container.add(centerCard, BorderLayout.CENTER);

        add(container, BorderLayout.CENTER);
    }

    private void setupTableRenderers() {
        // ID Column (Bold Primary Teal)
        complaintsTable.getColumnModel().getColumn(0).setPreferredWidth(85);
        complaintsTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                lbl.setFont(UITheme.FONT_BODY_BOLD);
                lbl.setForeground(UITheme.PRIMARY_TEAL);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
                return lbl;
            }
        });

        // Title Column
        complaintsTable.getColumnModel().getColumn(1).setPreferredWidth(230);
        complaintsTable.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                lbl.setFont(UITheme.FONT_BODY_BOLD);
                lbl.setForeground(UITheme.TEXT_INK);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });

        // Category Column
        complaintsTable.getColumnModel().getColumn(2).setPreferredWidth(120);

        // Location Column
        complaintsTable.getColumnModel().getColumn(3).setPreferredWidth(160);

        // Status Column (Custom StatusBadge Renderer)
        complaintsTable.getColumnModel().getColumn(4).setPreferredWidth(110);
        complaintsTable.getColumnModel().getColumn(4).setCellRenderer((table, value, isSelected, hasFocus, row, col) -> {
            ComplaintStatus status = (ComplaintStatus) value;
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 8));
            p.setOpaque(true);
            p.setBackground(isSelected ? UITheme.SOFT_TEAL : Color.WHITE);
            p.add(new StatusBadge(status));
            return p;
        });

        // Submitter Column (ANONYMOUS PROTECTION: shows "🔒 Anonymous Student"!)
        complaintsTable.getColumnModel().getColumn(5).setPreferredWidth(160);
        complaintsTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                String text = (value != null) ? value.toString() : "";
                if (text.contains("Anonymous")) {
                    lbl.setFont(UITheme.FONT_BODY_BOLD);
                    lbl.setForeground(new Color(0x15, 0x80, 0x3D)); // green lock
                } else {
                    lbl.setFont(UITheme.FONT_BODY);
                    lbl.setForeground(UITheme.TEXT_INK);
                }
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });

        // Affected Column
        complaintsTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        complaintsTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                lbl.setFont(UITheme.FONT_BODY_BOLD);
                lbl.setForeground(UITheme.TEXT_MUTED);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                return lbl;
            }
        });
    }

    public void setUser(User user) {
        this.currentUser = user;
        refreshTable();
    }

    public void refreshTable() {
        String query = txtSearch.getText().trim();
        String selectedCatStr = (String) cmbCategory.getSelectedItem();
        ComplaintCategory cat = null;
        if (selectedCatStr != null && !selectedCatStr.equals("All Categories")) {
            cat = ComplaintCategory.fromString(selectedCatStr);
        }

        String selectedStatusStr = (String) cmbStatus.getSelectedItem();
        ComplaintStatus status = null;
        if (selectedStatusStr != null && !selectedStatusStr.equals("All Statuses")) {
            status = ComplaintStatus.fromString(selectedStatusStr);
        }

        displayedComplaints.clear();
        displayedComplaints.addAll(complaintService.filterComplaints(query, cat, status));
        tableModel.fireTableDataChanged();

        int openCount = 0;
        int closedCount = 0;
        for (Complaint c : displayedComplaints) {
            if (c.getStatus() == ComplaintStatus.RESOLVED) closedCount++;
            else openCount++;
        }
        lblCount.setText(openCount + " open · " + closedCount + " resolved (Total: " + displayedComplaints.size() + ")");
    }

    private void inspectSelectedComplaint() {
        int selectedRow = complaintsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a complaint row to inspect & resolve.", "Select Complaint", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Complaint complaint = displayedComplaints.get(selectedRow);
        Window window = SwingUtilities.getWindowAncestor(this);
        ComplaintDetailDialog dialog = new ComplaintDetailDialog(window, complaint, this::refreshTable);
        dialog.setVisible(true);
    }

    private void deleteSelectedComplaint() {
        int selectedRow = complaintsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a complaint row from the table to delete.", "Select Complaint", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Complaint complaint = displayedComplaints.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete complaint " + complaint.getId() + " (" + complaint.getTitle() + ")?\nThis action will remove the record from all university systems.",
                "Confirm Delete Complaint",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = complaintService.deleteComplaint(complaint.getId());
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Complaint " + complaint.getId() + " has been permanently deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            }
        }
    }

    private void exportToCsv() {
        if (displayedComplaints.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No complaints in current table view to export.", "Empty Table", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Complaints to CSV");
        fileChooser.setSelectedFile(new File("BBS_UTECH_CampusCare_Complaints.csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Spreadsheet (*.csv)", "csv"));

        int res = fileChooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File target = fileChooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".csv")) {
                target = new File(target.getParentFile(), target.getName() + ".csv");
            }
            try {
                boolean ok = CsvExportService.exportToCsv(displayedComplaints, target);
                if (ok) {
                    JOptionPane.showMessageDialog(this,
                            "Successfully exported " + displayedComplaints.size() + " complaints to:\n" + target.getAbsolutePath(),
                            "Export Completed",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exporting CSV: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class ComplaintsTableModel extends AbstractTableModel {
        private final String[] columns = {"ID", "Complaint Title", "Category", "Location", "Status", "Submitter", "Affected"};

        @Override
        public int getRowCount() {
            return displayedComplaints.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int col) {
            return columns[col];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Complaint c = displayedComplaints.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> c.getId();
                case 1 -> c.getTitle();
                case 2 -> c.getCategory().getLabel();
                case 3 -> c.getLocation();
                case 4 -> c.getStatus();
                case 5 -> c.getDisplaySubmitter(currentUser);
                case 6 -> c.getUpvotes() + " Affected";
                default -> "";
            };
        }
    }
}
