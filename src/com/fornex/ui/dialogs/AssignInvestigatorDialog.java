package com.fornex.ui.dialogs;

import com.fornex.model.Case;
import com.fornex.model.Investigator;
import com.fornex.service.CaseService;
import com.fornex.service.InvestigatorService;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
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
import javax.swing.JTextField;

/**
 * Dialog to assign or reassign an investigator to a cybercrime case.
 */
public class AssignInvestigatorDialog extends JDialog {

    private final CaseService caseService;
    private final InvestigatorService investigatorService;
    private final Case targetCase;
    private boolean assigned = false;

    private JComboBox<InvestigatorItem> cmbInvestigator;

    private static class InvestigatorItem {
        final String id;
        final String name;
        final String label;

        InvestigatorItem(String id, String name, String label) {
            this.id = id;
            this.name = name;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public AssignInvestigatorDialog(Frame parent, CaseService caseService, InvestigatorService investigatorService, Case targetCase) {
        super(parent, "Assign Investigator to Case " + targetCase.getCaseId(), true);
        this.caseService = caseService;
        this.investigatorService = investigatorService;
        this.targetCase = targetCase;

        setSize(520, 360);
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
        JLabel lblTitle = new JLabel("Assign Forensic Investigator");
        lblTitle.setFont(UIStyle.FONT_HEADER_MEDIUM);
        lblTitle.setForeground(UIStyle.CYAN_LIGHT);
        JLabel lblSub = new JLabel("Case: [" + targetCase.getCaseId() + "] " + targetCase.getCaseTitle());
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        main.add(pnlHeader, BorderLayout.NORTH);

        // Form in Card
        JPanel form = UIStyle.createCardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Current status & investigator
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        JLabel l1 = new JLabel("Current Status:");
        l1.setForeground(UIStyle.TEXT_PRIMARY);
        l1.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l1, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        JTextField txtCurStatus = new JTextField(targetCase.getStatus());
        txtCurStatus.setEditable(false);
        UIStyle.styleTextField(txtCurStatus);
        form.add(txtCurStatus, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        JLabel l2 = new JLabel("Currently Assigned:");
        l2.setForeground(UIStyle.TEXT_PRIMARY);
        l2.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l2, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        String curInv = (targetCase.getAssignedInvestigatorName() != null && !targetCase.getAssignedInvestigatorName().isEmpty())
                ? targetCase.getAssignedInvestigatorName() + " (" + targetCase.getAssignedInvestigatorId() + ")"
                : "None (Unassigned)";
        JTextField txtCurInv = new JTextField(curInv);
        txtCurInv.setEditable(false);
        UIStyle.styleTextField(txtCurInv);
        form.add(txtCurInv, gbc);

        // Select Investigator Dropdown
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        JLabel l3 = new JLabel("Assign To *:");
        l3.setForeground(UIStyle.TEXT_PRIMARY);
        l3.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l3, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        cmbInvestigator = new JComboBox<>();
        List<Investigator> list = investigatorService.getAllInvestigators();
        for (Investigator inv : list) {
            String status = inv.isAvailable() ? "Available" : "Busy";
            String label = inv.getInvestigatorId() + " - " + inv.getFullName() + " (" + inv.getSpecialization() + " | " + status + ")";
            cmbInvestigator.addItem(new InvestigatorItem(inv.getInvestigatorId(), inv.getFullName(), label));
        }
        UIStyle.styleComboBox(cmbInvestigator);
        form.add(cmbInvestigator, gbc);

        main.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setBackground(UIStyle.BG_DARK);

        JButton btnCancel = UIStyle.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());

        JButton btnAssign = UIStyle.createPrimaryButton("Confirm Assignment");
        btnAssign.addActionListener(e -> handleAssign());

        pnlBtns.add(btnCancel);
        pnlBtns.add(btnAssign);
        main.add(pnlBtns, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void handleAssign() {
        InvestigatorItem selected = (InvestigatorItem) cmbInvestigator.getSelectedItem();
        if (selected == null || selected.id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please choose an investigator.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = caseService.assignInvestigator(targetCase.getCaseId(), selected.id, selected.name);
        if (success) {
            assigned = true;
            JOptionPane.showMessageDialog(this,
                    "Investigator " + selected.name + " (" + selected.id + ") assigned successfully!\nCase status updated to 'Under Investigation'.",
                    "Assignment Complete",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to assign investigator in database.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isAssigned() {
        return assigned;
    }
}
