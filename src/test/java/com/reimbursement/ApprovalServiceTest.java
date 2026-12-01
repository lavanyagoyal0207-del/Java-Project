package com.reimbursement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApprovalServiceTest {
    @Test
    void allowsExistingWorkflowTransitions() {
        assertTrue(ApprovalService.isValidTransition(ClaimStatus.SUBMITTED, ClaimStatus.UNDER_REVIEW));
        assertTrue(ApprovalService.isValidTransition(ClaimStatus.SUBMITTED, ClaimStatus.APPROVED));
        assertTrue(ApprovalService.isValidTransition(ClaimStatus.SUBMITTED, ClaimStatus.REJECTED));
        assertTrue(ApprovalService.isValidTransition(ClaimStatus.UNDER_REVIEW, ClaimStatus.APPROVED));
        assertTrue(ApprovalService.isValidTransition(ClaimStatus.UNDER_REVIEW, ClaimStatus.REJECTED));
        assertTrue(ApprovalService.isValidTransition(ClaimStatus.APPROVED, ClaimStatus.REIMBURSED));
    }

    @Test
    void rejectsInvalidAndTerminalTransitions() {
        assertFalse(ApprovalService.isValidTransition(ClaimStatus.SUBMITTED, ClaimStatus.REIMBURSED));
        assertFalse(ApprovalService.isValidTransition(ClaimStatus.UNDER_REVIEW, ClaimStatus.REIMBURSED));
        assertFalse(ApprovalService.isValidTransition(ClaimStatus.APPROVED, ClaimStatus.REJECTED));
        assertFalse(ApprovalService.isValidTransition(ClaimStatus.REJECTED, ClaimStatus.APPROVED));
        assertFalse(ApprovalService.isValidTransition(ClaimStatus.REIMBURSED, ClaimStatus.APPROVED));
    }
}
