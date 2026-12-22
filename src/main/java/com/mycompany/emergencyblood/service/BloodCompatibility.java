package com.mycompany.emergencyblood.service;

public interface BloodCompatibility {
    boolean canDonateTo(String donorGroup, String receiverGroup);
}
