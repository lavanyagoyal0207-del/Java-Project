package com.reimbursement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                ClaimStatus current;
                try (PreparedStatement statusQuery = con.prepareStatement(
                    "SELECT status FROM reimbursement_claims WHERE claim_id = ? FOR UPDATE")) {
                    statusQuery.setInt(1, claimId);
                    try (ResultSet result = statusQuery.executeQuery()) {
                        if (!result.next()) throw new SQLException("Claim #" + claimId + " was not found.");
                        current = ClaimStatus.valueOf(result.getString("status"));
                    }
                }
                if (!isValidTransition(current, targetStatus)) {
                    throw new SQLException("Invalid status transition: " + current + " -> " + targetStatus);
                }
                try (PreparedStatement update = con.prepareStatement(
                        "UPDATE reimbursement_claims SET status = ? WHERE claim_id = ?")) {
                    update.setString(1, targetStatus.name());
                    update.setInt(2, claimId);
                    update.executeUpdate();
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
            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    static boolean isValidTransition(ClaimStatus current, ClaimStatus target) {
        return switch (target) {
            case UNDER_REVIEW -> current == ClaimStatus.SUBMITTED;
            case APPROVED, REJECTED -> current == ClaimStatus.SUBMITTED
                    || current == ClaimStatus.UNDER_REVIEW;
            case REIMBURSED -> current == ClaimStatus.APPROVED;
            default -> false;
        };
    }

    public List<ClaimHistory> getHistory(int claimId) throws SQLException {
        return historyDAO.getClaimHistory(claimId);
    }
}
