package com.reimbursement.model;

import java.time.LocalDateTime;

public class ClaimHistory {
    private int historyId;
    private int claimId;
    private ClaimStatus previousStatus;
    private ClaimStatus newStatus;
    private LocalDateTime changedAt;
    private String remarks;

    public ClaimHistory() {}

    public ClaimHistory(int claimId, ClaimStatus previousStatus,
                        ClaimStatus newStatus, String remarks) {
        this.claimId = claimId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.remarks = remarks;
    }

    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }
    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }
    public ClaimStatus getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(ClaimStatus previousStatus) { this.previousStatus = previousStatus; }
    public ClaimStatus getNewStatus() { return newStatus; }
    public void setNewStatus(ClaimStatus newStatus) { this.newStatus = newStatus; }
    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    @Override
    public String toString() {
        return "History #" + historyId + ": Claim #" + claimId + " " + previousStatus
                + " -> " + newStatus + " at " + changedAt + " (" + remarks + ")";
    }
}
