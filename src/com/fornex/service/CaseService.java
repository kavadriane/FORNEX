package com.fornex.service;

import com.fornex.dao.CaseDAO;
import com.fornex.dao.ComplaintDAO;
import com.fornex.dao.InvestigatorDAO;
import com.fornex.model.Case;
import com.fornex.util.ValidationUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service managing Case operations, lifecycle, and investigator assignments.
 */
public class CaseService {

    private final CaseDAO caseDAO;
    private final ComplaintDAO complaintDAO;
    private final InvestigatorDAO investigatorDAO;

    public CaseService() {
        this.caseDAO = new CaseDAO();
        this.complaintDAO = new ComplaintDAO();
        this.investigatorDAO = new InvestigatorDAO();
    }

    public List<Case> getAllCases() {
        return caseDAO.getAllCases();
    }

    public Case getCaseById(String caseId) {
        return caseDAO.findById(caseId);
    }

    public List<Case> getCasesForInvestigator(String investigatorId) {
        return caseDAO.getCasesByInvestigator(investigatorId);
    }

    public List<Case> getCasesForInvestigator(String investigatorId, String investigatorName) {
        return caseDAO.getCasesByInvestigator(investigatorId, investigatorName);
    }

    public List<Case> searchCases(String keyword) {
        if (!ValidationUtil.isNotEmpty(keyword)) {
            return getAllCases();
        }
        return caseDAO.searchCases(keyword);
    }

    public Case createCase(String complaintId, String caseTitle, String caseType,
                           String description, String priority, String investigatorId,
                           String investigatorName) throws IllegalArgumentException {
        String defaultStatus = (investigatorId != null && !investigatorId.trim().isEmpty())
                ? "Under Investigation"
                : "Pending";
        return createCase(complaintId, caseTitle, caseType, description, priority, defaultStatus, investigatorId, investigatorName);
    }

    public Case createCase(String complaintId, String caseTitle, String caseType,
                           String description, String priority, String status,
                           String investigatorId, String investigatorName) throws IllegalArgumentException {

        if (!ValidationUtil.isNotEmpty(caseTitle)) {
            throw new IllegalArgumentException("Case title is required.");
        }
        if (!ValidationUtil.isNotEmpty(caseType)) {
            throw new IllegalArgumentException("Case category/type is required.");
        }
        if (!ValidationUtil.isNotEmpty(priority)) {
            priority = "Medium";
        }
        if (!ValidationUtil.isNotEmpty(status)) {
            status = (investigatorId != null && !investigatorId.trim().isEmpty())
                    ? "Under Investigation"
                    : "Pending";
        }

        String caseId = caseDAO.generateNextId();
        String dateOpened = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        Case c = new Case(
                caseId,
                complaintId != null ? complaintId.trim() : "",
                caseTitle.trim(),
                caseType.trim(),
                description != null ? description.trim() : "",
                investigatorId != null ? investigatorId.trim() : "",
                investigatorName != null ? investigatorName.trim() : "",
                dateOpened,
                priority,
                status
        );

        boolean success = caseDAO.insert(c);
        if (!success) {
            throw new RuntimeException("Failed to persist case to database.");
        }

        // If derived from a complaint, update complaint status to 'Case Created'
        if (complaintId != null && !complaintId.trim().isEmpty()) {
            complaintDAO.updateStatus(complaintId.trim(), "Case Created");
        }

        // If investigator was assigned, increment workload
        if (investigatorId != null && !investigatorId.trim().isEmpty()) {
            investigatorDAO.updateWorkload(investigatorId.trim(), 1);
        }

        return c;
    }

    public boolean assignInvestigator(String caseId, String investigatorId, String investigatorName) {
        if (!ValidationUtil.isNotEmpty(caseId) || !ValidationUtil.isNotEmpty(investigatorId)) {
            return false;
        }

        Case existing = caseDAO.findById(caseId);
        if (existing != null && existing.getAssignedInvestigatorId() != null
                && !existing.getAssignedInvestigatorId().isEmpty()) {
            // Decrement previous investigator's workload
            investigatorDAO.updateWorkload(existing.getAssignedInvestigatorId(), -1);
        }

        boolean success = caseDAO.assignInvestigator(caseId, investigatorId, investigatorName);
        if (success) {
            investigatorDAO.updateWorkload(investigatorId, 1);
        }
        return success;
    }

    public boolean updateCaseStatus(String caseId, String newStatus) {
        if (!ValidationUtil.isNotEmpty(caseId) || !ValidationUtil.isNotEmpty(newStatus)) {
            return false;
        }
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        return caseDAO.updateStatus(caseId, newStatus, today);
    }

    public String getNextId() {
        return caseDAO.generateNextId();
    }
}
