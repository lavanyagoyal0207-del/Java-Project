package com.reimbursement;

public class ClaimLimitExceededException extends Exception {
    public ClaimLimitExceededException(String message) { super(message); }
}
