package com.reimbursement.service;

import com.reimbursement.dao.CategoryDAO;
import com.reimbursement.dao.ClaimDAO;
import com.reimbursement.dao.EmployeeDAO;
import com.reimbursement.exception.ClaimLimitExceededException;
import com.reimbursement.exception.DuplicateClaimException;
import com.reimbursement.exception.EmployeeNotFoundException;
import com.reimbursement.exception.InvalidClaimException;
import com.reimbursement.model.ReimbursementCategory;
import com.reimbursement.model.ReimbursementClaim;
import com.reimbursement.validator.ClaimValidator;
import java.sql.SQLException;
import java.util.List;

public class ClaimService {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();
    private final ClaimValidator validator = new ClaimValidator();

    public int submitClaim(ReimbursementClaim claim)
            throws SQLException, InvalidClaimException, EmployeeNotFoundException,
            ClaimLimitExceededException, DuplicateClaimException {
        // Reject invalid input before doing database lookups or inserting a claim.
        validator.validateRequiredFields(claim);
        validator.validateEmployee(employeeDAO.getEmployeeById(claim.getEmployeeId()) != null);
        ReimbursementCategory category = categoryDAO.getCategoryById(claim.getCategoryId());
        validator.validateCategory(category);
        validator.validateAmount(claim, category);
        validator.validateDate(claim.getExpenseDate());
        validator.validateDuplicate(claimDAO.findDuplicateClaim(claim));
        return claimDAO.submitClaim(claim);
    }

    public ReimbursementClaim getClaim(int claimId) throws SQLException {
        return claimDAO.getClaimById(claimId);
    }

    public List<ReimbursementClaim> getClaimsByEmployee(int employeeId) throws SQLException {
        return claimDAO.getClaimsByEmployee(employeeId);
    }

    public List<ReimbursementClaim> getAllClaims() throws SQLException {
        return claimDAO.getAllClaims();
    }

    public ReimbursementCategory findCategoryByName(String name) throws SQLException {
        return categoryDAO.getCategoryByName(name);
    }

    public List<ReimbursementCategory> getAllCategories() throws SQLException {
        return categoryDAO.getAllCategories();
    }
}
