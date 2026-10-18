package com.fornex.ui.dialogs;

import com.fornex.model.Case;
import com.fornex.model.Complaint;
import com.fornex.model.Investigator;
import com.fornex.service.CaseService;
import com.fornex.service.ComplaintService;
import com.fornex.service.InvestigatorService;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Dialog to create an official cyber investigation case.
 * Can be initialized directly or from an existing verified complaint.
 */
public class CaseCreateDialog extends JDialog {

    private final CaseService caseService;
    private final ComplaintService complaintService;
    private final InvestigatorService investigatorService;
    private final Complaint linkedComplaint;
    private boolean caseCreated = false;

    private JComboBox<String> cmbComplaintRef;
    private JTextField txtTitle;
    private JComboBox<String> cmbType;
    private JComboBox<String> cmbPriority;
    private JComboBox<InvestigatorItem> cmbInvestigator;
    private JComboBox<String> cmbStatus;
    private JTextField txtDateOpened;
    private JTextArea txtDescription;
    private JButton btnSubmit;

    public static class InvestigatorItem {
        public final String id;
        public final String name;
        public final String label;

        public InvestigatorItem(String id, String name, String label) {
            this.id = id;
            this.name = name;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public CaseCreateDialog(Frame parent, CaseService caseService, ComplaintService complaintService, InvestigatorService investigatorService, Complaint complaint) {
        super(parent, "Initiate New Investigation Case", true);
        this.caseService = caseService;
        this.complaintService = complaintService;
        this.investigatorService = investigatorService;
        this.linkedComplaint = complaint;

        setSize(640, 660);
        setMinimumSize(new Dimension(580, 520));
        setLocationRelativeTo(parent);
        setResizable(true);

        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(UIStyle.BG_DARK);
        main.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 3));
        pnlHeader.setBackground(UIStyle.BG_DARK);
        JLabel lblTitle = new JLabel("Create Official Cyber Crime Case");
        lblTitle.setFont(UIStyle.FONT_HEADER_MEDIUM);
        lblTitle.setForeground(UIStyle.CYAN_LIGHT);
        JLabel lblSub = new JLabel(linkedComplaint != null
                ? "Converting Verified Complaint [" + linkedComplaint.getComplaintId() + "] into an official investigation case"
                : "Registering a new investigation case in the forensic database");
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        main.add(pnlHeader, BorderLayout.NORTH);

        // Form Fields in Card
        JPanel form = UIStyle.createCardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // 1. Linked Complaint Reference
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.32;
        JLabel l0 = new JLabel("Complaint Reference:");
        l0.setForeground(UIStyle.TEXT_CYAN);
        l0.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l0, gbc);

        gbc.gridx = 1; gbc.weightx = 0.68;
        if (linkedComplaint != null) {
            JTextField txtFixed = new JTextField(linkedComplaint.getComplaintId() + " - " + linkedComplaint.getComplainantName() + " (" + linkedComplaint.getComplaintType() + ")");
            txtFixed.setEditable(false);
            UIStyle.styleTextField(txtFixed);
            form.add(txtFixed, gbc);
            cmbComplaintRef = null;
        } else {
            cmbComplaintRef = new JComboBox<>();
            cmbComplaintRef.addItem("-- None (Direct Case Intake) --");
            List<Complaint> complaints = complaintService.getAllComplaints();
            for (Complaint comp : complaints) {
                cmbComplaintRef.addItem(comp.getComplaintId() + " | " + comp.getComplainantName() + " | " + comp.getComplaintType() + " [" + comp.getStatus() + "]");
            }
            UIStyle.styleComboBox(cmbComplaintRef);

            // Auto-populate when selecting a complaint
            cmbComplaintRef.addActionListener(e -> {
                String sel = (String) cmbComplaintRef.getSelectedItem();
                if (sel != null && !sel.startsWith("--")) {
                    String compId = sel.split(" \\| ")[0].trim();
                    Complaint c = complaintService.getComplaintById(compId);
                    if (c != null) {
                        if (txtTitle.getText().trim().isEmpty() || txtTitle.getText().contains(" - ")) {
                            txtTitle.setText(c.getComplaintType() + " - " + c.getComplainantName());
                        }
                        if (cmbType != null) {
                            for (int i = 0; i < cmbType.getItemCount(); i++) {
                                if (cmbType.getItemAt(i).equalsIgnoreCase(c.getComplaintType())) {
                                    cmbType.setSelectedIndex(i);
                                    break;
                                }
                            }
                        }
                        if (txtDescription != null && txtDescription.getText().trim().isEmpty()) {
                            txtDescription.setText(c.getDescription());
                        }
                    }
                }
            });

            form.add(cmbComplaintRef, gbc);
        }

        // 2. Case Title
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.32;
        JLabel l1 = new JLabel("Case Title / Subject *:");
        l1.setForeground(UIStyle.TEXT_PRIMARY);
        l1.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l1, gbc);

        gbc.gridx = 1; gbc.weightx = 0.68;
        String defaultTitle = linkedComplaint != null
                ? linkedComplaint.getComplaintType() + " - " + linkedComplaint.getComplainantName()
                : "";
        txtTitle = new JTextField(defaultTitle);
        UIStyle.styleTextField(txtTitle);
        form.add(txtTitle, gbc);

        // 3. Case Category
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.32;
        JLabel l2 = new JLabel("Case Category *:");
        l2.setForeground(UIStyle.TEXT_PRIMARY);
        l2.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l2, gbc);

        gbc.gridx = 1; gbc.weightx = 0.68;
        String[] types = {
                "Financial Fraud", "Online Fraud", "Phishing", "Identity Theft",
                "Cyber Harassment", "Hacking", "Ransomware Syndicate", "Data Exfiltration", "Other"
        };
        cmbType = new JComboBox<>(types);
        if (linkedComplaint != null) {
            for (String t : types) {
                if (t.equalsIgnoreCase(linkedComplaint.getComplaintType())) {
                    cmbType.setSelectedItem(t);
                    break;
                }
            }
        }
        UIStyle.styleComboBox(cmbType);
        form.add(cmbType, gbc);

        // 4. Priority
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.32;
        JLabel l3 = new JLabel("Investigation Priority *:");
        l3.setForeground(UIStyle.TEXT_PRIMARY);
        l3.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l3, gbc);

        gbc.gridx = 1; gbc.weightx = 0.68;
        String[] priorities = {"Low", "Medium", "High", "Critical"};
        cmbPriority = new JComboBox<>(priorities);
        cmbPriority.setSelectedItem("High");
        UIStyle.styleComboBox(cmbPriority);
        form.add(cmbPriority, gbc);

        // 5. Assign Investigator
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.32;
        JLabel l4 = new JLabel("Assign Investigator:");
        l4.setForeground(UIStyle.TEXT_PRIMARY);
        l4.setFont(UIStyle.FONT_REGULAR);
        form.add(l4, gbc);

        gbc.gridx = 1; gbc.weightx = 0.68;
        cmbInvestigator = new JComboBox<>();
        cmbInvestigator.addItem(new InvestigatorItem("", "", "-- Assign Later (Pending) --"));
        List<Investigator> investigators = investigatorService.getAllInvestigators();
        for (Investigator inv : investigators) {
            String status = inv.isAvailable() ? "Available" : "Busy";
            String label = inv.getInvestigatorId() + " - " + inv.getFullName() + " (" + inv.getSpecialization() + " | " + status + " | Cases: " + inv.getAssignedCasesCount() + ")";
            cmbInvestigator.addItem(new InvestigatorItem(inv.getInvestigatorId(), inv.getFullName(), label));
        }
        UIStyle.styleComboBox(cmbInvestigator);
        form.add(cmbInvestigator, gbc);

        // 6. Case Status
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.32;
        JLabel lStatus = new JLabel("Initial Case Status *:");
        lStatus.setForeground(UIStyle.TEXT_PRIMARY);
        lStatus.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(lStatus, gbc);

        gbc.gridx = 1; gbc.weightx = 0.68;
        String[] statuses = {"Pending", "Under Investigation", "Resolved", "Closed"};
        cmbStatus = new JComboBox<>(statuses);
        cmbStatus.setSelectedItem("Pending");
        UIStyle.styleComboBox(cmbStatus);
        form.add(cmbStatus, gbc);

        // Sync status when investigator selected
        cmbInvestigator.addActionListener(e -> {
            InvestigatorItem sel = (InvestigatorItem) cmbInvestigator.getSelectedItem();
            if (sel != null && !sel.id.isEmpty()) {
                if ("Pending".equalsIgnoreCase((String) cmbStatus.getSelectedItem())) {
                    cmbStatus.setSelectedItem("Under Investigation");
                }
            }
        });

        // 7. Date Opened
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.32;
        JLabel lDate = new JLabel("Date Opened (YYYY-MM-DD):");
        lDate.setForeground(UIStyle.TEXT_PRIMARY);
        lDate.setFont(UIStyle.FONT_REGULAR);
        form.add(lDate, gbc);

        gbc.gridx = 1; gbc.weightx = 0.68;
        txtDateOpened = new JTextField(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        txtDateOpened.setEditable(false);
        UIStyle.styleTextField(txtDateOpened);
        form.add(txtDateOpened, gbc);

        // 8. Description
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.32;
        JLabel l5 = new JLabel("Case Synopsis / Scope:");
        l5.setForeground(UIStyle.TEXT_PRIMARY);
        l5.setFont(UIStyle.FONT_REGULAR);
        form.add(l5, gbc);

        gbc.gridx = 1; gbc.weightx = 0.68;
        String defaultDesc = linkedComplaint != null ? linkedComplaint.getDescription() : "";
        txtDescription = new JTextArea(defaultDesc, 3, 20);
        txtDescription.setBackground(UIStyle.BG_INPUT);
        txtDescription.setForeground(UIStyle.TEXT_PRIMARY);
        txtDescription.setCaretColor(UIStyle.CYAN_ACCENT);
        txtDescription.setFont(UIStyle.FONT_REGULAR);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane spDesc = new JScrollPane(txtDescription);
        UIStyle.styleScrollPane(spDesc);
        spDesc.setPreferredSize(new Dimension(280, 65));
        form.add(spDesc, gbc);

        JScrollPane spForm = new JScrollPane(form);
        spForm.setBorder(null);
        spForm.setBackground(UIStyle.BG_DARK);
        spForm.getViewport().setBackground(UIStyle.BG_DARK);
        main.add(spForm, BorderLayout.CENTER);

        // Action Buttons
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setBackground(UIStyle.BG_DARK);
        pnlBtns.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));

        JButton btnCancel = UIStyle.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());

        btnSubmit = UIStyle.createPrimaryButton("Save Case");
        btnSubmit.addActionListener(e -> handleCreate());

        pnlBtns.add(btnCancel);
        pnlBtns.add(btnSubmit);
        main.add(pnlBtns, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void handleCreate() {
        if (caseCreated) return;

        try {
            InvestigatorItem selected = (InvestigatorItem) cmbInvestigator.getSelectedItem();
            String invId = (selected != null) ? selected.id : "";
            String invName = (selected != null) ? selected.name : "";

            String compId = "";
            if (linkedComplaint != null) {
                compId = linkedComplaint.getComplaintId();
            } else if (cmbComplaintRef != null) {
                String sel = (String) cmbComplaintRef.getSelectedItem();
                if (sel != null && !sel.startsWith("--")) {
                    compId = sel.split(" \\| ")[0].trim();
                }
            }

            String title = txtTitle.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Case title is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                txtTitle.requestFocus();
                return;
            }

            String category = (String) cmbType.getSelectedItem();
            String priority = (String) cmbPriority.getSelectedItem();
            String status = (String) cmbStatus.getSelectedItem();
            String description = txtDescription.getText().trim();

            btnSubmit.setEnabled(false);

            Case c = caseService.createCase(
                    compId,
                    title,
                    category,
                    description,
                    priority,
                    status,
                    invId,
                    invName
            );

            caseCreated = true;
            JOptionPane.showMessageDialog(this,
                    "Investigation Case created and saved successfully!\n\n" +
                    "Case ID: " + c.getCaseId() + "\n" +
                    "Linked Complaint: " + (compId.isEmpty() ? "None (Direct Case)" : compId) + "\n" +
                    "Title: " + c.getCaseTitle() + "\n" +
                    "Category: " + c.getCaseType() + "\n" +
                    "Priority: " + c.getPriority() + "\n" +
                    "Status: " + c.getStatus() + "\n" +
                    (invName.isEmpty() ? "Assigned Investigator: None (Unassigned)" : "Assigned Investigator: " + invName + " (" + invId + ")"),
                    "Case Created Successfully",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            btnSubmit.setEnabled(true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            btnSubmit.setEnabled(true);
            JOptionPane.showMessageDialog(this, "Error saving case: " + ex.getMessage(), "Creation Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isCaseCreated() {
        return caseCreated;
    }
}
