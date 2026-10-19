package com.fornex.service;

import com.fornex.dao.CaseDAO;
import com.fornex.dao.ComplaintDAO;
import com.fornex.dao.EvidenceDAO;
import com.fornex.dao.InvestigatorDAO;
import com.fornex.dao.ReportDAO;
import com.fornex.model.Case;
import com.fornex.model.CaseReport;
import com.fornex.model.Complaint;
import com.fornex.model.Evidence;
import com.fornex.model.Investigator;
import com.fornex.model.User;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service managing Case Report compilation, dossier formatting, and export.
 */
public class ReportService {

    private final CaseDAO caseDAO;
    private final ComplaintDAO complaintDAO;
    private final InvestigatorDAO investigatorDAO;
    private final EvidenceDAO evidenceDAO;
    private final ReportDAO reportDAO;

    public ReportService() {
        this.caseDAO = new CaseDAO();
        this.complaintDAO = new ComplaintDAO();
        this.investigatorDAO = new InvestigatorDAO();
        this.evidenceDAO = new EvidenceDAO();
        this.reportDAO = new ReportDAO();
    }

    public CaseReport generateReport(String caseId, User currentUser) throws IllegalArgumentException {
        if (caseId == null || caseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Please specify a valid Case ID.");
        }

        Case crimeCase = caseDAO.findById(caseId.trim());
        if (crimeCase == null) {
            throw new IllegalArgumentException("Case not found with ID: " + caseId);
        }

        Complaint originalComplaint = null;
        if (crimeCase.getComplaintId() != null && !crimeCase.getComplaintId().isEmpty()) {
            originalComplaint = complaintDAO.findById(crimeCase.getComplaintId());
        }

        Investigator assignedInv = null;
        if (crimeCase.getAssignedInvestigatorId() != null && !crimeCase.getAssignedInvestigatorId().isEmpty()) {
            assignedInv = investigatorDAO.findById(crimeCase.getAssignedInvestigatorId());
        }

        List<Evidence> evidenceList = evidenceDAO.getEvidenceByCaseId(caseId.trim());

        String reportId = reportDAO.generateNextId();
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String genBy = (currentUser != null) ? currentUser.getFullName() + " (" + currentUser.getRole() + ")" : "System Administrator";

        CaseReport report = new CaseReport(reportId, crimeCase, originalComplaint, assignedInv, evidenceList, dateStr, genBy);

        // Save report record in DB
        reportDAO.saveReport(reportId, crimeCase.getCaseId(), genBy, dateStr, report.toFormattedDossier());

        return report;
    }

    public File exportReportToFile(CaseReport report, File targetDir) throws IOException {
        if (targetDir == null || !targetDir.exists()) {
            targetDir = new File("reports");
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }
        }
        String fileName = "FORNEX_REPORT_" + report.getCrimeCase().getCaseId() + "_" + System.currentTimeMillis() + ".txt";
        File outFile = new File(targetDir, fileName);

        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(report.toFormattedDossier());
        }
        return outFile;
    }
}
