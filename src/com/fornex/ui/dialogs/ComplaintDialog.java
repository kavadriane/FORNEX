package com.fornex.ui.dialogs;

import com.fornex.model.Complaint;
import com.fornex.service.ComplaintService;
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
 * Dialog to register a new cyber crime complaint.
 */
public class ComplaintDialog extends JDialog {

    private final ComplaintService complaintService;
    private boolean complaintAdded = false;

    private JTextField txtName;
    private JTextField txtContact;
    private JTextField txtEmail;
    private JComboBox<String> cmbType;
    private JTextField txtIncidentDate;
    private JTextField txtLocation;
    private JTextArea txtDescription;

    public ComplaintDialog(Frame parent, ComplaintService complaintService) {
        super(parent, "Register New Cybercrime Complaint", true);
        this.complaintService = complaintService;

        setSize(560, 580);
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
        JLabel lblTitle = new JLabel("Cyber Crime Complaint Registration");
        lblTitle.setFont(UIStyle.FONT_HEADER_MEDIUM);
        lblTitle.setForeground(UIStyle.CYAN_LIGHT);
        JLabel lblSub = new JLabel("Official intake form for reporting online offenses and cyber fraud");
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        main.add(pnlHeader, BorderLayout.NORTH);

        // Form Fields in Card
        JPanel form = UIStyle.createCardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Complainant Name
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel l1 = new JLabel("Complainant Name *:");
        l1.setForeground(UIStyle.TEXT_PRIMARY);
        l1.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l1, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtName = new JTextField();
        UIStyle.styleTextField(txtName);
        form.add(txtName, gbc);

        // Contact Number
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel l2 = new JLabel("Contact Number *:");
        l2.setForeground(UIStyle.TEXT_PRIMARY);
        l2.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l2, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtContact = new JTextField();
        UIStyle.styleTextField(txtContact);
        form.add(txtContact, gbc);

        // Email
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel l3 = new JLabel("Email Address:");
        l3.setForeground(UIStyle.TEXT_PRIMARY);
        l3.setFont(UIStyle.FONT_REGULAR);
        form.add(l3, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtEmail = new JTextField();
        UIStyle.styleTextField(txtEmail);
        form.add(txtEmail, gbc);

        // Crime Type
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel l4 = new JLabel("Complaint Category *:");
        l4.setForeground(UIStyle.TEXT_PRIMARY);
        l4.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l4, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        String[] types = {
                "Online Fraud", "Phishing", "Identity Theft",
                "Cyber Harassment", "Hacking", "Financial Fraud",
                "Ransomware", "Data Breach", "Social Media Impersonation", "Other"
        };
        cmbType = new JComboBox<>(types);
        UIStyle.styleComboBox(cmbType);
        form.add(cmbType, gbc);

        // Incident Date
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel l5 = new JLabel("Incident Date (YYYY-MM-DD):");
        l5.setForeground(UIStyle.TEXT_PRIMARY);
        l5.setFont(UIStyle.FONT_REGULAR);
        form.add(l5, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtIncidentDate = new JTextField(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        UIStyle.styleTextField(txtIncidentDate);
        form.add(txtIncidentDate, gbc);

        // Location
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel l6 = new JLabel("Incident Location / City:");
        l6.setForeground(UIStyle.TEXT_PRIMARY);
        l6.setFont(UIStyle.FONT_REGULAR);
        form.add(l6, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtLocation = new JTextField();
        UIStyle.styleTextField(txtLocation);
        form.add(txtLocation, gbc);

        // Description
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel l7 = new JLabel("Incident Details *:");
        l7.setForeground(UIStyle.TEXT_PRIMARY);
        l7.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(l7, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtDescription = new JTextArea(4, 20);
        txtDescription.setBackground(UIStyle.BG_INPUT);
        txtDescription.setForeground(UIStyle.TEXT_PRIMARY);
        txtDescription.setCaretColor(UIStyle.CYAN_ACCENT);
        txtDescription.setFont(UIStyle.FONT_REGULAR);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane spDesc = new JScrollPane(txtDescription);
        UIStyle.styleScrollPane(spDesc);
        spDesc.setPreferredSize(new Dimension(280, 80));
        form.add(spDesc, gbc);

        main.add(form, BorderLayout.CENTER);

        // Action Buttons
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setBackground(UIStyle.BG_DARK);

        JButton btnCancel = UIStyle.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());

        JButton btnSubmit = UIStyle.createPrimaryButton("Submit Complaint");
        btnSubmit.addActionListener(e -> handleSubmit());

        pnlBtns.add(btnCancel);
        pnlBtns.add(btnSubmit);
        main.add(pnlBtns, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void handleSubmit() {
        try {
            Complaint complaint = complaintService.registerComplaint(
                    txtName.getText(),
                    txtContact.getText(),
                    txtEmail.getText(),
                    (String) cmbType.getSelectedItem(),
                    txtDescription.getText(),
                    txtIncidentDate.getText(),
                    txtLocation.getText()
            );

            complaintAdded = true;
            JOptionPane.showMessageDialog(this,
                    "Complaint registered successfully!\nGenerated ID: " + complaint.getComplaintId(),
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Submission Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isComplaintAdded() {
        return complaintAdded;
    }
}
