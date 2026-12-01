package com.reimbursement;

import java.time.LocalDate;

public class ClaimValidator {
    public void validateRequiredFields(ReimbursementClaim claim)
            throws InvalidClaimException {
        if (claim == null) throw new InvalidClaimException("Claim is required.");
        if (claim.getEmployeeId() <= 0) throw new InvalidClaimException("Employee ID is required.");
        if (claim.getCategoryId() <= 0) throw new InvalidClaimException("Category is required.");
        if (claim.getAmount() == null) throw new InvalidClaimException("Amount is required.");
        if (claim.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0)
            throw new InvalidClaimException("Claim amount must be greater than zero.");
        if (claim.getExpenseDate() == null) throw new InvalidClaimException("Expense date is required.");
        if (claim.getDescription() == null || claim.getDescription().isBlank())
            throw new InvalidClaimException("Description is required.");
        if (claim.getReceiptReference() == null || claim.getReceiptReference().isBlank())
            throw new InvalidClaimException("Receipt reference is required.");
    }

    public void validateEmployee(boolean exists)
            throws EmployeeNotFoundException {
        if (!exists) throw new EmployeeNotFoundException("The employee is not registered.");
    }

    public void validateCategory(ReimbursementCategory category)
            throws InvalidClaimException {
        if (category == null) throw new InvalidClaimException("Unknown reimbursement category.");
    }

    public void validateAmount(ReimbursementClaim claim, ReimbursementCategory category)
            throws InvalidClaimException, ClaimLimitExceededException {
        if (claim == null) throw new InvalidClaimException("Claim is required.");
        if (claim.getAmount() == null) throw new InvalidClaimException("Amount is required.");
        validateCategory(category);
        if (category.getMaximumLimit() == null)
            throw new InvalidClaimException("Category limit is required.");
        if (claim.getAmount().compareTo(category.getMaximumLimit()) > 0) {
            throw new ClaimLimitExceededException(
                    "Claim amount exceeds the " + category.getCategoryName()
                    + " limit of " + category.getMaximumLimit());
        }
    }

    public void validateDate(LocalDate expenseDate) throws InvalidClaimException {
        if (expenseDate == null) throw new InvalidClaimException("Expense date is required.");
        if (expenseDate.isAfter(LocalDate.now()))
            throw new InvalidClaimException("Future expense dates are not allowed.");
    }

    public void validateDuplicate(boolean duplicate) throws DuplicateClaimException {
        if (duplicate) throw new DuplicateClaimException("An identical claim has already been submitted.");
    }
}
