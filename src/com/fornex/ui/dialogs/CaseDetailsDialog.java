package com.fornex.ui.dialogs;

import com.fornex.model.Case;
import com.fornex.model.Complaint;
import com.fornex.model.Evidence;
import com.fornex.model.Investigator;
import com.fornex.model.User;
import com.fornex.service.CaseService;
import com.fornex.service.ComplaintService;
import com.fornex.service.EvidenceService;
import com.fornex.service.InvestigatorService;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Comprehensive Case Dossier Dialog showing case info, linked complaint, investigator, and evidence.
 */
public class CaseDetailsDialog extends JDialog {

    private final Case crimeCase;
    private final User currentUser;
    private final CaseService caseService;
    private final ComplaintService complaintService;
    private final InvestigatorService investigatorService;
    private final EvidenceService evidenceService;
    private final Frame parentFrame;

    private JComboBox<String> cmbUpdateStatus;
    private DefaultTableModel evidenceTableModel;

    public CaseDetailsDialog(Frame parent, Case crimeCase, User currentUser,
                             CaseService caseService, ComplaintService complaintService,
                             InvestigatorService investigatorService, EvidenceService evidenceService) {
        super(parent, "Case Details & Evidence Vault - " + crimeCase.getCaseId(), true);
        this.parentFrame = parent;
        this.crimeCase = crimeCase;
        this.currentUser = currentUser;
        this.caseService = caseService;
        this.complaintService = complaintService;
        this.investigatorService = investigatorService;
        this.evidenceService = evidenceService;

        setSize(780, 650);
        setLocationRelativeTo(parent);

        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(UIStyle.BG_DARK);
        main.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Top Banner
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(UIStyle.BG_DARK);
        JLabel lblTitle = new JLabel("CASE DOSSIER: " + crimeCase.getCaseId() + " - " + crimeCase.getCaseTitle());
        lblTitle.setFont(UIStyle.FONT_HEADER_MEDIUM);
        lblTitle.setForeground(UIStyle.CYAN_LIGHT);

        JLabel lblSub = new JLabel("Priority: " + crimeCase.getPriority() + " | Current Status: " + crimeCase.getStatus() + " | Opened: " + crimeCase.getDateOpened());
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        pnlTop.add(lblTitle, BorderLayout.NORTH);
        pnlTop.add(lblSub, BorderLayout.SOUTH);
        main.add(pnlTop, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UIStyle.BG_SIDEBAR);
        tabs.setForeground(Color.BLACK);
        tabs.setFont(UIStyle.FONT_TITLE);

        // Tab 1: Case & Complaint Overview
        tabs.addTab("Overview & Complaint", createOverviewPanel());

        // Tab 2: Digital Evidence Records
        tabs.addTab("Digital Evidence (" + evidenceService.getEvidenceForCase(crimeCase.getCaseId()).size() + ")", createEvidencePanel());

        main.add(tabs, BorderLayout.CENTER);

        // Bottom Controls: Status Update and Close
        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.setBackground(UIStyle.BG_DARK);

        // Quick status updater
        JPanel pnlStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlStatus.setBackground(UIStyle.BG_DARK);
        JLabel lblChangeStatus = new JLabel("Update Case Status:");
        lblChangeStatus.setFont(UIStyle.FONT_REGULAR_BOLD);
        lblChangeStatus.setForeground(UIStyle.TEXT_PRIMARY);

        String[] statuses = {"Pending", "Under Investigation", "Resolved", "Closed"};
        cmbUpdateStatus = new JComboBox<>(statuses);
        cmbUpdateStatus.setSelectedItem(crimeCase.getStatus());
        UIStyle.styleComboBox(cmbUpdateStatus);

        JButton btnSaveStatus = UIStyle.createPrimaryButton("Update Status");
        btnSaveStatus.addActionListener(e -> handleStatusUpdate());

        pnlStatus.add(lblChangeStatus);
        pnlStatus.add(cmbUpdateStatus);
        pnlStatus.add(btnSaveStatus);

        // Check investigator permissions: Investigators can only update assigned cases
        boolean canEdit = "ADMIN".equalsIgnoreCase(currentUser.getRole())
                || "OFFICER".equalsIgnoreCase(currentUser.getRole())
                || ("INVESTIGATOR".equalsIgnoreCase(currentUser.getRole()) && isAssignedToCurrentUser());
        btnSaveStatus.setEnabled(canEdit);

        // Right buttons
        JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlRight.setBackground(UIStyle.BG_DARK);

        if ("ADMIN".equalsIgnoreCase(currentUser.getRole()) || "OFFICER".equalsIgnoreCase(currentUser.getRole())) {
            JButton btnReassign = UIStyle.createSecondaryButton("Reassign Investigator");
            btnReassign.addActionListener(e -> {
                AssignInvestigatorDialog dlg = new AssignInvestigatorDialog(parentFrame, caseService, investigatorService, crimeCase);
                dlg.setVisible(true);
                if (dlg.isAssigned()) {
                    dispose();
                }
            });
            pnlRight.add(btnReassign);
        }

        JButton btnClose = UIStyle.createSecondaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        pnlRight.add(btnClose);

        pnlBottom.add(pnlStatus, BorderLayout.WEST);
        pnlBottom.add(pnlRight, BorderLayout.EAST);
        main.add(pnlBottom, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIStyle.BG_DARK);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Case Category & Priority
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.25;
        card.add(createFieldLabel("Case Category:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        card.add(createFieldValue(crimeCase.getCaseType()), gbc);

        gbc.gridx = 2; gbc.weightx = 0.25;
        card.add(createFieldLabel("Priority:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25;
        card.add(createFieldValue(crimeCase.getPriority()), gbc);

        // Assigned Investigator
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.25;
        card.add(createFieldLabel("Lead Investigator:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75; gbc.gridwidth = 3;
        String invInfo = (crimeCase.getAssignedInvestigatorName() != null && !crimeCase.getAssignedInvestigatorName().isEmpty())
                ? crimeCase.getAssignedInvestigatorName() + " (" + crimeCase.getAssignedInvestigatorId() + ")"
                : "None Assigned";
        card.add(createFieldValue(invInfo), gbc);
        gbc.gridwidth = 1;

        // Case Description
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.25;
        card.add(createFieldLabel("Case Synopsis:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75; gbc.gridwidth = 3;
        JTextArea txtDesc = new JTextArea(crimeCase.getDescription(), 3, 30);
        txtDesc.setEditable(false);
        txtDesc.setBackground(UIStyle.BG_INPUT);
        txtDesc.setForeground(UIStyle.TEXT_PRIMARY);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        card.add(new JScrollPane(txtDesc), gbc);
        gbc.gridwidth = 1;

        // Linked Complaint Section
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
        JLabel lblCompHeader = new JLabel("--- Linked Complaint Details ---");
        lblCompHeader.setFont(UIStyle.FONT_TITLE);
        lblCompHeader.setForeground(UIStyle.CYAN_LIGHT);
        card.add(lblCompHeader, gbc);
        gbc.gridwidth = 1;

        Complaint comp = null;
        if (crimeCase.getComplaintId() != null && !crimeCase.getComplaintId().isEmpty()) {
            comp = complaintService.getComplaintById(crimeCase.getComplaintId());
        }

        if (comp != null) {
            row++;
            gbc.gridx = 0; gbc.gridy = row;
            card.add(createFieldLabel("Complaint ID:"), gbc);
            gbc.gridx = 1;
            card.add(createFieldValue(comp.getComplaintId()), gbc);
            gbc.gridx = 2;
            card.add(createFieldLabel("Submitted Date:"), gbc);
            gbc.gridx = 3;
            card.add(createFieldValue(comp.getSubmittedDate()), gbc);

            row++;
            gbc.gridx = 0; gbc.gridy = row;
            card.add(createFieldLabel("Complainant:"), gbc);
            gbc.gridx = 1;
            card.add(createFieldValue(comp.getComplainantName()), gbc);
            gbc.gridx = 2;
            card.add(createFieldLabel("Contact:"), gbc);
            gbc.gridx = 3;
            card.add(createFieldValue(comp.getContact()), gbc);

            row++;
            gbc.gridx = 0; gbc.gridy = row;
            card.add(createFieldLabel("Location:"), gbc);
            gbc.gridx = 1;
            card.add(createFieldValue(comp.getLocation()), gbc);
            gbc.gridx = 2;
            card.add(createFieldLabel("Incident Date:"), gbc);
            gbc.gridx = 3;
            card.add(createFieldValue(comp.getIncidentDate()), gbc);

            row++;
            gbc.gridx = 0; gbc.gridy = row;
            card.add(createFieldLabel("Complaint Details:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 3;
            JTextArea txtCompDesc = new JTextArea(comp.getDescription(), 3, 30);
            txtCompDesc.setEditable(false);
            txtCompDesc.setBackground(UIStyle.BG_INPUT);
            txtCompDesc.setForeground(UIStyle.TEXT_PRIMARY);
            txtCompDesc.setLineWrap(true);
            txtCompDesc.setWrapStyleWord(true);
            card.add(new JScrollPane(txtCompDesc), gbc);
        } else {
            row++;
            gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
            card.add(new JLabel("No external complaint linked (Direct Case Intake)"), gbc);
        }

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createEvidencePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIStyle.BG_DARK);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] cols = {"Evidence ID", "Type", "Source / Device", "Collected Date", "Collected By", "Status", "Integrity Hash (SHA-256)"};
        evidenceTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(evidenceTableModel);
        UIStyle.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        UIStyle.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        // Actions toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        toolbar.setBackground(UIStyle.BG_DARK);

        JButton btnAddEvidence = UIStyle.createPrimaryButton("+ Add Evidence to this Case");
        btnAddEvidence.addActionListener(e -> {
            EvidenceDialog dlg = new EvidenceDialog(parentFrame, evidenceService, caseService, currentUser, crimeCase.getCaseId());
            dlg.setVisible(true);
            if (dlg.isEvidenceAdded()) {
                refreshEvidenceTable();
            }
        });

        // Permissions
        boolean canAdd = currentUser.canManageEvidence() 
                || "ADMIN".equalsIgnoreCase(currentUser.getRole())
                || "OFFICER".equalsIgnoreCase(currentUser.getRole());
        btnAddEvidence.setEnabled(canAdd);

        toolbar.add(btnAddEvidence);
        panel.add(toolbar, BorderLayout.SOUTH);

        refreshEvidenceTable();
        return panel;
    }

    private void refreshEvidenceTable() {
        evidenceTableModel.setRowCount(0);
        List<Evidence> list = evidenceService.getEvidenceForCase(crimeCase.getCaseId());
        for (Evidence ev : list) {
            evidenceTableModel.addRow(new Object[]{
                    ev.getEvidenceId(),
                    ev.getEvidenceType(),
                    ev.getSource(),
                    ev.getDateCollected(),
                    ev.getCollectedBy(),
                    ev.getEvidenceStatus(),
                    ev.getHashValue()
            });
        }
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_REGULAR_BOLD);
        l.setForeground(UIStyle.TEXT_CYAN);
        return l;
    }

    private JTextField createFieldValue(String text) {
        JTextField f = new JTextField(text != null ? text : "-");
        f.setEditable(false);
        UIStyle.styleTextField(f);
        return f;
    }

    private boolean isAssignedToCurrentUser() {
        if (currentUser instanceof Investigator) {
            Investigator inv = (Investigator) currentUser;
            if (inv.getInvestigatorId() != null && !inv.getInvestigatorId().isEmpty()
                    && crimeCase.getAssignedInvestigatorId() != null
                    && crimeCase.getAssignedInvestigatorId().equalsIgnoreCase(inv.getInvestigatorId())) {
                return true;
            }
        }
        return crimeCase.getAssignedInvestigatorName() != null
                && crimeCase.getAssignedInvestigatorName().equalsIgnoreCase(currentUser.getFullName());
    }

    private void handleStatusUpdate() {
        String newStatus = (String) cmbUpdateStatus.getSelectedItem();
        if (newStatus != null && !newStatus.equals(crimeCase.getStatus())) {
            boolean ok = caseService.updateCaseStatus(crimeCase.getCaseId(), newStatus);
            if (ok) {
                crimeCase.setStatus(newStatus);
                JOptionPane.showMessageDialog(this, "Case status updated to: " + newStatus, "Status Updated", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update case status.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
