package com.reimbursement.model;

import java.math.BigDecimal;

public class ReimbursementCategory {
    private int categoryId;
    private String categoryName;
    private BigDecimal maximumLimit;
    private String description;

    public ReimbursementCategory() {}

    public ReimbursementCategory(int categoryId, String categoryName,
                                 BigDecimal maximumLimit, String description) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.maximumLimit = maximumLimit;
        this.description = description;
    }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public BigDecimal getMaximumLimit() { return maximumLimit; }
    public void setMaximumLimit(BigDecimal maximumLimit) { this.maximumLimit = maximumLimit; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return categoryId + " - " + categoryName + " (Limit: " + maximumLimit + ") - " + description;
    }
}
