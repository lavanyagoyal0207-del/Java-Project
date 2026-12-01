package com.reimbursement.service;

import com.reimbursement.dao.DepartmentDAO;
import com.reimbursement.dao.EmployeeDAO;
import com.reimbursement.model.Department;
import com.reimbursement.model.Employee;
import java.sql.SQLException;
import java.util.List;

public class EmployeeService {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    public void registerEmployee(Employee employee) throws SQLException {
        // Check the foreign-key relationship before saving the employee.
        if (departmentDAO.getDepartmentById(employee.getDepartmentId()) == null) {
            throw new SQLException("Department ID " + employee.getDepartmentId() + " does not exist.");
        }
        employeeDAO.addEmployee(employee);
    }

    public Employee getEmployee(int employeeId) throws SQLException {
        return employeeDAO.getEmployeeById(employeeId);
    }

    public List<Employee> getAllEmployees() throws SQLException {
        return employeeDAO.getAllEmployees();
    }

    public boolean updateEmployee(Employee employee) throws SQLException {
        return employeeDAO.updateEmployee(employee);
    }

    public void addDepartment(Department department) throws SQLException {
        departmentDAO.addDepartment(department);
    }

    public List<Department> getAllDepartments() throws SQLException {
        return departmentDAO.getAllDepartments();
    }
}
