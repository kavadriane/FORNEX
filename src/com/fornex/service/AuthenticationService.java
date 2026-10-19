package com.fornex.service;

import com.fornex.dao.InvestigatorDAO;
import com.fornex.dao.UserDAO;
import com.fornex.model.Admin;
import com.fornex.model.Investigator;
import com.fornex.model.Officer;
import com.fornex.model.User;
import com.fornex.util.ValidationUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Service handling user authentication and role verification.
 */
public class AuthenticationService {

    private final UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    public User login(String username, String password, String role) throws IllegalArgumentException {
        if (!ValidationUtil.isNotEmpty(username)) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (!ValidationUtil.isNotEmpty(password)) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (!ValidationUtil.isNotEmpty(role)) {
            throw new IllegalArgumentException("Please select a role.");
        }

        User user = userDAO.authenticate(username, password, role);
        if (user == null) {
            throw new IllegalArgumentException("Invalid username, password, or role combination.");
        }
        return user;
    }

    public User register(String username, String password, String fullName, String role, String email, String phone) throws IllegalArgumentException {
        if (!ValidationUtil.isNotEmpty(username)) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (!ValidationUtil.isNotEmpty(password)) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (password.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (!ValidationUtil.isNotEmpty(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (!ValidationUtil.isNotEmpty(role)) {
            throw new IllegalArgumentException("Please select a valid role (ADMIN, OFFICER, INVESTIGATOR).");
        }
        if (userDAO.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username '" + username + "' is already in use. Please select a unique username.");
        }

        String sanitizedRole = role.trim().toUpperCase();
        String createdAt = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        User user;
        if ("ADMIN".equalsIgnoreCase(sanitizedRole)) {
            user = new Admin(0, username.trim(), password.trim(), fullName.trim(), email != null ? email.trim() : "", phone != null ? phone.trim() : "");
        } else if ("OFFICER".equalsIgnoreCase(sanitizedRole)) {
            user = new Officer(0, username.trim(), password.trim(), fullName.trim(), email != null ? email.trim() : "", phone != null ? phone.trim() : "");
        } else {
            Investigator inv = new Investigator();
            inv.setUsername(username.trim());
            inv.setPassword(password.trim());
            inv.setFullName(fullName.trim());
            inv.setRole("INVESTIGATOR");
            inv.setEmail(email != null ? email.trim() : "");
            inv.setPhone(phone != null ? phone.trim() : "");
            user = inv;
        }
        user.setCreatedAt(createdAt);

        boolean success = userDAO.insert(user);
        if (!success) {
            throw new RuntimeException("Failed to save user record to database.");
        }

        // If role is INVESTIGATOR, also create a matching entry in investigators table
        if ("INVESTIGATOR".equalsIgnoreCase(sanitizedRole)) {
            try {
                InvestigatorDAO invDAO = new InvestigatorDAO();
                Investigator inv = (Investigator) user;
                inv.setInvestigatorId(invDAO.generateNextId());
                inv.setDepartment("Cyber Forensics Lab");
                inv.setSpecialization("Digital Evidence & Incident Response");
                inv.setAvailable(true);
                inv.setAssignedCasesCount(0);
                invDAO.insert(inv);
            } catch (Exception ex) {
                System.err.println("[AuthService] Warning: Could not create investigator roster entry: " + ex.getMessage());
            }
        }

        return user;
    }
}
