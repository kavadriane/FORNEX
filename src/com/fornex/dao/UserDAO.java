package com.fornex.dao;

import com.fornex.model.Admin;
import com.fornex.model.Investigator;
import com.fornex.model.Officer;
import com.fornex.model.User;
import com.fornex.util.DatabaseConnection;
import com.fornex.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User entities.
 * Implements CRUD operations using JDBC PreparedStatement.
 */
public class UserDAO {

    public User authenticate(String username, String password, String expectedRole) {
        String sql = "SELECT * FROM users WHERE LOWER(username) = LOWER(?) AND UPPER(role) = UPPER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, expectedRole.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (PasswordUtil.verifyPassword(password, storedHash)) {
                        return mapResultSetToUser(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Auth Error: " + e.getMessage());
        }
        return null;
    }

    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] findByUsername Error: " + e.getMessage());
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] getAllUsers Error: " + e.getMessage());
        }
        return list;
    }

    public boolean insert(User user) {
        String sql = "INSERT INTO users (username, password, full_name, role, email, phone, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername().trim());
            ps.setString(2, user.getPassword().trim());
            ps.setString(3, user.getFullName().trim());
            ps.setString(4, user.getRole().trim().toUpperCase());
            ps.setString(5, user.getEmail() != null ? user.getEmail().trim() : "");
            ps.setString(6, user.getPhone() != null ? user.getPhone().trim() : "");
            ps.setString(7, user.getCreatedAt() != null ? user.getCreatedAt() : java.time.LocalDate.now().toString());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] insert Error: " + e.getMessage());
        }
        return false;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String fullName = rs.getString("full_name");
        String role = rs.getString("role");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String createdAt = rs.getString("created_at");

        User user;
        if ("ADMIN".equalsIgnoreCase(role)) {
            user = new Admin(id, username, password, fullName, email, phone);
        } else if ("OFFICER".equalsIgnoreCase(role)) {
            user = new Officer(id, username, password, fullName, email, phone);
        } else {
            Investigator inv = new Investigator();
            inv.setId(id);
            inv.setUsername(username);
            inv.setPassword(password);
            inv.setFullName(fullName);
            inv.setRole("INVESTIGATOR");
            inv.setEmail(email);
            inv.setPhone(phone);
            populateInvestigatorDetails(inv);
            user = inv;
        }
        user.setCreatedAt(createdAt);
        return user;
    }

    private void populateInvestigatorDetails(Investigator inv) {
        String sql = "SELECT investigator_id, department, specialization, availability, assigned_cases_count FROM investigators WHERE user_id = ? OR (email != '' AND LOWER(email) = LOWER(?)) OR LOWER(name) = LOWER(?) LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inv.getId());
            ps.setString(2, inv.getEmail() != null ? inv.getEmail().trim() : "");
            ps.setString(3, inv.getFullName() != null ? inv.getFullName().trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    inv.setInvestigatorId(rs.getString("investigator_id"));
                    inv.setDepartment(rs.getString("department"));
                    inv.setSpecialization(rs.getString("specialization"));
                    String avail = rs.getString("availability");
                    inv.setAvailable(avail == null || "Available".equalsIgnoreCase(avail));
                    inv.setAssignedCasesCount(rs.getInt("assigned_cases_count"));
                    return;
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] populateInvestigatorDetails: " + e.getMessage());
        }

        // Fallback: If not found in investigators table yet, ensure one is generated
        try {
            InvestigatorDAO invDAO = new InvestigatorDAO();
            String nextId = invDAO.generateNextId();
            inv.setInvestigatorId(nextId);
            inv.setDepartment("Cyber Forensics Lab");
            inv.setSpecialization("Digital Evidence & Incident Response");
            inv.setAvailable(true);
            inv.setAssignedCasesCount(0);
            invDAO.insert(inv);
        } catch (Exception ex) {
            System.err.println("[UserDAO] auto-link investigator record warning: " + ex.getMessage());
        }
    }
}
