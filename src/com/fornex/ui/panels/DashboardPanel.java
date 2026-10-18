package com.fornex.ui.panels;

import com.fornex.model.User;
import com.fornex.service.DashboardService;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Admin Dashboard Panel displaying real-time aggregated cyber investigation metrics.
 */
public class DashboardPanel extends JPanel {

    private final DashboardService dashboardService;
    private final User currentUser;
    private final Consumer<String> navigationCallback;

    private JLabel lblTotalComplaints;
    private JLabel lblPendingComplaints;
    private JLabel lblTotalCases;
    private JLabel lblActiveCases;
    private JLabel lblResolvedCases;
    private JLabel lblTotalInvestigators;
    private JLabel lblTotalEvidence;

    public DashboardPanel(DashboardService dashboardService, User currentUser, Consumer<String> navigationCallback) {
        this.dashboardService = dashboardService;
        this.currentUser = currentUser;
        this.navigationCallback = navigationCallback;

        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        initUI();
        refreshStats();
    }

    private void initUI() {
        // Top Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(UIStyle.BG_DARK);

        JPanel pnlTitle = new JPanel(new BorderLayout());
        pnlTitle.setBackground(UIStyle.BG_DARK);
        JLabel lblHeading = new JLabel("Executive Command Center");
        lblHeading.setFont(UIStyle.FONT_HEADER_LARGE);
        lblHeading.setForeground(UIStyle.CYAN_LIGHT);

        JLabel lblSub = new JLabel("Real-time telemetry and forensic workload summary for Central Cyber Crime Cell");
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        pnlTitle.add(lblHeading, BorderLayout.NORTH);
        pnlTitle.add(lblSub, BorderLayout.SOUTH);

        JButton btnRefresh = UIStyle.createSecondaryButton("Refresh Telemetry");
        btnRefresh.addActionListener(e -> refreshStats());

        pnlHeader.add(pnlTitle, BorderLayout.WEST);
        pnlHeader.add(btnRefresh, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // Grid of 7 Stat Cards
        JPanel pnlCards = new JPanel(new GridLayout(2, 4, 15, 15));
        pnlCards.setBackground(UIStyle.BG_DARK);

        // 1. Total Complaints
        lblTotalComplaints = new JLabel("0", SwingConstants.CENTER);
        pnlCards.add(createStatCard("Total Complaints", lblTotalComplaints, UIStyle.INFO_BLUE, "Complaints"));

        // 2. Pending Complaints
        lblPendingComplaints = new JLabel("0", SwingConstants.CENTER);
        pnlCards.add(createStatCard("Pending Complaints", lblPendingComplaints, UIStyle.WARNING_AMBER, "Complaints"));

        // 3. Total Cases
        lblTotalCases = new JLabel("0", SwingConstants.CENTER);
        pnlCards.add(createStatCard("Total Cases", lblTotalCases, UIStyle.CYAN_ACCENT, "Cases"));

        // 4. Active Investigations
        lblActiveCases = new JLabel("0", SwingConstants.CENTER);
        pnlCards.add(createStatCard("Active Investigations", lblActiveCases, UIStyle.CYAN_LIGHT, "Cases"));

        // 5. Resolved Cases
        lblResolvedCases = new JLabel("0", SwingConstants.CENTER);
        pnlCards.add(createStatCard("Resolved Cases", lblResolvedCases, UIStyle.SUCCESS_GREEN, "Cases"));

        // 6. Total Investigators
        lblTotalInvestigators = new JLabel("0", SwingConstants.CENTER);
        pnlCards.add(createStatCard("Forensic Investigators", lblTotalInvestigators, new Color(168, 85, 247), "Investigators"));

        // 7. Total Evidence
        lblTotalEvidence = new JLabel("0", SwingConstants.CENTER);
        pnlCards.add(createStatCard("Evidence Artifacts", lblTotalEvidence, new Color(236, 72, 153), "Evidence"));

        // 8. Quick Reports Card
        JPanel cardReports = UIStyle.createCardPanel();
        cardReports.setLayout(new BorderLayout());
        JLabel lblRepTitle = new JLabel("Case Reports", SwingConstants.CENTER);
        lblRepTitle.setFont(UIStyle.FONT_TITLE);
        lblRepTitle.setForeground(UIStyle.TEXT_CYAN);

        JButton btnOpenReports = UIStyle.createPrimaryButton("Open Dossier Vault");
        btnOpenReports.addActionListener(e -> {
            if (navigationCallback != null) navigationCallback.accept("Reports");
        });

        cardReports.add(lblRepTitle, BorderLayout.NORTH);
        cardReports.add(btnOpenReports, BorderLayout.CENTER);
        pnlCards.add(cardReports);

        add(pnlCards, BorderLayout.CENTER);

        // Bottom Workflow Quick Guide for Viva Demonstration
        JPanel pnlFooter = UIStyle.createCardPanel();
        pnlFooter.setLayout(new BorderLayout());

        JLabel lblGuideTitle = new JLabel("FORNEX CORE INVESTIGATION PIPELINE (Viva Workflow Reference):");
        lblGuideTitle.setFont(UIStyle.FONT_TITLE);
        lblGuideTitle.setForeground(UIStyle.CYAN_LIGHT);

        JLabel lblPipeline = new JLabel("<html><span style='color:#94a3b8;'>[1] Login (Admin/Officer/Investigator) &rarr; " +
                "[2] Register Complaint &rarr; [3] Verify Complaint &rarr; [4] Create Case &rarr; " +
                "[5] Assign Investigator &rarr; [6] Collect & Hash Evidence &rarr; [7] Update Status &rarr; [8] Generate Case Report</span></html>");
        lblPipeline.setFont(UIStyle.FONT_REGULAR);

        pnlFooter.add(lblGuideTitle, BorderLayout.NORTH);
        pnlFooter.add(lblPipeline, BorderLayout.CENTER);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String title, JLabel valLabel, Color accentColor, String navTarget) {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        valLabel.setFont(UIStyle.FONT_HEADER_LARGE);
        valLabel.setForeground(accentColor);

        JLabel lblClick = new JLabel("Click to View", SwingConstants.RIGHT);
        lblClick.setFont(UIStyle.FONT_SMALL);
        lblClick.setForeground(UIStyle.CYAN_ACCENT);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        card.add(lblClick, BorderLayout.SOUTH);

        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (navigationCallback != null && navTarget != null) {
                    navigationCallback.accept(navTarget);
                }
            }
        });

        return card;
    }

    public void refreshStats() {
        Map<String, Integer> stats = dashboardService.getDashboardStatistics();
        lblTotalComplaints.setText(String.valueOf(stats.getOrDefault("totalComplaints", 0)));
        lblPendingComplaints.setText(String.valueOf(stats.getOrDefault("pendingComplaints", 0)));
        lblTotalCases.setText(String.valueOf(stats.getOrDefault("totalCases", 0)));
        lblActiveCases.setText(String.valueOf(stats.getOrDefault("activeCases", 0)));
        lblResolvedCases.setText(String.valueOf(stats.getOrDefault("resolvedCases", 0)));
        lblTotalInvestigators.setText(String.valueOf(stats.getOrDefault("totalInvestigators", 0)));
        lblTotalEvidence.setText(String.valueOf(stats.getOrDefault("totalEvidence", 0)));
    }
}
