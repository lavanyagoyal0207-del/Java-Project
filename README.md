# Office Reimbursement Claim Validator

A beginner-friendly Java 17 console application for submitting, validating, approving and reporting employee reimbursement claims using JDBC and MySQL.

## Features

- Employee and department management
- Configurable reimbursement categories and limits
- Claim validation, duplicate detection and custom exceptions
- Submitted/under-review/approved/rejected/reimbursed workflow
- Transactional status updates with claim history
- Employee, department and status reports
- MySQL constraints and prepared SQL statements

## Project structure

The project follows the packages in `pom.xml`: `model`, `dao`, `service`, `validator`, `exception`, `database`, and `util`.

## Database setup

1. Install MySQL 8 or compatible.
2. Run `database/schema.sql` using MySQL Workbench or CLI:
   ```sh
   mysql -u root -p < database/schema.sql
   ```
3. Edit `src/main/resources/db.properties` with local credentials:
   ```properties
   db.url=jdbc:mysql://localhost:3306/office_reimbursement_db
   db.username=root
   db.password=YOUR_PASSWORD
   ```

Do not commit real passwords.

## Compile and run

Requires Java 17 and Maven:

```sh
mvn compile
mvn exec:java -Dexec.mainClass=com.reimbursement.Main
```

Or package and run:

```sh
mvn package
java -cp target/classes com.reimbursement.Main
```

The executable dependencies are not included by the plain `java -cp target/classes` command; Maven Exec is recommended.

## Sample workflow

1. Start the application.
2. Register an employee in Employee Management.
3. Submit claim using employee ID 101 and category ID 1.
4. View all claims and obtain the claim ID.
5. Approve or reject it in the manager menu.
6. Mark an approved claim as reimbursed.
7. Generate reports and view claim history.

Sample valid claim: employee `101`, Travel category `1`, amount `2000`, date `2026-11-30`, receipt `TR-001`.
