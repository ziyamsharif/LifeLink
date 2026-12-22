package com.mycompany.emergencyblood.model;

public enum UrgencyLevel {
    CRITICAL(1),
    HIGH(2),
    MEDIUM(3),
    LOW(4);

    private final int priorityRank;

    UrgencyLevel(int priorityRank) {
        this.priorityRank = priorityRank;
    }

    public int getPriorityRank() {
        return priorityRank;
    }

    public static UrgencyLevel fromLabel(String value) {
        if (value == null) {
            return LOW;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return LOW;
        }
    }
}
