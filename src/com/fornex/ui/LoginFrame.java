package com.fornex.ui;

import com.fornex.model.User;
import com.fornex.service.AuthenticationService;
import com.fornex.ui.dialogs.UserRegistrationDialog;
import com.fornex.util.DatabaseConnection;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * High-Security Authentication Portal for FORNEX System.
 */
public class LoginFrame extends JFrame {

    private final AuthenticationService authService;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JLabel lblStatus;

    public LoginFrame() {
        this.authService = new AuthenticationService();

        setTitle("FORNEX - Secure Law Enforcement Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(540, 670);
        setResizable(false);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(UIStyle.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // 1. Header with branding
        JPanel pnlHeader = new JPanel(new BorderLayout(5, 5));
        pnlHeader.setBackground(UIStyle.BG_DARK);

        JLabel lblLogo = new JLabel("FORNEX", SwingConstants.CENTER);
        lblLogo.setFont(UIStyle.FONT_HEADER_LARGE);
        lblLogo.setForeground(UIStyle.CYAN_LIGHT);

        JLabel lblSub = new JLabel("Cyber Crime Investigation & Evidence Management System", SwingConstants.CENTER);
        lblSub.setFont(UIStyle.FONT_REGULAR_BOLD);
        lblSub.setForeground(UIStyle.TEXT_PRIMARY);

        JLabel lblBadge = new JLabel("Authorized Law Enforcement Personnel Only", SwingConstants.CENTER);
        lblBadge.setFont(UIStyle.FONT_SMALL);
        lblBadge.setForeground(UIStyle.WARNING_AMBER);

        pnlHeader.add(lblLogo, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.CENTER);
        pnlHeader.add(lblBadge, BorderLayout.SOUTH);
        root.add(pnlHeader, BorderLayout.NORTH);

        // 2. Center Card with Login Form
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Role Selector
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lRole = new JLabel("Select Role *:");
        lRole.setFont(UIStyle.FONT_REGULAR_BOLD);
        lRole.setForeground(UIStyle.TEXT_CYAN);
        card.add(lRole, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        String[] roles = {"ADMIN", "OFFICER", "INVESTIGATOR"};
        cmbRole = new JComboBox<>(roles);
        UIStyle.styleComboBox(cmbRole);
        card.add(cmbRole, gbc);

        // Username
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lUser = new JLabel("Username *:");
        lUser.setFont(UIStyle.FONT_REGULAR_BOLD);
        lUser.setForeground(UIStyle.TEXT_PRIMARY);
        card.add(lUser, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtUsername = new JTextField("admin");
        UIStyle.styleTextField(txtUsername);
        card.add(txtUsername, gbc);
        txtUsername.addActionListener(e -> handleLogin());

        // Password
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lPass = new JLabel("Password *:");
        lPass.setFont(UIStyle.FONT_REGULAR_BOLD);
        lPass.setForeground(UIStyle.TEXT_PRIMARY);
        card.add(lPass, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        txtPassword = new JPasswordField("admin123");
        txtPassword.setBackground(UIStyle.BG_INPUT);
        txtPassword.setForeground(UIStyle.TEXT_PRIMARY);
        txtPassword.setCaretColor(UIStyle.CYAN_ACCENT);
        txtPassword.setFont(UIStyle.FONT_REGULAR);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        card.add(txtPassword, gbc);
        txtPassword.addActionListener(e -> handleLogin());

        // Status Feedback Message
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        lblStatus = new JLabel("Enter credentials to unlock forensic terminal", SwingConstants.CENTER);
        lblStatus.setFont(UIStyle.FONT_SMALL);
        lblStatus.setForeground(UIStyle.TEXT_MUTED);
        card.add(lblStatus, gbc);

        // Buttons: Login and Clear
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JPanel pnlFormBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        pnlFormBtns.setBackground(UIStyle.BG_CARD);

        JButton btnLogin = UIStyle.createPrimaryButton("Login to System");
        btnLogin.addActionListener(e -> handleLogin());

        JButton btnClear = UIStyle.createSecondaryButton("Clear");
        btnClear.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            lblStatus.setText("Fields cleared.");
            lblStatus.setForeground(UIStyle.TEXT_MUTED);
        });

        pnlFormBtns.add(btnLogin);
        pnlFormBtns.add(btnClear);
        card.add(pnlFormBtns, gbc);

        // Register New Personnel Button
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JButton btnRegister = UIStyle.createButton("+ Register New Personnel / Custom Account", new Color(15, 76, 129), UIStyle.CYAN_LIGHT);
        btnRegister.setFont(UIStyle.FONT_REGULAR_BOLD);
        btnRegister.setToolTipText("Create a new Law Enforcement account with Admin, Officer, or Investigator role");
        btnRegister.addActionListener(e -> showRegisterDialog());
        card.add(btnRegister, gbc);

        // Quick Viva Demo Fill Buttons
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JPanel pnlQuick = new JPanel(new BorderLayout(5, 5));
        pnlQuick.setBackground(UIStyle.BG_CARD);
        pnlQuick.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 0, 0, 0)
        ));

        JLabel lblQuick = new JLabel("Evaluation Demo Presets (1-Click Fill):", SwingConstants.CENTER);
        lblQuick.setFont(UIStyle.FONT_SMALL);
        lblQuick.setForeground(UIStyle.CYAN_LIGHT);
        pnlQuick.add(lblQuick, BorderLayout.NORTH);

        JPanel pnlPresetBtns = new JPanel(new GridLayout(1, 3, 6, 0));
        pnlPresetBtns.setBackground(UIStyle.BG_CARD);

        JButton btnDemoAdmin = UIStyle.createSecondaryButton("Admin");
        btnDemoAdmin.setFont(UIStyle.FONT_SMALL);
        btnDemoAdmin.addActionListener(e -> fillPreset("admin", "admin123", "ADMIN"));

        JButton btnDemoOfficer = UIStyle.createSecondaryButton("Officer");
        btnDemoOfficer.setFont(UIStyle.FONT_SMALL);
        btnDemoOfficer.addActionListener(e -> fillPreset("officer", "officer123", "OFFICER"));

        JButton btnDemoInv = UIStyle.createSecondaryButton("Investigator");
        btnDemoInv.setFont(UIStyle.FONT_SMALL);
        btnDemoInv.addActionListener(e -> fillPreset("investigator", "investigator123", "INVESTIGATOR"));

        pnlPresetBtns.add(btnDemoAdmin);
        pnlPresetBtns.add(btnDemoOfficer);
        pnlPresetBtns.add(btnDemoInv);
        pnlQuick.add(pnlPresetBtns, BorderLayout.CENTER);

        card.add(pnlQuick, gbc);

        root.add(card, BorderLayout.CENTER);

        // 3. Database Info Footer
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(UIStyle.BG_DARK);

        String dbStatus = DatabaseConnection.getConnectionStatusMessage();
        JLabel lblDb = new JLabel("Database Engine: " + dbStatus, SwingConstants.CENTER);
        lblDb.setFont(UIStyle.FONT_SMALL);
        lblDb.setForeground(UIStyle.TEXT_MUTED);

        pnlFooter.add(lblDb, BorderLayout.CENTER);
        root.add(pnlFooter, BorderLayout.SOUTH);

        // Enter key activates login
        getRootPane().setDefaultButton(btnLogin);

        setContentPane(root);
    }

    private void showRegisterDialog() {
        UserRegistrationDialog dlg = new UserRegistrationDialog(this, authService, (u, p, r) -> {
            fillPreset(u, p, r);
            lblStatus.setText("Registered " + u + " (" + r + "). Click 'Login' to enter.");
            lblStatus.setForeground(UIStyle.SUCCESS_GREEN);
        });
        dlg.setVisible(true);
    }

    private void fillPreset(String username, String password, String role) {
        txtUsername.setText(username);
        txtPassword.setText(password);
        cmbRole.setSelectedItem(role);
        lblStatus.setText("Filled credentials for: " + role);
        lblStatus.setForeground(UIStyle.CYAN_ACCENT);
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String role = (String) cmbRole.getSelectedItem();

        try {
            User user = authService.login(username, password, role);

            lblStatus.setText("Login verified. Launching command console...");
            lblStatus.setForeground(UIStyle.SUCCESS_GREEN);

            // Open MainFrame and close LoginFrame
            dispose();
            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);

        } catch (IllegalArgumentException ex) {
            lblStatus.setText(ex.getMessage());
            lblStatus.setForeground(UIStyle.DANGER_RED);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Authentication Failed", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            lblStatus.setText("Database Connection Error");
            lblStatus.setForeground(UIStyle.DANGER_RED);
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage() +
                    "\nPlease ensure MySQL is running or SQLite driver is present.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
