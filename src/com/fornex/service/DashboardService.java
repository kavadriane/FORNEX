package com.fornex.service;

import com.fornex.dao.CaseDAO;
import com.fornex.dao.ComplaintDAO;
import com.fornex.dao.EvidenceDAO;
import com.fornex.dao.InvestigatorDAO;

import java.util.HashMap;
import java.util.Map;

/**
 * Service aggregating high-level forensic KPI metrics for the Admin Dashboard.
 */
public class DashboardService {

    private final ComplaintDAO complaintDAO;
    private final CaseDAO caseDAO;
    private final InvestigatorDAO investigatorDAO;
    private final EvidenceDAO evidenceDAO;

    public DashboardService() {
        this.complaintDAO = new ComplaintDAO();
        this.caseDAO = new CaseDAO();
        this.investigatorDAO = new InvestigatorDAO();
        this.evidenceDAO = new EvidenceDAO();
    }

    public Map<String, Integer> getDashboardStatistics() {
        Map<String, Integer> stats = new HashMap<>();

        stats.put("totalComplaints", complaintDAO.getTotalCount());
        stats.put("pendingComplaints", complaintDAO.getPendingCount());
        stats.put("totalCases", caseDAO.getTotalCount());
        stats.put("activeCases", caseDAO.getActiveCount());
        stats.put("resolvedCases", caseDAO.getResolvedCount());
        stats.put("totalInvestigators", investigatorDAO.getCount());
        stats.put("totalEvidence", evidenceDAO.getTotalCount());

        return stats;
    }
}
