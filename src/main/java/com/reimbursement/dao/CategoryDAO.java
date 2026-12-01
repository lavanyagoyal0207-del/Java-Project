package com.reimbursement.dao;

import com.reimbursement.database.DatabaseConnection;
import com.reimbursement.model.ReimbursementCategory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public void addCategory(ReimbursementCategory category) throws SQLException {
        String sql = "INSERT INTO reimbursement_categories (category_id, category_name, maximum_limit, description) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, category.getCategoryId());
            ps.setString(2, category.getCategoryName());
            ps.setBigDecimal(3, category.getMaximumLimit());
            ps.setString(4, category.getDescription());
            ps.executeUpdate();
        }
    }

    public ReimbursementCategory getCategoryById(int categoryId) throws SQLException {
        String sql = "SELECT * FROM reimbursement_categories WHERE category_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCategory(rs) : null;
            }
        }
    }

    public ReimbursementCategory getCategoryByName(String name) throws SQLException {
        String sql = "SELECT * FROM reimbursement_categories WHERE LOWER(category_name) = LOWER(?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCategory(rs) : null;
            }
        }
    }

    public List<ReimbursementCategory> getAllCategories() throws SQLException {
        List<ReimbursementCategory> categories = new ArrayList<>();
        String sql = "SELECT * FROM reimbursement_categories ORDER BY category_id";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) categories.add(mapCategory(rs));
        }
        return categories;
    }

    public boolean updateCategoryLimit(int categoryId, java.math.BigDecimal limit) throws SQLException {
        String sql = "UPDATE reimbursement_categories SET maximum_limit = ? WHERE category_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, limit);
            ps.setInt(2, categoryId);
            return ps.executeUpdate() > 0;
        }
    }

    private ReimbursementCategory mapCategory(ResultSet rs) throws SQLException {
        return new ReimbursementCategory(rs.getInt("category_id"), rs.getString("category_name"),
                rs.getBigDecimal("maximum_limit"), rs.getString("description"));
    }
}
