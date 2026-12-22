package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.model.MedicalRestriction;
import com.mycompany.emergencyblood.model.NormalUser;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EligibilityService {
    private int waitingDays = 90;

    public boolean isEligible(NormalUser donor) {
        if (donor == null || !donor.isAvailable() || !donor.isVerified()) {
            return false;
        }

        for (MedicalRestriction r : donor.getRestrictions()) {
            if (r.isActive()) {
                return false;
            }
        }

        if (donor.getLastDonationDate() == null || donor.getLastDonationDate().isBlank()) {
            return true;
        }

        try {
            return !LocalDate.parse(donor.getLastDonationDate()).plusDays(waitingDays).isAfter(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public String getIneligibilityReason(NormalUser donor) {
        if (donor == null) {
            return "Donor record missing.";
        }
        if (!donor.isVerified()) {
            return "Account not yet verified by admin.";
        }
        if (!donor.isAvailable()) {
            return "Donor marked unavailable.";
        }
        for (MedicalRestriction r : donor.getRestrictions()) {
            if (r.isActive()) {
                return "Active restriction: " + r;
            }
        }
        if (!isEligible(donor)) {
            return "Waiting period active. Next eligible date: " + nextDonationDate(donor);
        }
        return "Eligible to donate.";
    }

    public String nextDonationDate(NormalUser donor) {
        if (donor == null || donor.getLastDonationDate() == null || donor.getLastDonationDate().isBlank()) {
            return LocalDate.now().toString();
        }

        try {
            return LocalDate.parse(donor.getLastDonationDate()).plusDays(waitingDays).toString();
        } catch (Exception e) {
            return "Unknown";
        }
    }

    public void setWaitingDays(int days) {
        if (days > 0) {
            waitingDays = days;
        }
    }

    public int getWaitingDays() {
        return waitingDays;
    }
}
