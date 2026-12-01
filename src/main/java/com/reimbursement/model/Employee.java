package com.reimbursement.model;

public class Employee {
    private int employeeId;
    private String employeeName;
    private String email;
    private int departmentId;

    public Employee() {}

    public Employee(int employeeId, String employeeName, String email, int departmentId) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.email = email;
        this.departmentId = departmentId;
    }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }

    public void displayEmployeeInfo() {
        System.out.printf("Employee ID: %d | Name: %s | Email: %s | Department ID: %d%n",
                employeeId, employeeName, email, departmentId);
    }

    @Override
    public String toString() {
        return employeeId + " - " + employeeName + " (" + email + "), Department " + departmentId;
    }
}
