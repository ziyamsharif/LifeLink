package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.model.BloodRequest;
import com.mycompany.emergencyblood.model.NormalUser;

// Balanced weighted scoring across compatibility, availability, distance, and urgency.
public class UrgencyWeightedStrategy implements RankingStrategy {
    @Override
    public double calculateScore(NormalUser donor, BloodRequest request, double distanceKm, double maxKm) {
        double compatibilityScore = donor.getBloodGroup().equalsIgnoreCase(request.getBloodGroup()) ? 35.0 : 25.0;
        double availabilityScore = donor.isAvailable() ? 20.0 : 0.0;
        double proximityRatio = Math.max(0.0, 1.0 - (distanceKm / maxKm));
        double distanceScore = proximityRatio * 30.0;
        double urgencyScore = switch (request.getUrgencyEnum()) {
            case CRITICAL -> 15.0;
            case HIGH -> 12.0;
            case MEDIUM -> 8.0;
            case LOW -> 5.0;
        };
        return compatibilityScore + availabilityScore + distanceScore + urgencyScore;
    }

    @Override
    public String getName() {
        return "Balanced (Compatibility + Distance + Urgency)";
    }
}
