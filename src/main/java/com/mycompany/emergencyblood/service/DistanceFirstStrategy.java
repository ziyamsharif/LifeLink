package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.model.BloodRequest;
import com.mycompany.emergencyblood.model.NormalUser;

// Prioritizes the closest eligible donor first.
public class DistanceFirstStrategy implements RankingStrategy {
    @Override
    public double calculateScore(NormalUser donor, BloodRequest request, double distanceKm, double maxKm) {
        double proximityRatio = Math.max(0.0, 1.0 - (distanceKm / maxKm));
        double distanceScore = proximityRatio * 70.0;
        double localityBonus = 0.0;
        if (donor.getLocation() != null && request.getLocation() != null) {
            if (!donor.getLocation().getArea().isBlank()
                    && donor.getLocation().getArea().equalsIgnoreCase(request.getLocation().getArea())) {
                localityBonus += 5.0;
            } else if (!donor.getLocation().getCity().isBlank()
                    && donor.getLocation().getCity().equalsIgnoreCase(request.getLocation().getCity())) {
                localityBonus += 2.5;
            }
        }
        double exactMatchBonus = donor.getBloodGroup().equalsIgnoreCase(request.getBloodGroup()) ? 15.0 : 10.0;
        double availabilityScore = donor.isAvailable() ? 10.0 : 0.0;
        return distanceScore + localityBonus + exactMatchBonus + availabilityScore;
    }

    @Override
    public String getName() {
        return "Nearest Donor First";
    }
}
