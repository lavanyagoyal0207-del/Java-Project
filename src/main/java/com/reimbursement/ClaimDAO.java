package com.reimbursement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClaimDAO {
    public int submitClaim(ReimbursementClaim claim) throws SQLException, DuplicateClaimException {
        String sql = "INSERT INTO reimbursement_claims (employee_id, category_id, amount, expense_date, description, receipt_reference, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        // Bind input values separately so they are not treated as SQL code.
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, claim.getEmployeeId());
            ps.setInt(2, claim.getCategoryId());
            ps.setBigDecimal(3, claim.getAmount());
            ps.setDate(4, Date.valueOf(claim.getExpenseDate()));
            ps.setString(5, claim.getDescription());
            ps.setString(6, claim.getReceiptReference());
            ps.setString(7, ClaimStatus.SUBMITTED.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new SQLException("Claim was inserted but no claim ID was returned.");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DuplicateClaimException("An identical claim has already been submitted.", e);
            }
            throw e;
        }
    }

    public ReimbursementClaim getClaimById(int claimId) throws SQLException {
        String sql = "SELECT * FROM reimbursement_claims WHERE claim_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapClaim(rs) : null;
            }
        }
    }

    public List<ReimbursementClaim> getClaimsByEmployee(int employeeId) throws SQLException {
        return queryClaims("SELECT * FROM reimbursement_claims WHERE employee_id = ? ORDER BY submitted_at DESC",
                employeeId);
    }

    public List<ReimbursementClaim> getAllClaims() throws SQLException {
        return queryClaims("SELECT * FROM reimbursement_claims ORDER BY submitted_at DESC");
    }

    public List<ReimbursementClaim> getClaimsByStatus(ClaimStatus status) throws SQLException {
        return queryClaims("SELECT * FROM reimbursement_claims WHERE status = ? ORDER BY submitted_at DESC",
                status.name());
    }

    public List<ReimbursementClaim> getPendingClaims() throws SQLException {
        return queryClaims("SELECT * FROM reimbursement_claims "
                + "WHERE status IN (?, ?) ORDER BY submitted_at DESC",
                ClaimStatus.SUBMITTED.name(), ClaimStatus.UNDER_REVIEW.name());
    }

    public boolean updateClaimStatus(int claimId, ClaimStatus status) throws SQLException {
        String sql = "UPDATE reimbursement_claims SET status = ? WHERE claim_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, claimId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean findDuplicateClaim(ReimbursementClaim claim) throws SQLException {
        String sql = "SELECT 1 FROM reimbursement_claims WHERE employee_id = ? AND category_id = ? "
                + "AND amount = ? AND expense_date = ? AND receipt_reference = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claim.getEmployeeId());
            ps.setInt(2, claim.getCategoryId());
            ps.setBigDecimal(3, claim.getAmount());
            ps.setDate(4, Date.valueOf(claim.getExpenseDate()));
            ps.setString(5, claim.getReceiptReference());
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private List<ReimbursementClaim> queryClaims(String sql, Object... parameters) throws SQLException {
        List<ReimbursementClaim> claims = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                ps.setObject(i + 1, parameters[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) claims.add(mapClaim(rs));
            }
        }
        return claims;
    }

    private ReimbursementClaim mapClaim(ResultSet rs) throws SQLException {
        ReimbursementClaim claim = new ReimbursementClaim(
                rs.getInt("employee_id"), rs.getInt("category_id"), rs.getBigDecimal("amount"),
                rs.getDate("expense_date").toLocalDate(), rs.getString("description"),
                rs.getString("receipt_reference"));
        claim.setClaimId(rs.getInt("claim_id"));
        claim.setClaimStatus(ClaimStatus.valueOf(rs.getString("status")));
        Timestamp submitted = rs.getTimestamp("submitted_at");
        if (submitted != null) claim.setSubmittedAt(submitted.toLocalDateTime());
        return claim;
    }
}
