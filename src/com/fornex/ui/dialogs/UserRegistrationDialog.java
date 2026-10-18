package com.fornex.ui.dialogs;

import com.fornex.model.User;
import com.fornex.service.AuthenticationService;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Registration Dialog for creating custom Law Enforcement accounts (Admin, Officer, Investigator).
 */
public class UserRegistrationDialog extends JDialog {

    @FunctionalInterface
    public interface RegistrationSuccessCallback {
        void onRegistered(String username, String password, String role);
    }

    private final AuthenticationService authService;
    private final RegistrationSuccessCallback callback;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JTextField txtFullName;
    private JComboBox<String> cmbRole;
    private JTextField txtEmail;
    private JTextField txtPhone;

    public UserRegistrationDialog(Frame parent, AuthenticationService authService, RegistrationSuccessCallback callback) {
        super(parent, "Register New Personnel Account - FORNEX", true);
        this.authService = authService;
        this.callback = callback;

        setSize(540, 560);
        setLocationRelativeTo(parent);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(UIStyle.BG_DARK);
        main.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Top Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(UIStyle.BG_DARK);
        JLabel lblTitle = new JLabel("Law Enforcement Account Registration");
        lblTitle.setFont(UIStyle.FONT_HEADER_MEDIUM);
        lblTitle.setForeground(UIStyle.CYAN_LIGHT);

        JLabel lblSub = new JLabel("Configure your official credentials and security clearance role");
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        main.add(pnlHeader, BorderLayout.NORTH);

        // Form Fields in Card Panel
        JPanel form = UIStyle.createCardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Assigned Role
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lRole = new JLabel("Assigned Role *:");
        lRole.setForeground(UIStyle.TEXT_CYAN);
        lRole.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(lRole, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        String[] roles = {"ADMIN", "OFFICER", "INVESTIGATOR"};
        cmbRole = new JComboBox<>(roles);
        UIStyle.styleComboBox(cmbRole);
        form.add(cmbRole, gbc);

        // Full Name
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lName = new JLabel("Full Name *:");
        lName.setForeground(UIStyle.TEXT_PRIMARY);
        lName.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(lName, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtFullName = new JTextField();
        UIStyle.styleTextField(txtFullName);
        form.add(txtFullName, gbc);

        // Username
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lUser = new JLabel("Login Username *:");
        lUser.setForeground(UIStyle.TEXT_PRIMARY);
        lUser.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(lUser, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtUsername = new JTextField();
        UIStyle.styleTextField(txtUsername);
        form.add(txtUsername, gbc);

        // Password
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lPass = new JLabel("Password *:");
        lPass.setForeground(UIStyle.TEXT_PRIMARY);
        lPass.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(lPass, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtPassword = new JPasswordField();
        txtPassword.setBackground(UIStyle.BG_INPUT);
        txtPassword.setForeground(UIStyle.TEXT_PRIMARY);
        txtPassword.setCaretColor(UIStyle.CYAN_ACCENT);
        txtPassword.setFont(UIStyle.FONT_REGULAR);
        txtPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(UIStyle.BORDER_COLOR, 1),
                javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        form.add(txtPassword, gbc);

        // Confirm Password
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lConf = new JLabel("Confirm Password *:");
        lConf.setForeground(UIStyle.TEXT_PRIMARY);
        lConf.setFont(UIStyle.FONT_REGULAR_BOLD);
        form.add(lConf, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtConfirmPassword = new JPasswordField();
        txtConfirmPassword.setBackground(UIStyle.BG_INPUT);
        txtConfirmPassword.setForeground(UIStyle.TEXT_PRIMARY);
        txtConfirmPassword.setCaretColor(UIStyle.CYAN_ACCENT);
        txtConfirmPassword.setFont(UIStyle.FONT_REGULAR);
        txtConfirmPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(UIStyle.BORDER_COLOR, 1),
                javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        form.add(txtConfirmPassword, gbc);

        // Official Email
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lEmail = new JLabel("Official Email:");
        lEmail.setForeground(UIStyle.TEXT_PRIMARY);
        lEmail.setFont(UIStyle.FONT_REGULAR);
        form.add(lEmail, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtEmail = new JTextField();
        UIStyle.styleTextField(txtEmail);
        form.add(txtEmail, gbc);

        // Contact Phone
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lPhone = new JLabel("Contact Phone:");
        lPhone.setForeground(UIStyle.TEXT_PRIMARY);
        lPhone.setFont(UIStyle.FONT_REGULAR);
        form.add(lPhone, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtPhone = new JTextField("+91 ");
        UIStyle.styleTextField(txtPhone);
        form.add(txtPhone, gbc);

        main.add(form, BorderLayout.CENTER);

        // Bottom Action Buttons
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setBackground(UIStyle.BG_DARK);

        JButton btnCancel = UIStyle.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());

        JButton btnRegister = UIStyle.createPrimaryButton("Create Account");
        btnRegister.addActionListener(e -> handleRegister());

        pnlBtns.add(btnCancel);
        pnlBtns.add(btnRegister);
        main.add(pnlBtns, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void handleRegister() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirm = new String(txtConfirmPassword.getPassword()).trim();
        String fullName = txtFullName.getText().trim();
        String role = (String) cmbRole.getSelectedItem();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields (Role, Full Name, Username, Password).", "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match. Please re-enter your password.", "Password Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authService.register(username, password, fullName, role, email, phone);

            JOptionPane.showMessageDialog(this,
                    "Account registered successfully!\n\n" +
                    "Name: " + user.getFullName() + "\n" +
                    "Username: " + user.getUsername() + "\n" +
                    "Role: " + user.getRole() + "\n\n" +
                    "You can now login with these credentials.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);

            if (callback != null) {
                callback.onRegistered(user.getUsername(), password, user.getRole());
            }

            dispose();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
