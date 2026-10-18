package com.fornex.dao;

import com.fornex.model.Case;
import com.fornex.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Case entities.
 */
public class CaseDAO {

    public List<Case> getAllCases() {
        List<Case> list = new ArrayList<>();
        String sql = "SELECT * FROM cases ORDER BY date_opened DESC, case_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToCase(rs));
            }
        } catch (SQLException e) {
            System.err.println("[CaseDAO] getAllCases: " + e.getMessage());
        }
        return list;
    }

    public Case findById(String caseId) {
        String sql = "SELECT * FROM cases WHERE case_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCase(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[CaseDAO] findById: " + e.getMessage());
        }
        return null;
    }

    public List<Case> getCasesByInvestigator(String investigatorId) {
        return getCasesByInvestigator(investigatorId, null);
    }

    public List<Case> getCasesByInvestigator(String investigatorId, String investigatorName) {
        List<Case> list = new ArrayList<>();
        if ((investigatorId == null || investigatorId.trim().isEmpty())
                && (investigatorName == null || investigatorName.trim().isEmpty())) {
            return list;
        }

        String sql = "SELECT * FROM cases WHERE assigned_investigator_id = ? " +
                     "OR (? != '' AND LOWER(assigned_investigator_name) = LOWER(?)) " +
                     "ORDER BY date_opened DESC, case_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String idParam = investigatorId != null ? investigatorId.trim() : "";
            String nameParam = investigatorName != null ? investigatorName.trim() : "";
            ps.setString(1, idParam);
            ps.setString(2, nameParam);
            ps.setString(3, nameParam);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToCase(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[CaseDAO] getCasesByInvestigator: " + e.getMessage());
        }
        return list;
    }

    public List<Case> searchCases(String keyword) {
        List<Case> list = new ArrayList<>();
        String sql = "SELECT * FROM cases WHERE LOWER(case_id) LIKE ? OR LOWER(case_title) LIKE ? " +
                     "OR LOWER(case_type) LIKE ? OR LOWER(assigned_investigator_name) LIKE ? " +
                     "OR LOWER(status) LIKE ? OR LOWER(priority) LIKE ? " +
                     "ORDER BY date_opened DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword.toLowerCase().trim() + "%";
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToCase(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[CaseDAO] searchCases: " + e.getMessage());
        }
        return list;
    }

    public boolean insert(Case c) {
        String sql = "INSERT INTO cases (case_id, complaint_id, case_title, case_type, description, " +
                     "assigned_investigator_id, assigned_investigator_name, date_opened, priority, status, last_updated) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getCaseId());
            ps.setString(2, c.getComplaintId());
            ps.setString(3, c.getCaseTitle());
            ps.setString(4, c.getCaseType());
            ps.setString(5, c.getDescription());
            ps.setString(6, c.getAssignedInvestigatorId());
            ps.setString(7, c.getAssignedInvestigatorName());
            ps.setString(8, c.getDateOpened());
            ps.setString(9, c.getPriority());
            ps.setString(10, c.getStatus());
            ps.setString(11, c.getLastUpdated() != null ? c.getLastUpdated() : c.getDateOpened());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CaseDAO] insert: " + e.getMessage());
            return false;
        }
    }

    public boolean assignInvestigator(String caseId, String investigatorId, String investigatorName) {
        String sql = "UPDATE cases SET assigned_investigator_id = ?, assigned_investigator_name = ?, status = 'Under Investigation' WHERE case_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, investigatorId);
            ps.setString(2, investigatorName);
            ps.setString(3, caseId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CaseDAO] assignInvestigator: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStatus(String caseId, String newStatus, String updatedDate) {
        String sql = "UPDATE cases SET status = ?, last_updated = ? WHERE case_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, updatedDate);
            ps.setString(3, caseId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CaseDAO] updateStatus: " + e.getMessage());
            return false;
        }
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM cases";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[CaseDAO] getTotalCount: " + e.getMessage());
        }
        return 0;
    }

    public int getActiveCount() {
        String sql = "SELECT COUNT(*) FROM cases WHERE LOWER(status) = 'under investigation'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[CaseDAO] getActiveCount: " + e.getMessage());
        }
        return 0;
    }

    public int getResolvedCount() {
        String sql = "SELECT COUNT(*) FROM cases WHERE LOWER(status) IN ('resolved', 'closed')";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[CaseDAO] getResolvedCount: " + e.getMessage());
        }
        return 0;
    }

    public String generateNextId() {
        String sql = "SELECT case_id FROM cases ORDER BY case_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int maxNum = 2000;
            while (rs.next()) {
                String id = rs.getString(1);
                if (id != null) {
                    String numPart = id.replaceAll("[^0-9]", "");
                    if (!numPart.isEmpty()) {
                        int num = Integer.parseInt(numPart);
                        if (num > maxNum) maxNum = num;
                    }
                }
            }
            return String.format("CAS-%04d", maxNum + 1);
        } catch (Exception ignored) {
        }
        return "CAS-2002";
    }

    private Case mapResultSetToCase(ResultSet rs) throws SQLException {
        Case c = new Case(
                rs.getString("case_id"),
                rs.getString("complaint_id"),
                rs.getString("case_title"),
                rs.getString("case_type"),
                rs.getString("description"),
                rs.getString("assigned_investigator_id"),
                rs.getString("assigned_investigator_name"),
                rs.getString("date_opened"),
                rs.getString("priority"),
                rs.getString("status")
        );
        c.setLastUpdated(rs.getString("last_updated"));
        return c;
    }
}
