package com.mycompany.emergencyblood.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MedicalRestriction {
    private String reason;
    private boolean permanent;
    private String endDate;

    public MedicalRestriction(String reason, boolean permanent, String endDate) {
        this.reason = reason;
        this.permanent = permanent;
        this.endDate = endDate;
    }

    public boolean isActive() {
        if (permanent) {
            return true;
        }
        if (endDate == null || endDate.isBlank()) {
            return true;
        }
        try {
            return !LocalDate.parse(endDate).isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            return true;
        }
    }

    public String getReason() {
        return reason;
    }

    public boolean isPermanent() {
        return permanent;
    }

    public String getEndDate() {
        return endDate;
    }

    @Override
    public String toString() {
        return reason + (permanent ? " (Permanent)" : " (Until: " + endDate + ")");
    }
}
