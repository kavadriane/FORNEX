package com.fornex.ui.dialogs;

import com.fornex.model.Case;
import com.fornex.model.Evidence;
import com.fornex.model.User;
import com.fornex.service.CaseService;
import com.fornex.service.EvidenceService;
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
 * Dialog to register new digital forensic evidence for a case.
 */
public class EvidenceDialog extends JDialog {

    private final EvidenceService evidenceService;
    private final CaseService caseService;
    private final User currentUser;
    private final String preselectedCaseId;
    private boolean evidenceAdded = false;

    private JComboBox<String> cmbCaseId;
    private JComboBox<String> cmbType;
    private JTextArea txtDescription;
    private JTextField txtSource;
    private JTextField txtDate;
    private JTextField txtCollectedBy;
    private JComboBox<String> cmbStatus;
    private JTextField txtRemarks;

    public EvidenceDialog(Frame parent, EvidenceService evidenceService, CaseService caseService, User currentUser, String preselectedCaseId) {
        super(parent, "Register Digital Forensic Evidence", true);
        this.evidenceService = evidenceService;
        this.caseService = caseService;
        this.currentUser = currentUser;
        this.preselectedCaseId = preselectedCaseId;

        setSize(580, 620);
        setLocationRelativeTo(parent);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(UIStyle.BG_DARK);
        main.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(UIStyle.BG_DARK);
        JLabel lblTitle = new JLabel("Log Digital Forensic Evidence");
        lblTitle.setFont(UIStyle.FONT_HEADER_MEDIUM);
        lblTitle.setForeground(UIStyle.CYAN_LIGHT);
        JLabel lblSub = new JLabel("Record electronic artifacts, hashes, network captures, and digital files");
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        main.add(pnlHeader, BorderLayout.NORTH);

        // Form in Card
        JPanel form = UIStyle.createCardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Target Case ID
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel l1 = new JLabel("Associated Case ID *:");
        l1.setForeground(UIStyle.TEXT_PRIMARY);
        l1.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l1, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        cmbCaseId = new JComboBox<>();
        List<Case> cases;
        if (currentUser != null && "INVESTIGATOR".equalsIgnoreCase(currentUser.getRole())) {
            String invId = (currentUser instanceof com.fornex.model.Investigator)
                    ? ((com.fornex.model.Investigator) currentUser).getInvestigatorId()
                    : "";
            cases = caseService.getCasesForInvestigator(invId, currentUser.getFullName());
            if (cases.isEmpty()) {
                cases = caseService.getAllCases();
            }
        } else {
            cases = caseService.getAllCases();
        }
        for (Case c : cases) {
            cmbCaseId.addItem(c.getCaseId() + " - " + c.getCaseTitle());
        }
        if (preselectedCaseId != null && !preselectedCaseId.isEmpty()) {
            for (int i = 0; i < cmbCaseId.getItemCount(); i++) {
                if (cmbCaseId.getItemAt(i).startsWith(preselectedCaseId)) {
                    cmbCaseId.setSelectedIndex(i);
                    break;
                }
            }
        }
        UIStyle.styleComboBox(cmbCaseId);
        form.add(cmbCaseId, gbc);

        // Evidence Type
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel l2 = new JLabel("Evidence Type *:");
        l2.setForeground(UIStyle.TEXT_PRIMARY);
        l2.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l2, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        String[] types = {
                "Screenshot", "Email Header / Raw MIME", "IP Address / Server Log",
                "Transaction Record", "Bank Statement", "Disk / Memory Image",
                "Mobile Extraction Report", "Encrypted File", "Malware Binary", "Document", "Other"
        };
        cmbType = new JComboBox<>(types);
        UIStyle.styleComboBox(cmbType);
        form.add(cmbType, gbc);

        // Source / Origin
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel l3 = new JLabel("Source Device / Origin *:");
        l3.setForeground(UIStyle.TEXT_PRIMARY);
        l3.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l3, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtSource = new JTextField("Victim's iPhone 13 / WhatsApp Chat");
        UIStyle.styleTextField(txtSource);
        form.add(txtSource, gbc);

        // Description
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel l4 = new JLabel("Evidence Description *:");
        l4.setForeground(UIStyle.TEXT_PRIMARY);
        l4.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l4, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtDescription = new JTextArea(3, 20);
        txtDescription.setBackground(UIStyle.BG_INPUT);
        txtDescription.setForeground(UIStyle.TEXT_PRIMARY);
        txtDescription.setCaretColor(UIStyle.CYAN_ACCENT);
        txtDescription.setFont(UIStyle.FONT_REGULAR);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane spDesc = new JScrollPane(txtDescription);
        UIStyle.styleScrollPane(spDesc);
        spDesc.setPreferredSize(new Dimension(280, 60));
        form.add(spDesc, gbc);

        // Date Collected
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel l5 = new JLabel("Date Collected:");
        l5.setForeground(UIStyle.TEXT_PRIMARY);
        l5.setFont(UIStyle.FONT_REGULAR);
        form.add(l5, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtDate = new JTextField(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        UIStyle.styleTextField(txtDate);
        form.add(txtDate, gbc);

        // Collected By
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel l6 = new JLabel("Collected By:");
        l6.setForeground(UIStyle.TEXT_PRIMARY);
        l6.setFont(UIStyle.FONT_REGULAR);
        form.add(l6, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        String collector = (currentUser != null) ? currentUser.getFullName() : "Forensic Officer";
        txtCollectedBy = new JTextField(collector);
        UIStyle.styleTextField(txtCollectedBy);
        form.add(txtCollectedBy, gbc);

        // Forensic Status
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel l7 = new JLabel("Evidence Status:");
        l7.setForeground(UIStyle.TEXT_PRIMARY);
        l7.setFont(UIStyle.FONT_REGULAR);
        form.add(l7, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        String[] statuses = {"Collected", "Under Analysis", "Verified", "Archived"};
        cmbStatus = new JComboBox<>(statuses);
        UIStyle.styleComboBox(cmbStatus);
        form.add(cmbStatus, gbc);

        // Remarks
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel l8 = new JLabel("Forensic Remarks:");
        l8.setForeground(UIStyle.TEXT_PRIMARY);
        l8.setFont(UIStyle.FONT_REGULAR);
        form.add(l8, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtRemarks = new JTextField("Hash calculated upon intake; safe storage verified.");
        UIStyle.styleTextField(txtRemarks);
        form.add(txtRemarks, gbc);

        main.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setBackground(UIStyle.BG_DARK);

        JButton btnCancel = UIStyle.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());

        JButton btnSubmit = UIStyle.createPrimaryButton("Register Evidence");
        btnSubmit.addActionListener(e -> handleAddEvidence());

        pnlBtns.add(btnCancel);
        pnlBtns.add(btnSubmit);
        main.add(pnlBtns, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void handleAddEvidence() {
        try {
            String selectedCaseItem = (String) cmbCaseId.getSelectedItem();
            if (selectedCaseItem == null || selectedCaseItem.isEmpty()) {
                throw new IllegalArgumentException("No case selected.");
            }
            String caseId = selectedCaseItem.split(" - ")[0].trim();

            Evidence ev = evidenceService.addEvidence(
                    caseId,
                    (String) cmbType.getSelectedItem(),
                    txtDescription.getText(),
                    txtSource.getText(),
                    txtDate.getText(),
                    txtCollectedBy.getText(),
                    (String) cmbStatus.getSelectedItem(),
                    txtRemarks.getText()
            );

            evidenceAdded = true;
            JOptionPane.showMessageDialog(this,
                    "Digital Evidence registered successfully!\nEvidence ID: " + ev.getEvidenceId() +
                    "\nCase ID: " + ev.getCaseId() +
                    "\nIntegrity Hash: " + ev.getHashValue(),
                    "Evidence Registered",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isEvidenceAdded() {
        return evidenceAdded;
    }
}
