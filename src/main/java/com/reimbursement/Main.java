package com.reimbursement;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final InputUtil INPUT = new InputUtil(SCANNER);
    private static final EmployeeService EMPLOYEE_SERVICE = new EmployeeService();
    private static final ClaimService CLAIM_SERVICE = new ClaimService();
    private static final ApprovalService APPROVAL_SERVICE = new ApprovalService();
    private static final ReportService REPORT_SERVICE = new ReportService();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMainMenu();
            switch (INPUT.readMenuChoice()) {
                case 1 -> employeeMenu();
                case 2 -> submitClaim();
                case 3 -> viewEmployeeClaims();
                case 4 -> viewAllClaims();
                case 5 -> viewSubmittedClaims();
                case 6 -> approveClaim();
                case 7 -> rejectClaim();
                case 8 -> reimburseClaim();
                case 9 -> reportMenu();
                case 10 -> viewClaimHistory();
                case 11 -> running = false;
                default -> System.out.println("Invalid menu choice.");
            }
        }
        System.out.println("Thank you for using Office Reimbursement Claim Validator.");
        SCANNER.close();
    }

    private static void printMainMenu() {
        System.out.println("\n========================================");
        System.out.println("   OFFICE REIMBURSEMENT CLAIM VALIDATOR");
        System.out.println("========================================");
        System.out.println("1. Employee Management");
        System.out.println("2. Submit Reimbursement Claim");
        System.out.println("3. View Employee Claims");
        System.out.println("4. View All Claims");
        System.out.println("5. Review Claims (Manager)");
        System.out.println("6. Approve Claim");
        System.out.println("7. Reject Claim");
        System.out.println("8. Mark Claim as Reimbursed");
        System.out.println("9. Generate Reports");
        System.out.println("10. View Claim History");
        System.out.println("11. Exit");
    }

    private static void employeeMenu() {
        System.out.println("\n1. Register Employee");
        System.out.println("2. View Employee");
        System.out.println("3. View All Employees");
        System.out.println("4. View Departments");
        int choice = INPUT.readMenuChoice();
        try {
            if (choice == 1) {
                EMPLOYEE_SERVICE.getAllDepartments().forEach(System.out::println);
                Employee employee = new Employee(
                        INPUT.readInt("Employee ID: "),
                        INPUT.readLine("Employee name: "),
                        INPUT.readLine("Email: "),
                        INPUT.readInt("Department ID: "));
                EMPLOYEE_SERVICE.registerEmployee(employee);
                System.out.println("Employee registered successfully.");
            } else if (choice == 2) {
                Employee employee = EMPLOYEE_SERVICE.getEmployee(INPUT.readInt("Employee ID: "));
                System.out.println(employee == null ? "Employee not found." : employee);
            } else if (choice == 3) {
                EMPLOYEE_SERVICE.getAllEmployees().forEach(System.out::println);
            } else if (choice == 4) {
                EMPLOYEE_SERVICE.getAllDepartments().forEach(System.out::println);
            } else {
                System.out.println("Invalid employee menu choice.");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void submitClaim() {
        // Show claim-rule errors separately from database failures.
        try {
            CLAIM_SERVICE.getAllCategories().forEach(System.out::println);
            ReimbursementClaim claim = new ReimbursementClaim(
                    INPUT.readInt("Employee ID: "),
                    INPUT.readInt("Category ID: "),
                    INPUT.readBigDecimal("Claim amount: "),
                    INPUT.readDate("Expense date (YYYY-MM-DD): "),
                    INPUT.readLine("Description: "),
                    INPUT.readLine("Receipt reference: "));
            int claimId = CLAIM_SERVICE.submitClaim(claim);
            System.out.println("Claim submitted successfully. Claim ID: " + claimId);
        } catch (ClaimLimitExceededException | DuplicateClaimException
                 | InvalidClaimException | EmployeeNotFoundException e) {
            System.out.println("Claim rejected: " + e.getMessage());
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void viewEmployeeClaims() {
        try {
            int employeeId = INPUT.readInt("Employee ID: ");
            List<ReimbursementClaim> claims = CLAIM_SERVICE.getClaimsByEmployee(employeeId);
            if (claims.isEmpty()) System.out.println("No claims found for this employee.");
            else claims.forEach(System.out::println);
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void viewAllClaims() {
        try {
            List<ReimbursementClaim> claims = CLAIM_SERVICE.getAllClaims();
            if (claims.isEmpty()) System.out.println("No claims found.");
            else claims.forEach(System.out::println);
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void viewSubmittedClaims() {
        try {
            List<ReimbursementClaim> claims = APPROVAL_SERVICE.getSubmittedClaims();
            if (claims.isEmpty()) {
                System.out.println("No submitted claims awaiting review.");
            } else {
                claims.forEach(ReimbursementClaim::displayClaimDetails);
                int claimId = INPUT.readInt("Enter claim ID to move to UNDER_REVIEW (0 to cancel): ");
                if (claimId > 0) {
                    String remarks = INPUT.readLine("Review remarks: ");
                    APPROVAL_SERVICE.moveToUnderReview(claimId, remarks);
                    System.out.println("Claim #" + claimId + " moved to UNDER_REVIEW.");
                }
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void approveClaim() {
        try {
            int claimId = INPUT.readInt("Claim ID: ");
            String remarks = INPUT.readLine("Approval remarks: ");
            APPROVAL_SERVICE.approveClaim(claimId, remarks);
            System.out.println("Claim #" + claimId + " approved.");
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void rejectClaim() {
        try {
            int claimId = INPUT.readInt("Claim ID: ");
            String remarks = INPUT.readLine("Rejection reason: ");
            APPROVAL_SERVICE.rejectClaim(claimId, remarks);
            System.out.println("Claim #" + claimId + " rejected.");
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void reimburseClaim() {
        try {
            int claimId = INPUT.readInt("Approved claim ID: ");
            String remarks = INPUT.readLine("Payment remarks: ");
            APPROVAL_SERVICE.markAsReimbursed(claimId, remarks);
            System.out.println("Claim #" + claimId + " marked as reimbursed.");
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void reportMenu() {
        System.out.println("\n1. Employee-wise report");
        System.out.println("2. Department-wise report");
        System.out.println("3. Pending claims");
        System.out.println("4. Approved claims");
        System.out.println("5. Rejected claims");
        System.out.println("6. Approved and reimbursed totals");
        System.out.println("7. Reimbursed claims");
        int choice = INPUT.readMenuChoice();
        try {
            switch (choice) {
                case 1 -> {
                    Map<Integer, java.math.BigDecimal> report = REPORT_SERVICE.employeeWiseReport();
                    report.forEach((id, amount) -> System.out.println("Employee " + id + ": " + amount));
                }
                case 2 -> {
                    Map<Integer, java.math.BigDecimal> report = REPORT_SERVICE.departmentWiseReport();
                    report.forEach((id, amount) -> System.out.println("Department " + id + ": " + amount));
                }
                case 3 -> REPORT_SERVICE.pendingClaims().forEach(System.out::println);
                case 4 -> REPORT_SERVICE.claimsByStatus("APPROVED").forEach(System.out::println);
                case 5 -> REPORT_SERVICE.claimsByStatus("REJECTED").forEach(System.out::println);
                case 6 -> {
                    System.out.println("Approved total: " + REPORT_SERVICE.totalApprovedAmount());
                    System.out.println("Reimbursed total: " + REPORT_SERVICE.totalReimbursementAmount());
                }
                case 7 -> REPORT_SERVICE.claimsByStatus("REIMBURSED").forEach(System.out::println);
                default -> System.out.println("Invalid report choice.");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void viewClaimHistory() {
        try {
            int claimId = INPUT.readInt("Claim ID: ");
            List<ClaimHistory> history = APPROVAL_SERVICE.getHistory(claimId);
            if (history.isEmpty()) System.out.println("No status history found.");
            else history.forEach(System.out::println);
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void printDatabaseError(SQLException e) {
        System.out.println("Database error: " + e.getMessage());
    }
}
