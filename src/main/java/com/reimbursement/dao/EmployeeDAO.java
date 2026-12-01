package com.reimbursement.dao;

import com.reimbursement.database.DatabaseConnection;
import com.reimbursement.model.Employee;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    public void addEmployee(Employee employee) throws SQLException {
        String sql = "INSERT INTO employees (employee_id, employee_name, email, department_id) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employee.getEmployeeId());
            ps.setString(2, employee.getEmployeeName());
            ps.setString(3, employee.getEmail());
            ps.setInt(4, employee.getDepartmentId());
            ps.executeUpdate();
        }
    }

    public Employee getEmployeeById(int employeeId) throws SQLException {
        String sql = "SELECT * FROM employees WHERE employee_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapEmployee(rs) : null;
            }
        }
    }

    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY employee_id";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) employees.add(mapEmployee(rs));
        }
        return employees;
    }

    public boolean updateEmployee(Employee employee) throws SQLException {
        String sql = "UPDATE employees SET employee_name = ?, email = ?, department_id = ? WHERE employee_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, employee.getEmployeeName());
            ps.setString(2, employee.getEmail());
            ps.setInt(3, employee.getDepartmentId());
            ps.setInt(4, employee.getEmployeeId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteEmployee(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            return ps.executeUpdate() > 0;
        }
    }

    private Employee mapEmployee(ResultSet rs) throws SQLException {
        return new Employee(rs.getInt("employee_id"), rs.getString("employee_name"),
                rs.getString("email"), rs.getInt("department_id"));
    }
}
