package com.mycompany.emergencyblood.service;

public class CompatibilityService implements BloodCompatibility {
    
    @Override
    public boolean canDonateTo(String d, String r) {
        if (d == null || r == null) {
            return false;
        }

        d = d.trim().toUpperCase();
        r = r.trim().toUpperCase();

        if (d.equals("O-")) {
            return true;
        }

        if (d.equals("O+")) {
            return r.equals("O+") || r.equals("A+") ||
                   r.equals("B+") || r.equals("AB+");
        }

        if (d.equals("A-")) {
            return r.equals("A-") || r.equals("A+") ||
                   r.equals("AB-") || r.equals("AB+");
        }

        if (d.equals("A+")) {
            return r.equals("A+") || r.equals("AB+");
        }

        if (d.equals("B-")) {
            return r.equals("B-") || r.equals("B+") ||
                   r.equals("AB-") || r.equals("AB+");
        }

        if (d.equals("B+")) {
            return r.equals("B+") || r.equals("AB+");
        }

        if (d.equals("AB-")) {
            return r.equals("AB-") || r.equals("AB+");
        }

        if (d.equals("AB+")) {
            return r.equals("AB+");
        }

        return false;
    }
}
