package com.foodordering.entity;

public enum Priority {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4),
    CRITICAL("Critical", 5);
    
    private final String displayName;
    private final int level;
    
    Priority(String displayName, int level) {
        this.displayName = displayName;
        this.level = level;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getLevel() {
        return level;
    }
    
    public String getCssClass() {
        switch (this) {
            case LOW: return "badge-secondary";
            case MEDIUM: return "badge-info";
            case HIGH: return "badge-warning";
            case URGENT: return "badge-danger";
            case CRITICAL: return "badge-dark";
            default: return "badge-secondary";
        }
    }
}
