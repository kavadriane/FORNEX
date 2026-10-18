package com.fornex.ui.panels;

import com.fornex.model.Complaint;
import com.fornex.model.User;
import com.fornex.service.CaseService;
import com.fornex.service.ComplaintService;
import com.fornex.service.InvestigatorService;
import com.fornex.ui.dialogs.CaseCreateDialog;
import com.fornex.ui.dialogs.ComplaintDialog;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Complaint Management Module for intake, search, verification, and case conversion.
 */
public class ComplaintsPanel extends JPanel {

    private final ComplaintService complaintService;
    private final CaseService caseService;
    private final InvestigatorService investigatorService;
    private final User currentUser;
    private final Frame parentFrame;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterStatus;

    public ComplaintsPanel(Frame parentFrame, ComplaintService complaintService, CaseService caseService,
                           InvestigatorService investigatorService, User currentUser) {
        this.parentFrame = parentFrame;
        this.complaintService = complaintService;
        this.caseService = caseService;
        this.investigatorService = investigatorService;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_DARK);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 25, 20, 25));

        initUI();
        refreshTable();
    }

    private void initUI() {
        // Top Toolbar
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setBackground(UIStyle.BG_DARK);

        JPanel pnlTitle = new JPanel(new BorderLayout(0, 4));
        pnlTitle.setBackground(UIStyle.BG_DARK);

        JPanel pnlHeadingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlHeadingRow.setBackground(UIStyle.BG_DARK);

        JLabel lblHeading = new JLabel("Cyber Crime Complaints Repository");
        lblHeading.setFont(UIStyle.FONT_HEADER_LARGE);
        lblHeading.setForeground(UIStyle.CYAN_LIGHT);
        pnlHeadingRow.add(lblHeading);

        if (currentUser.canRegisterComplaints()) {
            JButton btnTopRegister = UIStyle.createPrimaryButton("+ Register New Complaint");
            btnTopRegister.setFont(UIStyle.FONT_REGULAR_BOLD);
            btnTopRegister.addActionListener(e -> {
                ComplaintDialog dlg = new ComplaintDialog(parentFrame, complaintService);
                dlg.setVisible(true);
                if (dlg.isComplaintAdded()) {
                    refreshTable();
                }
            });
            pnlHeadingRow.add(btnTopRegister);
        }

        JLabel lblSub = new JLabel("Citizen & Corporate reporting portal for cyber fraud, hacking, and harassment");
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        pnlTitle.add(pnlHeadingRow, BorderLayout.NORTH);
        pnlTitle.add(lblSub, BorderLayout.SOUTH);
        pnlTop.add(pnlTitle, BorderLayout.WEST);

        // Search & Filter bar
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlSearch.setBackground(UIStyle.BG_DARK);

        txtSearch = new JTextField(15);
        UIStyle.styleTextField(txtSearch);
        txtSearch.setToolTipText("Search by ID, name, crime type, location...");

        JButton btnSearch = UIStyle.createSecondaryButton("Search");
        btnSearch.addActionListener(e -> handleSearch());

        String[] statuses = {"All Statuses", "Pending", "Verified", "Case Created", "Rejected"};
        cmbFilterStatus = new JComboBox<>(statuses);
        UIStyle.styleComboBox(cmbFilterStatus);
        cmbFilterStatus.addActionListener(e -> refreshTable());

        JButton btnReset = UIStyle.createSecondaryButton("Reset");
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbFilterStatus.setSelectedIndex(0);
            refreshTable();
        });

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setForeground(UIStyle.TEXT_MUTED);
        lblSearch.setFont(UIStyle.FONT_REGULAR_BOLD);
        pnlSearch.add(lblSearch);
        pnlSearch.add(txtSearch);
        pnlSearch.add(btnSearch);

        JLabel lblFilter = new JLabel("Filter:");
        lblFilter.setForeground(UIStyle.TEXT_MUTED);
        lblFilter.setFont(UIStyle.FONT_REGULAR_BOLD);
        pnlSearch.add(lblFilter);
        pnlSearch.add(cmbFilterStatus);
        pnlSearch.add(btnReset);

        pnlTop.add(pnlSearch, BorderLayout.EAST);
        add(pnlTop, BorderLayout.NORTH);

        // Table
        String[] cols = {
                "Complaint ID", "Complainant Name", "Contact", "Crime Type",
                "Incident Date", "Location", "Submitted Date", "Status"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        UIStyle.styleScrollPane(sp);
        add(sp, BorderLayout.CENTER);

        // Action Buttons at Bottom with WrapLayout to prevent clipping
        JPanel pnlBottom = new JPanel(new com.fornex.util.WrapLayout(FlowLayout.LEFT, 10, 8));
        pnlBottom.setBackground(UIStyle.BG_DARK);
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));

        // 1. Register Complaint (Admin & Officer)
        if (currentUser.canRegisterComplaints()) {
            JButton btnRegister = UIStyle.createPrimaryButton("+ Register New Complaint");
            btnRegister.addActionListener(e -> {
                ComplaintDialog dlg = new ComplaintDialog(parentFrame, complaintService);
                dlg.setVisible(true);
                if (dlg.isComplaintAdded()) {
                    refreshTable();
                }
            });
            pnlBottom.add(btnRegister);
        }

        // 2. Verify Complaint (Admin only)
        if (currentUser.canVerifyComplaints()) {
            JButton btnVerify = UIStyle.createSuccessButton("Verify Selected Complaint");
            btnVerify.addActionListener(e -> handleVerifyComplaint());
            pnlBottom.add(btnVerify);
        }

        // 3. Convert to Case (Admin and Officer)
        if (currentUser.canManageCases() || "ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            JButton btnConvert = UIStyle.createButton("Convert to Official Case", UIStyle.INFO_BLUE, java.awt.Color.WHITE);
            btnConvert.addActionListener(e -> handleConvertToCase());
            pnlBottom.add(btnConvert);
        }

        // 4. View Details
        JButton btnView = UIStyle.createSecondaryButton("View Full Incident Details");
        btnView.addActionListener(e -> handleViewDetails());
        pnlBottom.add(btnView);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    private void handleSearch() {
        String keyword = txtSearch.getText().trim();
        List<Complaint> list = complaintService.searchComplaints(keyword);
        populateTable(list);
    }

    public void refreshTable() {
        List<Complaint> list = complaintService.getAllComplaints();
        String filter = (String) cmbFilterStatus.getSelectedItem();
        if (filter != null && !filter.startsWith("All")) {
            list = list.stream().filter(c -> c.getStatus().equalsIgnoreCase(filter)).toList();
        }
        populateTable(list);
    }

    private void populateTable(List<Complaint> list) {
        tableModel.setRowCount(0);
        for (Complaint c : list) {
            tableModel.addRow(new Object[]{
                    c.getComplaintId(),
                    c.getComplainantName(),
                    c.getContact(),
                    c.getComplaintType(),
                    c.getIncidentDate(),
                    c.getLocation(),
                    c.getSubmittedDate(),
                    c.getStatus()
            });
        }
    }

    private Complaint getSelectedComplaint() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a complaint row from the table.", "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        return complaintService.getComplaintById(id);
    }

    private void handleVerifyComplaint() {
        Complaint c = getSelectedComplaint();
        if (c == null) return;

        if ("Verified".equalsIgnoreCase(c.getStatus())) {
            JOptionPane.showMessageDialog(this, "Complaint is already verified.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if ("Case Created".equalsIgnoreCase(c.getStatus())) {
            JOptionPane.showMessageDialog(this, "A case has already been created for this complaint.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Verify complaint " + c.getComplaintId() + " (" + c.getComplainantName() + ")?",
                "Confirm Verification", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = complaintService.verifyComplaint(c.getComplaintId());
            if (ok) {
                JOptionPane.showMessageDialog(this, "Complaint verified successfully!", "Verified", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update complaint status.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleConvertToCase() {
        Complaint c = getSelectedComplaint();
        if (c == null) return;

        if ("Case Created".equalsIgnoreCase(c.getStatus())) {
            JOptionPane.showMessageDialog(this, "A case has already been created from this complaint.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        CaseCreateDialog dlg = new CaseCreateDialog(parentFrame, caseService, complaintService, investigatorService, c);
        dlg.setVisible(true);
        if (dlg.isCaseCreated()) {
            refreshTable();
        }
    }

    private void handleViewDetails() {
        Complaint c = getSelectedComplaint();
        if (c == null) return;

        String details = "Complaint ID: " + c.getComplaintId() + "\n" +
                "Status: " + c.getStatus() + "\n" +
                "Submitted Date: " + c.getSubmittedDate() + "\n" +
                "Complainant: " + c.getComplainantName() + "\n" +
                "Contact: " + c.getContact() + "\n" +
                "Email: " + c.getEmail() + "\n" +
                "Category: " + c.getComplaintType() + "\n" +
                "Incident Date: " + c.getIncidentDate() + "\n" +
                "Location: " + c.getLocation() + "\n\n" +
                "Detailed Incident Description:\n" + c.getDescription();

        JOptionPane.showMessageDialog(this, details, "Complaint Details - " + c.getComplaintId(), JOptionPane.INFORMATION_MESSAGE);
    }
}
