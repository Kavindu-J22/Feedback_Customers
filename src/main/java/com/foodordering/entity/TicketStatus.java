package com.foodordering.entity;

public enum TicketStatus {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    CLOSED("Closed");
    
    private final String displayName;
    
    TicketStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getCssClass() {
        switch (this) {
            case OPEN: return "badge-success";
            case IN_PROGRESS: return "badge-warning";
            case RESOLVED: return "badge-info";
            case CLOSED: return "badge-secondary";
            default: return "badge-secondary";
        }
    }
}
