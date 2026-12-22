package com.mycompany.emergencyblood.model;

public enum RequestStatus {
    SUBMITTED,
    MATCHING,
    ACCEPTED,
    BLOOD_ARRANGED,
    COMPLETED;

    public static RequestStatus fromLabel(String value) {
        if (value == null || value.isBlank()) {
            return SUBMITTED;
        }
        String clean = value.trim().toUpperCase().replace(" ", "_");
        if ("ACTIVE".equals(clean)) {
            return SUBMITTED;
        }
        try {
            return valueOf(clean);
        } catch (IllegalArgumentException e) {
            return SUBMITTED;
        }
    }
}
