package com.globaldocs.model;

public enum DocumentStatus {
    PENDING("Pending"),
    VALIDATING("Validating"),
    PROCESSING("Processing"),
    COMPLETED("Completed"),
    ERROR("Error"),
    REJECTED("Rejected");

    private final String displayName;

    DocumentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
