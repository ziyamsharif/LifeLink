package com.mycompany.emergencyblood.model;

public enum BloodGroup {
    A_POS("A+"),
    A_NEG("A-"),
    B_POS("B+"),
    B_NEG("B-"),
    AB_POS("AB+"),
    AB_NEG("AB-"),
    O_POS("O+"),
    O_NEG("O-");

    private final String label;

    BloodGroup(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static BloodGroup fromLabel(String value) {
        if (value == null) {
            return null;
        }
        String clean = value.trim().toUpperCase();
        for (BloodGroup g : values()) {
            if (g.label.equals(clean) || g.name().equals(clean)) {
                return g;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
