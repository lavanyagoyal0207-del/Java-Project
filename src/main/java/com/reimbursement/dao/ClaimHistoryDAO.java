package com.reimbursement.dao;

import com.reimbursement.database.DatabaseConnection;
import com.reimbursement.model.ClaimHistory;
import com.reimbursement.model.ClaimStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClaimHistoryDAO {
    public void addHistory(ClaimHistory history) throws SQLException {
        String sql = "INSERT INTO claim_history (claim_id, previous_status, new_status, remarks) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, history.getClaimId());
            ps.setString(2, history.getPreviousStatus().name());
            ps.setString(3, history.getNewStatus().name());
            ps.setString(4, history.getRemarks());
            ps.executeUpdate();
        }
    }

    public List<ClaimHistory> getClaimHistory(int claimId) throws SQLException {
        List<ClaimHistory> history = new ArrayList<>();
        String sql = "SELECT * FROM claim_history WHERE claim_id = ? ORDER BY changed_at";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClaimHistory item = new ClaimHistory(
                            rs.getInt("claim_id"),
                            ClaimStatus.valueOf(rs.getString("previous_status")),
                            ClaimStatus.valueOf(rs.getString("new_status")),
                            rs.getString("remarks"));
                    item.setHistoryId(rs.getInt("history_id"));
                    Timestamp changed = rs.getTimestamp("changed_at");
                    if (changed != null) item.setChangedAt(changed.toLocalDateTime());
                    history.add(item);
                }
            }
        }
        return history;
    }
}
