package com.reimbursement.service;

import com.reimbursement.dao.ClaimDAO;
import com.reimbursement.dao.ClaimHistoryDAO;
import com.reimbursement.database.DatabaseConnection;
import com.reimbursement.model.ClaimHistory;
import com.reimbursement.model.ClaimStatus;
import com.reimbursement.model.ReimbursementClaim;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class ApprovalService {
    private final ClaimDAO claimDAO = new ClaimDAO();
    private final ClaimHistoryDAO historyDAO = new ClaimHistoryDAO();

    public List<ReimbursementClaim> getSubmittedClaims() throws SQLException {
        return claimDAO.getAllClaims().stream()
                .filter(claim -> claim.getClaimStatus() == ClaimStatus.SUBMITTED)
                .toList();
    }

    public void moveToUnderReview(int claimId, String remarks) throws SQLException {
        transition(claimId, ClaimStatus.UNDER_REVIEW, remarks);
    }

    public void approveClaim(int claimId, String remarks) throws SQLException {
        transition(claimId, ClaimStatus.APPROVED, remarks);
    }

    public void rejectClaim(int claimId, String remarks) throws SQLException {
        transition(claimId, ClaimStatus.REJECTED, remarks);
    }

    public void markAsReimbursed(int claimId, String remarks) throws SQLException {
        transition(claimId, ClaimStatus.REIMBURSED, remarks);
    }

    private void transition(int claimId, ClaimStatus targetStatus, String remarks) throws SQLException {
        ReimbursementClaim claim = claimDAO.getClaimById(claimId);
        if (claim == null) throw new SQLException("Claim #" + claimId + " was not found.");
        ClaimStatus current = claim.getClaimStatus();
        if (!isValidTransition(current, targetStatus)) {
            throw new SQLException("Invalid status transition: " + current + " -> " + targetStatus);
        }

        Connection con = DatabaseConnection.getConnection();
        // Commit the status change and its audit record together, or roll both back.
        try {
            con.setAutoCommit(false);
            try (PreparedStatement statusUpdate = con.prepareStatement(
                    "UPDATE reimbursement_claims SET status = ? WHERE claim_id = ?")) {
                statusUpdate.setString(1, targetStatus.name());
                statusUpdate.setInt(2, claimId);
                statusUpdate.executeUpdate();
            }
            try (PreparedStatement historyInsert = con.prepareStatement(
                    "INSERT INTO claim_history (claim_id, previous_status, new_status, remarks) VALUES (?, ?, ?, ?)")) {
                historyInsert.setInt(1, claimId);
                historyInsert.setString(2, current.name());
                historyInsert.setString(3, targetStatus.name());
                historyInsert.setString(4, remarks);
                historyInsert.executeUpdate();
            }
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }

    private boolean isValidTransition(ClaimStatus current, ClaimStatus target) {
        return switch (target) {
            case UNDER_REVIEW -> current == ClaimStatus.SUBMITTED;
            case APPROVED, REJECTED -> current == ClaimStatus.SUBMITTED
                    || current == ClaimStatus.UNDER_REVIEW;
            case REIMBURSED -> current == ClaimStatus.APPROVED;
            default -> false;
        };
    }

    public List<com.reimbursement.model.ClaimHistory> getHistory(int claimId) throws SQLException {
        return historyDAO.getClaimHistory(claimId);
    }
}
