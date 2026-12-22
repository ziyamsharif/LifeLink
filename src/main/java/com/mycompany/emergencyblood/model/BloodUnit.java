package com.mycompany.emergencyblood.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class BloodUnit {
    private BloodGroup bloodGroupEnum;
    private String unitId;
    private String collectionDate;
    private String expiryDate;
    private boolean screened;
    private String bankEmail = "";

    public BloodUnit(String unitId, String bloodGroup, String expiryDate, boolean screened) {
        this(unitId, bloodGroup, LocalDate.now().toString(), expiryDate, screened, "");
    }

    public BloodUnit(String unitId, String bloodGroup, String collectionDate, String expiryDate, boolean screened) {
        this(unitId, bloodGroup, collectionDate, expiryDate, screened, "");
    }

    public BloodUnit(String unitId, String bloodGroup, String collectionDate, String expiryDate, boolean screened, String bankEmail) {
        this.unitId = unitId;
        this.bloodGroupEnum = BloodGroup.fromLabel(bloodGroup);
        this.collectionDate = (collectionDate == null || collectionDate.isBlank())
                ? LocalDate.now().toString()
                : collectionDate;
        this.expiryDate = expiryDate;
        this.screened = screened;
        this.bankEmail = bankEmail != null ? bankEmail.trim() : "";
    }

    public String getBloodGroup() {
        return bloodGroupEnum != null ? bloodGroupEnum.getLabel() : "";
    }

    public BloodGroup getBloodGroupEnum() {
        return bloodGroupEnum;
    }

    public String getUnitId() {
        return unitId;
    }

    public String getCollectionDate() {
        return collectionDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public boolean isScreened() {
        return screened;
    }

    public void setScreened(boolean screened) {
        this.screened = screened;
    }

    public String getBankEmail() {
        return bankEmail;
    }

    public void setBankEmail(String bankEmail) {
        this.bankEmail = bankEmail != null ? bankEmail.trim() : "";
    }

    public boolean isExpired() {
        if (expiryDate == null || expiryDate.isBlank()) {
            return true;
        }
        try {
            return LocalDate.parse(expiryDate).isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            return true;
        }
    }

    public boolean isAvailable() {
        return screened && !isExpired();
    }

    @Override
    public String toString() {
        String state = !screened ? "UNSCREENED" : (isExpired() ? "EXPIRED" : "AVAILABLE");
        return unitId + " | " + getBloodGroup()
                + " | Collected: " + collectionDate
                + " | Expiry: " + expiryDate
                + " | Screened: " + screened
                + " | " + state;
    }
}
