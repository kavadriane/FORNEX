package com.fornex.ui;

import com.fornex.model.Investigator;
import com.fornex.model.User;
import com.fornex.service.CaseService;
import com.fornex.service.ComplaintService;
import com.fornex.service.DashboardService;
import com.fornex.service.EvidenceService;
import com.fornex.service.InvestigatorService;
import com.fornex.service.ReportService;
import com.fornex.ui.panels.CasesPanel;
import com.fornex.ui.panels.ComplaintsPanel;
import com.fornex.ui.panels.DashboardPanel;
import com.fornex.ui.panels.EvidencePanel;
import com.fornex.ui.panels.InvestigatorsPanel;
import com.fornex.ui.panels.ReportsPanel;
import com.fornex.util.DatabaseConnection;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main Application Window hosting sidebar navigation and role-based views.
 */
public class MainFrame extends JFrame {

    private final User currentUser;

    // Services
    private final ComplaintService complaintService;
    private final CaseService caseService;
    private final InvestigatorService investigatorService;
    private final EvidenceService evidenceService;
    private final DashboardService dashboardService;
    private final ReportService reportService;

    // UI Panels
    private CardLayout cardLayout;
    private JPanel cardsPanel;
    private DashboardPanel dashboardPanel;
    private ComplaintsPanel complaintsPanel;
    private CasesPanel casesPanel;
    private InvestigatorsPanel investigatorsPanel;
    private EvidencePanel evidencePanel;
    private ReportsPanel reportsPanel;

    private final List<JButton> navButtons = new ArrayList<>();

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;

        // Initialize Services
        this.complaintService = new ComplaintService();
        this.caseService = new CaseService();
        this.investigatorService = new InvestigatorService();
        this.evidenceService = new EvidenceService();
        this.dashboardService = new DashboardService();
        this.reportService = new ReportService();

        // If user is investigator, ensure investigator model details (investigatorId) are populated
        if ("INVESTIGATOR".equalsIgnoreCase(currentUser.getRole()) && currentUser instanceof Investigator) {
            Investigator inv = (Investigator) currentUser;
            if (inv.getInvestigatorId() == null || inv.getInvestigatorId().trim().isEmpty()) {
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
                    inv.setInvestigatorId(found.getInvestigatorId());
                    inv.setDepartment(found.getDepartment());
                    inv.setSpecialization(found.getSpecialization());
                    inv.setAvailable(found.isAvailable());
                    inv.setAssignedCasesCount(found.getAssignedCasesCount());
                }
            }
        }

        setTitle("FORNEX - Cyber Crime Investigation & Evidence Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_DARK);

        // 1. Top Header Banner
        root.add(createHeaderPanel(), BorderLayout.NORTH);

        // 2. Left Sidebar Navigation
        root.add(createSidebarPanel(), BorderLayout.WEST);

        // 3. Central Content Cards
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setBackground(UIStyle.BG_DARK);

        // Instantiate Panels
        dashboardPanel = new DashboardPanel(dashboardService, currentUser, this::navigateTo);
        complaintsPanel = new ComplaintsPanel(this, complaintService, caseService, investigatorService, currentUser);
        casesPanel = new CasesPanel(this, caseService, complaintService, investigatorService, evidenceService, currentUser, this::openReportForCase);
        investigatorsPanel = new InvestigatorsPanel(this, investigatorService, currentUser);
        evidencePanel = new EvidencePanel(this, evidenceService, caseService, currentUser);
        reportsPanel = new ReportsPanel(this, reportService, caseService, currentUser);

        cardsPanel.add(dashboardPanel, "Dashboard");
        cardsPanel.add(complaintsPanel, "Complaints");
        cardsPanel.add(casesPanel, "Cases");
        cardsPanel.add(investigatorsPanel, "Investigators");
        cardsPanel.add(evidencePanel, "Evidence");
        cardsPanel.add(reportsPanel, "Reports");

        root.add(cardsPanel, BorderLayout.CENTER);

        setContentPane(root);

        // Initial landing page based on role
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            navigateTo("Dashboard");
        } else if ("OFFICER".equalsIgnoreCase(currentUser.getRole())) {
            navigateTo("Complaints");
        } else {
            navigateTo("Cases");
        }
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.BG_SIDEBAR);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        // Brand & Subtitle
        JPanel pnlBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlBrand.setBackground(UIStyle.BG_SIDEBAR);

        JLabel lblLogo = new JLabel("FORNEX");
        lblLogo.setFont(UIStyle.FONT_HEADER_LARGE);
        lblLogo.setForeground(UIStyle.CYAN_LIGHT);

        JLabel lblDivider = new JLabel("|");
        lblDivider.setFont(UIStyle.FONT_HEADER_MEDIUM);
        lblDivider.setForeground(UIStyle.BORDER_COLOR);

        JLabel lblSub = new JLabel("Cyber Crime Investigation & Evidence Management System");
        lblSub.setFont(UIStyle.FONT_TITLE);
        lblSub.setForeground(UIStyle.TEXT_PRIMARY);

        pnlBrand.add(lblLogo);
        pnlBrand.add(lblDivider);
        pnlBrand.add(lblSub);

        // User badge & DB indicator on right
        JPanel pnlUser = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        pnlUser.setBackground(UIStyle.BG_SIDEBAR);

        // Database status pill
        String dbType = DatabaseConnection.getActiveDbType();
        Color dbColor = dbType.contains("MySQL") ? UIStyle.CYAN_ACCENT : UIStyle.INFO_BLUE;
        JLabel lblDbBadge = new JLabel(" DB: " + dbType + " ");
        lblDbBadge.setFont(UIStyle.FONT_SMALL);
        lblDbBadge.setForeground(Color.BLACK);
        lblDbBadge.setBackground(dbColor);
        lblDbBadge.setOpaque(true);
        lblDbBadge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        // Role badge
        Color roleColor;
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            roleColor = UIStyle.DANGER_RED;
        } else if ("OFFICER".equalsIgnoreCase(currentUser.getRole())) {
            roleColor = UIStyle.INFO_BLUE;
        } else {
            roleColor = UIStyle.SUCCESS_GREEN;
        }

        JLabel lblRoleBadge = new JLabel(" " + currentUser.getRole() + " ");
        lblRoleBadge.setFont(UIStyle.FONT_SMALL);
        lblRoleBadge.setForeground(Color.WHITE);
        lblRoleBadge.setBackground(roleColor);
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel lblUserName = new JLabel(currentUser.getFullName());
        lblUserName.setFont(UIStyle.FONT_REGULAR_BOLD);
        lblUserName.setForeground(UIStyle.TEXT_PRIMARY);

        JButton btnSwitch = UIStyle.createButton("⇄ Switch Profile", new Color(36, 56, 88), UIStyle.CYAN_LIGHT);
        btnSwitch.setFont(UIStyle.FONT_REGULAR_BOLD);
        btnSwitch.setToolTipText("Switch user profile or log out back to the authentication screen");
        btnSwitch.addActionListener(e -> handleLogout());

        pnlUser.add(lblDbBadge);
        pnlUser.add(lblUserName);
        pnlUser.add(lblRoleBadge);
        pnlUser.add(btnSwitch);

        header.add(pnlBrand, BorderLayout.WEST);
        header.add(pnlUser, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UIStyle.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIStyle.BORDER_COLOR));

        JPanel navList = new JPanel(new GridLayout(8, 1, 4, 4));
        navList.setBackground(UIStyle.BG_SIDEBAR);
        navList.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));

        // Role-based Nav items
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());
        boolean isOfficer = "OFFICER".equalsIgnoreCase(currentUser.getRole());
        boolean isInvestigator = "INVESTIGATOR".equalsIgnoreCase(currentUser.getRole());

        if (isAdmin) {
            navList.add(createNavButton("Dashboard", "Dashboard"));
        }

        if (isAdmin || isOfficer) {
            navList.add(createNavButton("Complaints", "Complaints"));
        }

        navList.add(createNavButton("Cases", "Cases"));

        if (isAdmin) {
            navList.add(createNavButton("Investigators", "Investigators"));
        }

        if (isAdmin || isInvestigator || isOfficer) {
            navList.add(createNavButton("Evidence", "Evidence"));
        }

        navList.add(createNavButton("Reports", "Reports"));

        sidebar.add(navList, BorderLayout.NORTH);

        // Logout at bottom
        JPanel pnlLogout = new JPanel(new BorderLayout());
        pnlLogout.setBackground(UIStyle.BG_SIDEBAR);
        pnlLogout.setBorder(BorderFactory.createEmptyBorder(12, 12, 15, 12));

        JButton btnLogout = UIStyle.createDangerButton("Log Out");
        btnLogout.addActionListener(e -> handleLogout());
        pnlLogout.add(btnLogout, BorderLayout.CENTER);

        sidebar.add(pnlLogout, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(UIStyle.FONT_TITLE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBackground(UIStyle.BG_SIDEBAR);
        btn.setForeground(UIStyle.TEXT_MUTED);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15),
                BorderFactory.createEmptyBorder()
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> navigateTo(cardName));
        navButtons.add(btn);
        return btn;
    }

    public void navigateTo(String cardName) {
        cardLayout.show(cardsPanel, cardName);

        // Update active nav styling
        for (JButton b : navButtons) {
            if (b.getText().equalsIgnoreCase(cardName)) {
                b.setBackground(UIStyle.BG_CARD_HOVER);
                b.setForeground(UIStyle.CYAN_LIGHT);
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, UIStyle.CYAN_ACCENT),
                        BorderFactory.createEmptyBorder(10, 11, 10, 15)
                ));
            } else {
                b.setBackground(UIStyle.BG_SIDEBAR);
                b.setForeground(UIStyle.TEXT_MUTED);
                b.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            }
        }

        // Trigger dynamic refresh on panel open
        switch (cardName) {
            case "Dashboard" -> dashboardPanel.refreshStats();
            case "Complaints" -> complaintsPanel.refreshTable();
            case "Cases" -> casesPanel.refreshTable();
            case "Investigators" -> investigatorsPanel.refreshTable();
            case "Evidence" -> evidencePanel.refreshTable();
            case "Reports" -> reportsPanel.refreshCaseList();
        }
    }

    public void openReportForCase(String caseId) {
        navigateTo("Reports");
        reportsPanel.selectCaseAndGenerate(caseId);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Do you want to switch user profile or log out of the current session?",
                "Switch Profile / Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setLocationRelativeTo(null);
            loginFrame.setVisible(true);
            loginFrame.toFront();
            loginFrame.requestFocus();
        }
    }
}
