package com.fornex.service;

import com.fornex.dao.InvestigatorDAO;
import com.fornex.model.Investigator;
import com.fornex.util.ValidationUtil;

import java.util.List;

/**
 * Service managing investigator roster, workloads, and department details.
 */
public class InvestigatorService {

    private final InvestigatorDAO investigatorDAO;

    public InvestigatorService() {
        this.investigatorDAO = new InvestigatorDAO();
    }

    public List<Investigator> getAllInvestigators() {
        return investigatorDAO.getAllInvestigators();
    }

    public Investigator getInvestigatorById(String id) {
        return investigatorDAO.findById(id);
    }

    public Investigator getInvestigatorByUserId(int userId) {
        return investigatorDAO.findByUserId(userId);
    }

    public Investigator addInvestigator(String name, String department, String specialization,
                                        String contact, String email) throws IllegalArgumentException {

        if (!ValidationUtil.isNotEmpty(name)) {
            throw new IllegalArgumentException("Investigator name is required.");
        }
        if (!ValidationUtil.isNotEmpty(department)) {
            throw new IllegalArgumentException("Department is required.");
        }
        if (!ValidationUtil.isNotEmpty(specialization)) {
            throw new IllegalArgumentException("Specialization is required.");
        }
        if (!ValidationUtil.isNotEmpty(contact)) {
            throw new IllegalArgumentException("Contact number is required.");
        }
        if (ValidationUtil.isNotEmpty(email) && !ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please provide a valid official email address.");
        }

        String invId = investigatorDAO.generateNextId();
        Investigator inv = new Investigator(
                0, null, null, name.trim(), email != null ? email.trim() : "", contact.trim(),
                invId, department.trim(), specialization.trim(), true, 0
        );

        boolean success = investigatorDAO.insert(inv);
        if (!success) {
            throw new RuntimeException("Failed to register investigator in database.");
        }
        return inv;
    }

    public boolean updateInvestigator(Investigator inv) {
        return investigatorDAO.update(inv);
    }

    public boolean toggleAvailability(String id, boolean currentStatus) {
        return investigatorDAO.setAvailability(id, !currentStatus);
    }

    public void incrementWorkload(String id) {
        investigatorDAO.updateWorkload(id, 1);
    }

    public void decrementWorkload(String id) {
        investigatorDAO.updateWorkload(id, -1);
    }

    public String getNextId() {
        return investigatorDAO.generateNextId();
    }
}
