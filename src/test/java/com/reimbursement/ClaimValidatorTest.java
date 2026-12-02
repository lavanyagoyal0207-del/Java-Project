package com.reimbursement;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClaimValidatorTest {
    private final ClaimValidator validator = new ClaimValidator();

    @Test
    void rejectsNegativeAmount() {
        ReimbursementClaim claim = validClaim();
        claim.setAmount(new BigDecimal("-500"));
        assertThrows(InvalidClaimException.class, () -> validator.validateRequiredFields(claim));
    }

    @Test
    void rejectsZeroAmount() {
        ReimbursementClaim claim = validClaim();
        claim.setAmount(BigDecimal.ZERO);
        assertThrows(InvalidClaimException.class, () -> validator.validateRequiredFields(claim));
    }

    @Test
    void rejectsAmountsThatCannotBeStoredPrecisely() {
        ReimbursementClaim claim = validClaim();
        claim.setAmount(new BigDecimal("2000.001"));
        assertThrows(InvalidClaimException.class, () -> validator.validateRequiredFields(claim));

        claim.setAmount(new BigDecimal("100000000.00"));
        assertThrows(InvalidClaimException.class, () -> validator.validateRequiredFields(claim));

        claim.setAmount(new BigDecimal("2000.000"));
        assertDoesNotThrow(() -> validator.validateRequiredFields(claim));
    }

    @Test
    void rejectsDescriptionAndReceiptLongerThanDatabaseColumns() {
        ReimbursementClaim claim = validClaim();
        claim.setDescription("x".repeat(501));
        assertThrows(InvalidClaimException.class, () -> validator.validateRequiredFields(claim));

        claim.setDescription("Valid description");
        claim.setReceiptReference("x".repeat(151));
        assertThrows(InvalidClaimException.class, () -> validator.validateRequiredFields(claim));
    }

    @Test
    void rejectsAmountAboveCategoryLimit() {
        ReimbursementClaim claim = validClaim();
        claim.setAmount(new BigDecimal("7000"));
        ReimbursementCategory category = new ReimbursementCategory(
                1, "Travel", new BigDecimal("5000"), "Travel");
        assertThrows(ClaimLimitExceededException.class,
                () -> validator.validateAmount(claim, category));
    }

    @Test
    void rejectsMissingReceipt() {
        ReimbursementClaim claim = validClaim();
        claim.setReceiptReference("");
        assertThrows(InvalidClaimException.class, () -> validator.validateRequiredFields(claim));
    }

    @Test
    void rejectsNullClaim() {
        assertThrows(InvalidClaimException.class, () -> validator.validateRequiredFields(null));
    }

    @Test
    void rejectsNullAmountInputs() {
        ReimbursementCategory category = new ReimbursementCategory(
                1, "Travel", new BigDecimal("5000"), "Travel");
        assertThrows(InvalidClaimException.class, () -> validator.validateAmount(null, category));
        assertThrows(InvalidClaimException.class, () -> validator.validateAmount(validClaim(), null));
        ReimbursementClaim claim = validClaim();
        claim.setAmount(null);
        assertThrows(InvalidClaimException.class, () -> validator.validateAmount(claim, category));
        category.setMaximumLimit(null);
        assertThrows(InvalidClaimException.class, () -> validator.validateAmount(validClaim(), category));
        category.setMaximumLimit(BigDecimal.ZERO);
        assertThrows(InvalidClaimException.class, () -> validator.validateAmount(validClaim(), category));
    }

    @Test
    void rejectsNullExpenseDate() {
        assertThrows(InvalidClaimException.class, () -> validator.validateDate(null));
    }

    @Test
    void rejectsFutureDate() {
        assertThrows(InvalidClaimException.class,
                () -> validator.validateDate(LocalDate.now().plusDays(1)));
    }

    @Test
    void acceptsValidClaimAtCategoryLimit() {
        ReimbursementClaim claim = validClaim();
        claim.setAmount(new BigDecimal("5000"));
        ReimbursementCategory category = new ReimbursementCategory(
                1, "Travel", new BigDecimal("5000"), "Travel");

        assertDoesNotThrow(() -> {
            validator.validateRequiredFields(claim);
            validator.validateEmployee(true);
            validator.validateCategory(category);
            validator.validateAmount(claim, category);
            validator.validateDate(claim.getExpenseDate());
            validator.validateDuplicate(false);
        });
    }

    @Test
    void rejectsUnregisteredEmployee() {
        assertThrows(EmployeeNotFoundException.class, () -> validator.validateEmployee(false));
    }

    @Test
    void rejectsUnknownCategory() {
        assertThrows(InvalidClaimException.class, () -> validator.validateCategory(null));
    }

    @Test
    void rejectsDuplicateClaim() {
        assertThrows(DuplicateClaimException.class, () -> validator.validateDuplicate(true));
    }

    private ReimbursementClaim validClaim() {
        return new ReimbursementClaim(101, 1, new BigDecimal("2000"),
                LocalDate.now().minusDays(1), "Taxi fare", "TR-001");
    }
}
