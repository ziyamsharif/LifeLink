package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.model.BloodRequest;
import com.mycompany.emergencyblood.model.NormalUser;

// Strategy pattern interface for interchangeable donor ranking rules.
public interface RankingStrategy {
    double calculateScore(NormalUser donor, BloodRequest request, double distanceKm, double maxKm);
    String getName();
}
