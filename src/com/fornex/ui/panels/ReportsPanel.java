package com.fornex.ui.panels;

import com.fornex.model.Case;
import com.fornex.model.CaseReport;
import com.fornex.model.User;
import com.fornex.service.CaseService;
import com.fornex.service.ReportService;
import com.fornex.util.UIStyle;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Report Generation Module formatting full law enforcement investigation dossiers.
 */
public class ReportsPanel extends JPanel {

    private final ReportService reportService;
    private final CaseService caseService;
    private final User currentUser;
    private final Frame parentFrame;

    private JComboBox<String> cmbCases;
    private JTextArea txtReportPreview;
    private CaseReport currentReport;

    public ReportsPanel(Frame parentFrame, ReportService reportService, CaseService caseService, User currentUser) {
        this.parentFrame = parentFrame;
        this.reportService = reportService;
        this.caseService = caseService;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_DARK);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 25, 20, 25));

        initUI();
        refreshCaseList();
    }

    private void initUI() {
        // Top Toolbar
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setBackground(UIStyle.BG_DARK);

        JPanel pnlTitle = new JPanel(new BorderLayout());
        pnlTitle.setBackground(UIStyle.BG_DARK);
        JLabel lblHeading = new JLabel("Official Forensic Dossier & Reports");
        lblHeading.setFont(UIStyle.FONT_HEADER_LARGE);
        lblHeading.setForeground(UIStyle.CYAN_LIGHT);

        JLabel lblSub = new JLabel("Generate, inspect, and export comprehensive law enforcement case dossiers");
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        pnlTitle.add(lblHeading, BorderLayout.NORTH);
        pnlTitle.add(lblSub, BorderLayout.SOUTH);
        pnlTop.add(pnlTitle, BorderLayout.WEST);

        // Selector Bar
        JPanel pnlSelect = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlSelect.setBackground(UIStyle.BG_DARK);

        cmbCases = new JComboBox<>();
        cmbCases.setPreferredSize(new java.awt.Dimension(280, 32));
        UIStyle.styleComboBox(cmbCases);

        JButton btnGenerate = UIStyle.createPrimaryButton("Generate Dossier");
        btnGenerate.addActionListener(e -> handleGenerate());

        JLabel lblSel = new JLabel("Select Case:");
        lblSel.setForeground(UIStyle.TEXT_MUTED);
        lblSel.setFont(UIStyle.FONT_REGULAR_BOLD);
        pnlSelect.add(lblSel);
        pnlSelect.add(cmbCases);
        pnlSelect.add(btnGenerate);

        pnlTop.add(pnlSelect, BorderLayout.EAST);
        add(pnlTop, BorderLayout.NORTH);

        // Main Report Preview Area
        txtReportPreview = new JTextArea();
        txtReportPreview.setEditable(false);
        txtReportPreview.setBackground(UIStyle.BG_CARD);
        txtReportPreview.setForeground(UIStyle.TEXT_PRIMARY);
        txtReportPreview.setCaretColor(UIStyle.CYAN_ACCENT);
        txtReportPreview.setFont(UIStyle.FONT_MONO);
        txtReportPreview.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane sp = new JScrollPane(txtReportPreview);
        UIStyle.styleScrollPane(sp);
        add(sp, BorderLayout.CENTER);

        // Bottom Action Toolbar with WrapLayout to prevent clipping
        JPanel pnlBottom = new JPanel(new com.fornex.util.WrapLayout(FlowLayout.RIGHT, 10, 8));
        pnlBottom.setBackground(UIStyle.BG_DARK);
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));

        JButton btnExport = UIStyle.createSuccessButton("Export Report to Text File (.txt)");
        btnExport.addActionListener(e -> handleExport());

        JButton btnPrint = UIStyle.createSecondaryButton("Print Dossier");
        btnPrint.addActionListener(e -> handlePrint());

        pnlBottom.add(btnPrint);
        pnlBottom.add(btnExport);
        add(pnlBottom, BorderLayout.SOUTH);
    }

    public void selectCaseAndGenerate(String caseId) {
        refreshCaseList();
        for (int i = 0; i < cmbCases.getItemCount(); i++) {
            if (cmbCases.getItemAt(i).startsWith(caseId)) {
                cmbCases.setSelectedIndex(i);
                handleGenerate();
                break;
            }
        }
    }

    public void refreshCaseList() {
        cmbCases.removeAllItems();
        List<Case> cases;
        if ("INVESTIGATOR".equalsIgnoreCase(currentUser.getRole())) {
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
            cmbCases.addItem(c.getCaseId() + " - " + c.getCaseTitle() + " (" + c.getStatus() + ")");
        }
        if (cmbCases.getItemCount() > 0 && currentReport == null) {
            handleGenerate();
        }
    }

    private void handleGenerate() {
        String item = (String) cmbCases.getSelectedItem();
        if (item == null || item.isEmpty()) {
            txtReportPreview.setText("\n  No active cases found in database. Please create a case first.");
            return;
        }

        String caseId = item.split(" - ")[0].trim();
        try {
            currentReport = reportService.generateReport(caseId, currentUser);
            txtReportPreview.setText(currentReport.toFormattedDossier());
            txtReportPreview.setCaretPosition(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to compile report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExport() {
        if (currentReport == null) {
            JOptionPane.showMessageDialog(this, "Please generate a case report first.", "No Report", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            File exported = reportService.exportReportToFile(currentReport, new File("reports"));
            JOptionPane.showMessageDialog(this,
                    "Official Case Dossier exported successfully!\nFile Location: " + exported.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to export report: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handlePrint() {
        if (currentReport == null) {
            JOptionPane.showMessageDialog(this, "Please generate a report to print.", "No Report", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            boolean done = txtReportPreview.print();
            if (done) {
                JOptionPane.showMessageDialog(this, "Printing completed.", "Print", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Print dialog error: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
