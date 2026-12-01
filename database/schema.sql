CREATE DATABASE IF NOT EXISTS office_reimbursement_db;
USE office_reimbursement_db;

CREATE TABLE IF NOT EXISTS departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    department_id INT NOT NULL,
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
);

CREATE TABLE IF NOT EXISTS reimbursement_categories (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    maximum_limit DECIMAL(10,2) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS reimbursement_claims (
    claim_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    category_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    expense_date DATE NOT NULL,
    description VARCHAR(500) NOT NULL,
    receipt_reference VARCHAR(150) NOT NULL,
    status VARCHAR(30) NOT NULL,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
    FOREIGN KEY (category_id) REFERENCES reimbursement_categories(category_id),
    UNIQUE KEY uq_duplicate_claim (employee_id, category_id, amount, expense_date, receipt_reference)
);

CREATE TABLE IF NOT EXISTS claim_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    claim_id INT NOT NULL,
    previous_status VARCHAR(30) NOT NULL,
    new_status VARCHAR(30) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remarks VARCHAR(500),
    FOREIGN KEY (claim_id) REFERENCES reimbursement_claims(claim_id)
);

INSERT IGNORE INTO departments (department_id, department_name) VALUES
(1, 'Human Resources'), (2, 'Finance'), (3, 'Engineering'), (4, 'Operations');

INSERT IGNORE INTO employees (employee_id, employee_name, email, department_id) VALUES
(101, 'Aarav Sharma', 'aarav@example.com', 3),
(102, 'Meera Patel', 'meera@example.com', 2);

INSERT IGNORE INTO reimbursement_categories
(category_id, category_name, maximum_limit, description) VALUES
(1, 'Travel', 5000.00, 'Business travel expenses'),
(2, 'Food', 1000.00, 'Business meal expenses'),
(3, 'Accommodation', 8000.00, 'Approved lodging expenses'),
(4, 'Office Supplies', 3000.00, 'Office supplies and stationery');
