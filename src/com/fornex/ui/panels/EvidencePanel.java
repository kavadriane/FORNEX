package com.fornex.ui.panels;

import com.fornex.model.Evidence;
import com.fornex.model.User;
import com.fornex.service.CaseService;
import com.fornex.service.EvidenceService;
import com.fornex.ui.dialogs.EvidenceDialog;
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
 * Digital Evidence Management Module handling forensic artifacts, hash validation, and metadata.
 */
public class EvidencePanel extends JPanel {

    private final Frame parentFrame;
    private final EvidenceService evidenceService;
    private final CaseService caseService;
    private final User currentUser;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearchCase;
    private JComboBox<String> cmbTypeFilter;

    public EvidencePanel(Frame parentFrame, EvidenceService evidenceService, CaseService caseService, User currentUser) {
        this.parentFrame = parentFrame;
        this.evidenceService = evidenceService;
        this.caseService = caseService;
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

        JPanel pnlTitle = new JPanel(new BorderLayout());
        pnlTitle.setBackground(UIStyle.BG_DARK);
        JLabel lblHeading = new JLabel("Digital Forensic Evidence Vault");
        lblHeading.setFont(UIStyle.FONT_HEADER_LARGE);
        lblHeading.setForeground(UIStyle.CYAN_LIGHT);

        JLabel lblSub = new JLabel("Tamper-evident digital artifact registry with cryptographic hash verification");
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        pnlTitle.add(lblHeading, BorderLayout.NORTH);
        pnlTitle.add(lblSub, BorderLayout.SOUTH);
        pnlTop.add(pnlTitle, BorderLayout.WEST);
       

        // Filter / Search
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlSearch.setBackground(UIStyle.BG_DARK);

        txtSearchCase = new JTextField(12);
        UIStyle.styleTextField(txtSearchCase);
        txtSearchCase.setToolTipText("Filter by Case ID (e.g. CAS-2001)");

        JButton btnSearch = UIStyle.createSecondaryButton("Filter by Case");
        btnSearch.addActionListener(e -> {
    if (txtSearchCase.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Please enter a Case ID (e.g. CAS-2001). Use Show All to view all evidence.",
                "Case ID Required",
                JOptionPane.WARNING_MESSAGE
        );
        return;
    }
    refreshTable();
});

        String[] types = {"All Types", "Screenshot", "Email", "IP Address", "Transaction Record", "Document", "Device Information", "Other"};
        cmbTypeFilter = new JComboBox<>(types);
        UIStyle.styleComboBox(cmbTypeFilter);
        cmbTypeFilter.addActionListener(e -> refreshTable());

        JButton btnReset = UIStyle.createSecondaryButton("Show All");
        btnReset.addActionListener(e -> {
            txtSearchCase.setText("");
            cmbTypeFilter.setSelectedIndex(0);
            refreshTable();
        });

        JLabel lblCase = new JLabel("Case ID:");
        lblCase.setForeground(UIStyle.TEXT_MUTED);
        lblCase.setFont(UIStyle.FONT_REGULAR_BOLD);
        pnlSearch.add(lblCase);
        pnlSearch.add(txtSearchCase);
        pnlSearch.add(btnSearch);

        JLabel lblType = new JLabel("Type:");
        lblType.setForeground(UIStyle.TEXT_MUTED);
        lblType.setFont(UIStyle.FONT_REGULAR_BOLD);
        pnlSearch.add(lblType);
        pnlSearch.add(cmbTypeFilter);
        pnlSearch.add(btnReset);

        pnlTop.add(pnlSearch, BorderLayout.EAST);
        add(pnlTop, BorderLayout.NORTH);

        // Table
        String[] cols = {
                "Evidence ID", "Case ID", "Evidence Type", "Source / Device",
                "Date Collected", "Collected By", "Status", "Integrity Hash (SHA-256)"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        UIStyle.styleScrollPane(sp);
        add(sp, BorderLayout.CENTER);

        // Action Toolbar with WrapLayout to prevent clipping
        JPanel pnlBottom = new JPanel(new com.fornex.util.WrapLayout(FlowLayout.LEFT, 10, 8));
        pnlBottom.setBackground(UIStyle.BG_DARK);
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));

        if (currentUser.canManageEvidence() || "ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            JButton btnAdd = UIStyle.createPrimaryButton("+ Register New Evidence");
            btnAdd.addActionListener(e -> {
                EvidenceDialog dlg = new EvidenceDialog(parentFrame, evidenceService, caseService, currentUser, txtSearchCase.getText().trim());
                dlg.setVisible(true);
                if (dlg.isEvidenceAdded()) {
                    refreshTable();
                }
            });
            pnlBottom.add(btnAdd);

            JButton btnUpdateStatus = UIStyle.createSuccessButton("Update Evidence Status");
            btnUpdateStatus.addActionListener(e -> handleUpdateEvidenceStatus());
            pnlBottom.add(btnUpdateStatus);
        }

        JButton btnViewDetails = UIStyle.createSecondaryButton("View Full Evidence Metadata");
        btnViewDetails.addActionListener(e -> handleViewEvidenceDetails());
        pnlBottom.add(btnViewDetails);

        JButton btnRefresh = UIStyle.createSecondaryButton("Refresh Vault");
        btnRefresh.addActionListener(e -> refreshTable());
        pnlBottom.add(btnRefresh);

       add(pnlBottom, BorderLayout.SOUTH);
    }

    public void filterByCase(String caseId) {
        txtSearchCase.setText(caseId);
        refreshTable();
    }

    public void refreshTable() {
        String caseFilter = txtSearchCase.getText().trim();
        List<Evidence> list = caseFilter.isEmpty()
                ? evidenceService.getAllEvidence()
                : evidenceService.getEvidenceForCase(caseFilter);

        String typeFilter = (String) cmbTypeFilter.getSelectedItem();
        if (typeFilter != null && !typeFilter.startsWith("All")) {
            list = list.stream().filter(ev -> ev.getEvidenceType().equalsIgnoreCase(typeFilter)).toList();
        }

        tableModel.setRowCount(0);
        for (Evidence ev : list) {
            tableModel.addRow(new Object[]{
                    ev.getEvidenceId(),
                    ev.getCaseId(),
                    ev.getEvidenceType(),
                    ev.getSource(),
                    ev.getDateCollected(),
                    ev.getCollectedBy(),
                    ev.getEvidenceStatus(),
                    ev.getHashValue()
            });
        }
    }

    private Evidence getSelectedEvidence() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an evidence row from the table.", "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        for (Evidence ev : evidenceService.getAllEvidence()) {
            if (ev.getEvidenceId().equalsIgnoreCase(id)) {
                return ev;
            }
        }
        return null;
    }

    private void handleUpdateEvidenceStatus() {
        Evidence ev = getSelectedEvidence();
        if (ev == null) return;

        String[] statuses = {"Collected", "Under Analysis", "Verified", "Archived"};
        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select forensic status for Evidence " + ev.getEvidenceId() + ":",
                "Update Evidence Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                ev.getEvidenceStatus()
        );

        if (selected != null && !selected.equals(ev.getEvidenceStatus())) {
            boolean ok = evidenceService.updateStatus(ev.getEvidenceId(), selected);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Evidence status updated to: " + selected, "Updated", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update evidence status.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleViewEvidenceDetails() {
        Evidence ev = getSelectedEvidence();
        if (ev == null) return;

        String info = "Evidence ID: " + ev.getEvidenceId() + "\n" +
                "Case Ref: " + ev.getCaseId() + "\n" +
                "Category: " + ev.getEvidenceType() + "\n" +
                "Source / Seized From: " + ev.getSource() + "\n" +
                "Collection Date: " + ev.getDateCollected() + "\n" +
                "Collected By: " + ev.getCollectedBy() + "\n" +
                "Forensic Status: " + ev.getEvidenceStatus() + "\n\n" +
                "Cryptographic Integrity Hash (SHA-256):\n" + ev.getHashValue() + "\n\n" +
                "Description:\n" + ev.getDescription() + "\n\n" +
                "Forensic Notes & Chain of Custody Remarks:\n" + ev.getRemarks();

        JOptionPane.showMessageDialog(this, info, "Forensic Evidence File - " + ev.getEvidenceId(), JOptionPane.INFORMATION_MESSAGE);
    }
}
