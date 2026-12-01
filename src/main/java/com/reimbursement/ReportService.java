package com.reimbursement;

import java.math.BigDecimal;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {
    private final ClaimDAO claimDAO = new ClaimDAO();

    public Map<Integer, java.math.BigDecimal> employeeWiseReport() throws SQLException {
        return aggregate("SELECT employee_id AS key_value, SUM(amount) AS total "
                + "FROM reimbursement_claims GROUP BY employee_id");
    }

    public Map<Integer, java.math.BigDecimal> departmentWiseReport() throws SQLException {
        return aggregate("SELECT e.department_id AS key_value, SUM(c.amount) AS total "
                + "FROM reimbursement_claims c JOIN employees e ON c.employee_id = e.employee_id "
                + "GROUP BY e.department_id");
    }

    public List<ReimbursementClaim> pendingClaims() throws SQLException {
        return claimDAO.getAllClaims().stream()
                .filter(c -> c.getClaimStatus().name().equals("SUBMITTED")
                        || c.getClaimStatus().name().equals("UNDER_REVIEW"))
                .toList();
    }

    public List<ReimbursementClaim> claimsByStatus(String status) throws SQLException {
        return claimDAO.getAllClaims().stream()
                .filter(c -> c.getClaimStatus().name().equals(status))
                .toList();
    }

    public BigDecimal totalApprovedAmount() throws SQLException {
        return totalAmountForStatus(ClaimStatus.APPROVED);
    }

    public BigDecimal totalReimbursementAmount() throws SQLException {
        return totalAmountForStatus(ClaimStatus.REIMBURSED);
    }

    private BigDecimal totalAmountForStatus(ClaimStatus status) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM reimbursement_claims WHERE status = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal("total");
            }
        }
    }

    private Map<Integer, BigDecimal> aggregate(String sql) throws SQLException {
        Map<Integer, BigDecimal> report = new LinkedHashMap<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                report.put(rs.getInt("key_value"), rs.getBigDecimal("total"));
            }
        }
        return report;
    }
}
