package com.fornex.dao;

import com.fornex.model.Investigator;
import com.fornex.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Investigator records.
 */
public class InvestigatorDAO {

    public List<Investigator> getAllInvestigators() {
        List<Investigator> list = new ArrayList<>();
        String sql = "SELECT * FROM investigators ORDER BY investigator_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToInvestigator(rs));
            }
        } catch (SQLException e) {
            System.err.println("[InvestigatorDAO] getAllInvestigators: " + e.getMessage());
        }
        return list;
    }

    public Investigator findById(String investigatorId) {
        String sql = "SELECT * FROM investigators WHERE investigator_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, investigatorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInvestigator(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[InvestigatorDAO] findById: " + e.getMessage());
        }
        return null;
    }

    public Investigator findByUserId(int userId) {
        String sql = "SELECT * FROM investigators WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInvestigator(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[InvestigatorDAO] findByUserId: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(Investigator inv) {
        String sql = "INSERT INTO investigators (investigator_id, user_id, name, department, specialization, contact, email, availability, assigned_cases_count) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, inv.getInvestigatorId());
            if (inv.getId() > 0) {
                ps.setInt(2, inv.getId());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setString(3, inv.getFullName());
            ps.setString(4, inv.getDepartment());
            ps.setString(5, inv.getSpecialization());
            ps.setString(6, inv.getPhone());
            ps.setString(7, inv.getEmail());
            ps.setString(8, inv.isAvailable() ? "Available" : "On Duty");
            ps.setInt(9, inv.getAssignedCasesCount());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[InvestigatorDAO] insert: " + e.getMessage());
            return false;
        }
    }

    public boolean update(Investigator inv) {
        String sql = "UPDATE investigators SET name = ?, department = ?, specialization = ?, contact = ?, email = ?, availability = ? WHERE investigator_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, inv.getFullName());
            ps.setString(2, inv.getDepartment());
            ps.setString(3, inv.getSpecialization());
            ps.setString(4, inv.getPhone());
            ps.setString(5, inv.getEmail());
            ps.setString(6, inv.isAvailable() ? "Available" : "On Duty");
            ps.setString(7, inv.getInvestigatorId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[InvestigatorDAO] update: " + e.getMessage());
            return false;
        }
    }

    public boolean updateWorkload(String investigatorId, int delta) {
        String sql = "UPDATE investigators SET assigned_cases_count = MAX(0, assigned_cases_count + ?) WHERE investigator_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, delta);
            ps.setString(2, investigatorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[InvestigatorDAO] updateWorkload: " + e.getMessage());
            return false;
        }
    }

    public boolean setAvailability(String investigatorId, boolean available) {
        String sql = "UPDATE investigators SET availability = ? WHERE investigator_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, available ? "Available" : "On Duty");
            ps.setString(2, investigatorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[InvestigatorDAO] setAvailability: " + e.getMessage());
            return false;
        }
    }

    public int getCount() {
        String sql = "SELECT COUNT(*) FROM investigators";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[InvestigatorDAO] getCount: " + e.getMessage());
        }
        return 0;
    }

    public String generateNextId() {
        String sql = "SELECT MAX(investigator_id) FROM investigators";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next() && rs.getString(1) != null) {
                String maxId = rs.getString(1); // e.g. INV-003
                String numPart = maxId.replaceAll("[^0-9]", "");
                int nextNum = Integer.parseInt(numPart) + 1;
                return String.format("INV-%03d", nextNum);
            }
        } catch (Exception ignored) {
        }
        return "INV-001";
    }

    private Investigator mapResultSetToInvestigator(ResultSet rs) throws SQLException {
        Investigator inv = new Investigator();
        inv.setInvestigatorId(rs.getString("investigator_id"));
        inv.setId(rs.getInt("user_id"));
        inv.setFullName(rs.getString("name"));
        inv.setDepartment(rs.getString("department"));
        inv.setSpecialization(rs.getString("specialization"));
        inv.setPhone(rs.getString("contact"));
        inv.setEmail(rs.getString("email"));
        String avail = rs.getString("availability");
        inv.setAvailable(avail == null || "Available".equalsIgnoreCase(avail));
        inv.setAssignedCasesCount(rs.getInt("assigned_cases_count"));
        inv.setRole("INVESTIGATOR");
        return inv;
    }
}
