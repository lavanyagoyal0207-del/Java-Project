package com.reimbursement.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReimbursementClaim {
    private int claimId;
    private int employeeId;
    private int categoryId;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String description;
    private String receiptReference;
    private ClaimStatus claimStatus;
    private LocalDateTime submittedAt;

    public ReimbursementClaim() {}

    public ReimbursementClaim(int employeeId, int categoryId, BigDecimal amount,
                              LocalDate expenseDate, String description, String receiptReference) {
        this.employeeId = employeeId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.expenseDate = expenseDate;
        this.description = description;
        this.receiptReference = receiptReference;
    }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReceiptReference() { return receiptReference; }
    public void setReceiptReference(String receiptReference) { this.receiptReference = receiptReference; }
    public ClaimStatus getClaimStatus() { return claimStatus; }
    public void setClaimStatus(ClaimStatus claimStatus) { this.claimStatus = claimStatus; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public void displayClaimDetails() {
        System.out.printf("Claim #%d | Employee: %d | Category: %d | Amount: %s | Date: %s | Status: %s | Receipt: %s%n",
                claimId, employeeId, categoryId, amount, expenseDate, claimStatus, receiptReference);
    }

    @Override
    public String toString() {
        return "Claim #" + claimId + " | Employee " + employeeId + " | Category " + categoryId
                + " | " + amount + " | " + expenseDate + " | " + claimStatus
                + " | " + receiptReference;
    }
}
