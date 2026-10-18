package com.fornex.ui.panels;

import com.fornex.model.Investigator;
import com.fornex.model.User;
import com.fornex.service.InvestigatorService;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Investigator Management Module tracking workload, availability, and specializations.
 */
public class InvestigatorsPanel extends JPanel {

    private final InvestigatorService investigatorService;
    private final User currentUser;
    private final Frame parentFrame;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    public InvestigatorsPanel(Frame parentFrame, InvestigatorService investigatorService, User currentUser) {
        this.parentFrame = parentFrame;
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

        JLabel lblHeading = new JLabel("Forensic Investigator Roster");
        lblHeading.setFont(UIStyle.FONT_HEADER_LARGE);
        lblHeading.setForeground(UIStyle.CYAN_LIGHT);
        pnlHeadingRow.add(lblHeading);

        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            JButton btnTopAdd = UIStyle.createPrimaryButton("+ Add New Investigator");
            btnTopAdd.setFont(UIStyle.FONT_REGULAR_BOLD);
            btnTopAdd.addActionListener(e -> showAddInvestigatorDialog());
            pnlHeadingRow.add(btnTopAdd);
        }

        JLabel lblSub = new JLabel("Cyber defense agents, forensic examiners, and active casework allocation");
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        pnlTitle.add(pnlHeadingRow, BorderLayout.NORTH);
        pnlTitle.add(lblSub, BorderLayout.SOUTH);
        pnlTop.add(pnlTitle, BorderLayout.WEST);

        // Search Bar
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlSearch.setBackground(UIStyle.BG_DARK);

        txtSearch = new JTextField(16);
        UIStyle.styleTextField(txtSearch);
        txtSearch.setToolTipText("Search by name, specialization, department...");

        JButton btnSearch = UIStyle.createSecondaryButton("Search");
        btnSearch.addActionListener(e -> handleSearch());

        JButton btnReset = UIStyle.createSecondaryButton("Reset");
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable();
        });

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setForeground(UIStyle.TEXT_MUTED);
        lblSearch.setFont(UIStyle.FONT_REGULAR_BOLD);
        pnlSearch.add(lblSearch);
        pnlSearch.add(txtSearch);
        pnlSearch.add(btnSearch);
        pnlSearch.add(btnReset);

        pnlTop.add(pnlSearch, BorderLayout.EAST);
        add(pnlTop, BorderLayout.NORTH);

        // Table
        String[] cols = {
                "Investigator ID", "Name", "Department", "Specialization",
                "Contact", "Email", "Availability", "Active Cases Workload"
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

        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            JButton btnAdd = UIStyle.createPrimaryButton("+ Add New Investigator");
            btnAdd.addActionListener(e -> showAddInvestigatorDialog());
            pnlBottom.add(btnAdd);

            JButton btnToggleAvail = UIStyle.createSecondaryButton("Toggle Availability (Available / On Duty)");
            btnToggleAvail.addActionListener(e -> handleToggleAvailability());
            pnlBottom.add(btnToggleAvail);
        }

        JButton btnRefresh = UIStyle.createSecondaryButton("Refresh Roster");
        btnRefresh.addActionListener(e -> refreshTable());
        pnlBottom.add(btnRefresh);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    private void handleSearch() {
        String kw = txtSearch.getText().trim().toLowerCase();
        List<Investigator> list = investigatorService.getAllInvestigators();
        if (!kw.isEmpty()) {
            list = list.stream().filter(inv ->
                    inv.getInvestigatorId().toLowerCase().contains(kw) ||
                    inv.getFullName().toLowerCase().contains(kw) ||
                    inv.getDepartment().toLowerCase().contains(kw) ||
                    inv.getSpecialization().toLowerCase().contains(kw)
            ).toList();
        }
        populateTable(list);
    }

    public void refreshTable() {
        List<Investigator> list = investigatorService.getAllInvestigators();
        populateTable(list);
    }

    private void populateTable(List<Investigator> list) {
        tableModel.setRowCount(0);
        for (Investigator inv : list) {
            String avail = inv.isAvailable() ? "AVAILABLE" : "ON DUTY";
            tableModel.addRow(new Object[]{
                    inv.getInvestigatorId(),
                    inv.getFullName(),
                    inv.getDepartment(),
                    inv.getSpecialization(),
                    inv.getPhone(),
                    inv.getEmail(),
                    avail,
                    inv.getAssignedCasesCount() + " Assigned"
            });
        }
    }

    private Investigator getSelectedInvestigator() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an investigator from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        return investigatorService.getInvestigatorById(id);
    }

    private void handleToggleAvailability() {
        Investigator inv = getSelectedInvestigator();
        if (inv == null) return;

        boolean ok = investigatorService.toggleAvailability(inv.getInvestigatorId(), inv.isAvailable());
        if (ok) {
            JOptionPane.showMessageDialog(this,
                    "Availability status changed for " + inv.getFullName() + " to: " + (!inv.isAvailable() ? "AVAILABLE" : "ON DUTY"),
                    "Status Updated", JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update availability in database.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddInvestigatorDialog() {
        JDialog dlg = new JDialog(parentFrame, "Enroll Forensic Investigator", true);
        dlg.setSize(500, 480);
        dlg.setLocationRelativeTo(parentFrame);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(UIStyle.BG_DARK);
        main.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Enroll Cyber Forensic Specialist");
        lblTitle.setFont(UIStyle.FONT_HEADER_MEDIUM);
        lblTitle.setForeground(UIStyle.CYAN_LIGHT);
        main.add(lblTitle, BorderLayout.NORTH);

        JPanel form = UIStyle.createCardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField();
        UIStyle.styleTextField(txtName);
        JTextField txtDept = new JTextField("Cyber Forensics Lab");
        UIStyle.styleTextField(txtDept);
        JTextField txtSpec = new JTextField("Memory & Disk Analysis");
        UIStyle.styleTextField(txtSpec);
        JTextField txtPhone = new JTextField("+91 ");
        UIStyle.styleTextField(txtPhone);
        JTextField txtEmail = new JTextField();
        UIStyle.styleTextField(txtEmail);

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        form.add(new JLabel("Full Name *:") {{ setForeground(UIStyle.TEXT_PRIMARY); setFont(UIStyle.FONT_REGULAR_BOLD); }}, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        form.add(txtName, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        form.add(new JLabel("Department *:") {{ setForeground(UIStyle.TEXT_PRIMARY); setFont(UIStyle.FONT_REGULAR_BOLD); }}, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        form.add(txtDept, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        form.add(new JLabel("Specialization *:") {{ setForeground(UIStyle.TEXT_PRIMARY); setFont(UIStyle.FONT_REGULAR_BOLD); }}, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        form.add(txtSpec, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        form.add(new JLabel("Contact No *:") {{ setForeground(UIStyle.TEXT_PRIMARY); setFont(UIStyle.FONT_REGULAR_BOLD); }}, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        form.add(txtPhone, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        form.add(new JLabel("Email Address *:") {{ setForeground(UIStyle.TEXT_PRIMARY); setFont(UIStyle.FONT_REGULAR_BOLD); }}, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        form.add(txtEmail, gbc);

        main.add(form, BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setBackground(UIStyle.BG_DARK);

        JButton btnCancel = UIStyle.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dlg.dispose());

        JButton btnSave = UIStyle.createPrimaryButton("Save Investigator");
        btnSave.addActionListener(e -> {
            try {
                Investigator inv = investigatorService.addInvestigator(
                        txtName.getText(), txtDept.getText(), txtSpec.getText(), txtPhone.getText(), txtEmail.getText()
                );
                JOptionPane.showMessageDialog(dlg, "Investigator registered: " + inv.getInvestigatorId(), "Success", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        pnlBtns.add(btnCancel);
        pnlBtns.add(btnSave);
        main.add(pnlBtns, BorderLayout.SOUTH);

        dlg.setContentPane(main);
        dlg.setVisible(true);
    }
}
