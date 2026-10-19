package com.fornex.ui.panels;

import com.fornex.model.Case;
import com.fornex.model.Investigator;
import com.fornex.model.User;
import com.fornex.service.CaseService;
import com.fornex.service.ComplaintService;
import com.fornex.service.EvidenceService;
import com.fornex.service.InvestigatorService;
import com.fornex.ui.dialogs.AssignInvestigatorDialog;
import com.fornex.ui.dialogs.CaseCreateDialog;
import com.fornex.ui.dialogs.CaseDetailsDialog;
import com.fornex.util.UIStyle;
import com.fornex.util.WrapLayout;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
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
 * Case Management Module for case lifecycle, priority tracking, and investigator assignment.
 */
public class CasesPanel extends JPanel {

    private final Frame parentFrame;
    private final CaseService caseService;
    private final ComplaintService complaintService;
    private final InvestigatorService investigatorService;
    private final EvidenceService evidenceService;
    private final User currentUser;
    private final Consumer<String> openReportCallback;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;
    private JComboBox<String> cmbStatusFilter;

    public CasesPanel(Frame parentFrame, CaseService caseService, ComplaintService complaintService,
                      InvestigatorService investigatorService, EvidenceService evidenceService,
                      User currentUser, Consumer<String> openReportCallback) {
        this.parentFrame = parentFrame;
        this.caseService = caseService;
        this.complaintService = complaintService;
        this.investigatorService = investigatorService;
        this.evidenceService = evidenceService;
        this.currentUser = currentUser;
        this.openReportCallback = openReportCallback;

        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        initUI();
        refreshTable();
    }

    private void initUI() {
        boolean canCreateCase = "ADMIN".equalsIgnoreCase(currentUser.getRole())
                || "OFFICER".equalsIgnoreCase(currentUser.getRole());

        // Top Toolbar
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setBackground(UIStyle.BG_DARK);

        JPanel pnlTitle = new JPanel(new BorderLayout(0, 4));
        pnlTitle.setBackground(UIStyle.BG_DARK);

        // Heading Row: Heading text + prominent "+ Add New Case" button right beside it
        JPanel pnlHeadingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlHeadingRow.setBackground(UIStyle.BG_DARK);

        JLabel lblHeading = new JLabel("Cyber Crime Case Registry");
        lblHeading.setFont(UIStyle.FONT_HEADER_LARGE);
        lblHeading.setForeground(UIStyle.CYAN_LIGHT);
        pnlHeadingRow.add(lblHeading);

        if (canCreateCase) {
            JButton btnAddNewCase = UIStyle.createPrimaryButton("+ Add New Case");
            btnAddNewCase.setFont(UIStyle.FONT_REGULAR_BOLD);
            btnAddNewCase.setToolTipText("Open form to initiate a new cyber crime investigation case");
            btnAddNewCase.addActionListener(e -> handleCreateCase());
            pnlHeadingRow.add(btnAddNewCase);
        }

        String subtitle = "INVESTIGATOR".equalsIgnoreCase(currentUser.getRole())
                ? "Active forensic casework assigned to " + currentUser.getFullName()
                : "Active cybercrime investigations, forensic assignments, and status pipeline";
        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        pnlTitle.add(pnlHeadingRow, BorderLayout.NORTH);
        pnlTitle.add(lblSub, BorderLayout.SOUTH);
        pnlTop.add(pnlTitle, BorderLayout.WEST);

        // Search & Filter Toolbar
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlSearch.setBackground(UIStyle.BG_DARK);

        txtSearch = new JTextField(14);
        UIStyle.styleTextField(txtSearch);
        txtSearch.setToolTipText("Search by Case ID, title, investigator, status...");

        JButton btnSearch = UIStyle.createSecondaryButton("Search");
        btnSearch.addActionListener(e -> handleSearch());

        String[] statuses = {"All Statuses", "Pending", "Under Investigation", "Resolved", "Closed"};
        cmbStatusFilter = new JComboBox<>(statuses);
        UIStyle.styleComboBox(cmbStatusFilter);
        cmbStatusFilter.addActionListener(e -> refreshTable());

        JButton btnReset = UIStyle.createSecondaryButton("Reset");
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbStatusFilter.setSelectedIndex(0);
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
        pnlSearch.add(cmbStatusFilter);
        pnlSearch.add(btnReset);

        pnlTop.add(pnlSearch, BorderLayout.EAST);
        add(pnlTop, BorderLayout.NORTH);

        // Cases Table
        String[] cols = {
                "Case ID", "Complaint Ref", "Case Title", "Category",
                "Assigned Investigator", "Date Opened", "Priority", "Status"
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

        // Action Toolbar with WrapLayout to guarantee buttons never get clipped
        JPanel pnlBottom = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 8));
        pnlBottom.setBackground(UIStyle.BG_DARK);
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));

        // 1. Create Case & Assign Investigator (Admin + Officer)
        if (canCreateCase) {
            JButton btnCreate = UIStyle.createPrimaryButton("+ Add New Case");
            btnCreate.setToolTipText("Open form to register a new cyber crime investigation case");
            btnCreate.addActionListener(e -> handleCreateCase());
            pnlBottom.add(btnCreate);

            JButton btnAssign = UIStyle.createSecondaryButton("Assign Investigator");
            btnAssign.setToolTipText("Assign or reassign a lead forensic investigator to the selected case");
            btnAssign.addActionListener(e -> handleAssignInvestigator());
            pnlBottom.add(btnAssign);
        }

        // 2. View Details & Evidence Dossier (All Roles)
        JButton btnDetails = UIStyle.createButton("Open Case Dossier", UIStyle.INFO_BLUE, java.awt.Color.WHITE);
        btnDetails.setToolTipText("Inspect comprehensive case dossier, linked complaint, and digital evidence vault");
        btnDetails.addActionListener(e -> handleOpenDetails());
        pnlBottom.add(btnDetails);

        // 3. Update Status (Admin, Officer, Assigned Investigator)
        JButton btnStatus = UIStyle.createSuccessButton("Update Status");
        btnStatus.setToolTipText("Change the investigation status of the selected case");
        btnStatus.addActionListener(e -> handleQuickStatusUpdate());
        pnlBottom.add(btnStatus);

        // 4. Generate Report (All Roles)
        JButton btnReport = UIStyle.createSecondaryButton("Generate Report");
        btnReport.setToolTipText("Generate and export official forensic report for the selected case");
        btnReport.addActionListener(e -> {
            Case c = getSelectedCase();
            if (c != null && openReportCallback != null) {
                openReportCallback.accept(c.getCaseId());
            }
        });
        pnlBottom.add(btnReport);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    private void handleSearch() {
        String kw = txtSearch.getText().trim();
        List<Case> list;
        if ("INVESTIGATOR".equalsIgnoreCase(currentUser.getRole())) {
            String invId = resolveInvestigatorId();
            list = caseService.getCasesForInvestigator(invId, currentUser.getFullName());
            if (!kw.isEmpty()) {
                String lk = kw.toLowerCase();
                list = list.stream().filter(c ->
                    c.getCaseId().toLowerCase().contains(lk)
                    || c.getCaseTitle().toLowerCase().contains(lk)
                    || c.getCaseType().toLowerCase().contains(lk)
                    || c.getStatus().toLowerCase().contains(lk)
                    || (c.getComplaintId() != null && c.getComplaintId().toLowerCase().contains(lk))
                ).toList();
            }
        } else {
            list = caseService.searchCases(kw);
        }
        populateTable(list);
    }

    private String resolveInvestigatorId() {
        if (currentUser instanceof Investigator) {
            String id = ((Investigator) currentUser).getInvestigatorId();
            if (id != null && !id.trim().isEmpty()) {
                return id.trim();
            }
        }
        Investigator found = investigatorService.getInvestigatorByUserId(currentUser.getId());
        if (found == null) {
            for (Investigator item : investigatorService.getAllInvestigators()) {
                if (item.getFullName().equalsIgnoreCase(currentUser.getFullName())
                        || (currentUser.getEmail() != null && item.getEmail().equalsIgnoreCase(currentUser.getEmail()))) {
                    found = item;
                    break;
                }
            }
        }
        if (found != null) {
            if (currentUser instanceof Investigator) {
                ((Investigator) currentUser).setInvestigatorId(found.getInvestigatorId());
            }
            return found.getInvestigatorId();
        }
        return "";
    }

    public void refreshTable() {
        List<Case> list;
        if ("INVESTIGATOR".equalsIgnoreCase(currentUser.getRole())) {
            String invId = resolveInvestigatorId();
            list = caseService.getCasesForInvestigator(invId, currentUser.getFullName());
        } else {
            list = caseService.getAllCases();
        }

        String filter = (String) cmbStatusFilter.getSelectedItem();
        if (filter != null && !filter.startsWith("All")) {
            list = list.stream().filter(c -> c.getStatus().equalsIgnoreCase(filter)).toList();
        }
        populateTable(list);
    }

    private void populateTable(List<Case> list) {
        tableModel.setRowCount(0);
        for (Case c : list) {
            String inv = (c.getAssignedInvestigatorName() != null && !c.getAssignedInvestigatorName().isEmpty())
                    ? c.getAssignedInvestigatorName()
                    : "Unassigned";

            String compRef = (c.getComplaintId() != null && !c.getComplaintId().trim().isEmpty())
                    ? c.getComplaintId().trim()
                    : "Direct Case";

            tableModel.addRow(new Object[]{
                    c.getCaseId(),
                    compRef,
                    c.getCaseTitle(),
                    c.getCaseType(),
                    inv,
                    c.getDateOpened(),
                    c.getPriority(),
                    c.getStatus()
            });
        }
    }

    private Case getSelectedCase() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a case from the table.", "No Case Selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        return caseService.getCaseById(id);
    }

    private void handleCreateCase() {
        CaseCreateDialog dlg = new CaseCreateDialog(parentFrame, caseService, complaintService, investigatorService, null);
        dlg.setVisible(true);
        if (dlg.isCaseCreated()) {
            refreshTable();
        }
    }

    private void handleAssignInvestigator() {
        Case c = getSelectedCase();
        if (c == null) return;

        AssignInvestigatorDialog dlg = new AssignInvestigatorDialog(parentFrame, caseService, investigatorService, c);
        dlg.setVisible(true);
        if (dlg.isAssigned()) {
            refreshTable();
        }
    }

    private void handleOpenDetails() {
        Case c = getSelectedCase();
        if (c == null) return;

        CaseDetailsDialog dlg = new CaseDetailsDialog(parentFrame, c, currentUser, caseService, complaintService, investigatorService, evidenceService);
        dlg.setVisible(true);
        refreshTable();
    }

    private void handleQuickStatusUpdate() {
        Case c = getSelectedCase();
        if (c == null) return;

        if ("INVESTIGATOR".equalsIgnoreCase(currentUser.getRole())) {
            String myInvId = resolveInvestigatorId();
            boolean isAssigned = (myInvId != null && !myInvId.isEmpty() && myInvId.equalsIgnoreCase(c.getAssignedInvestigatorId()))
                    || (c.getAssignedInvestigatorName() != null && c.getAssignedInvestigatorName().equalsIgnoreCase(currentUser.getFullName()));
            if (!isAssigned) {
                JOptionPane.showMessageDialog(this,
                        "Access Restricted: Investigators can only update the status of cases assigned to them.",
                        "Permission Denied",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String[] statuses = {"Pending", "Under Investigation", "Resolved", "Closed"};
        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select new status for Case " + c.getCaseId() + ":",
                "Update Case Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                c.getStatus()
        );

        if (selected != null && !selected.equals(c.getStatus())) {
            boolean ok = caseService.updateCaseStatus(c.getCaseId(), selected);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Case status updated to: " + selected, "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update case status in database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
