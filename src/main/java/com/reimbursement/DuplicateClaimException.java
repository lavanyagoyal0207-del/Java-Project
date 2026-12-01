package com.reimbursement;

public class DuplicateClaimException extends Exception {
    public DuplicateClaimException(String message) { super(message); }
    public DuplicateClaimException(String message, Throwable cause) { super(message, cause); }
}
