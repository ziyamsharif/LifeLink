package com.mycompany.emergencyblood.repository;

import com.mycompany.emergencyblood.model.BloodUnit;
import com.mycompany.emergencyblood.util.Database;
import java.util.ArrayList;
import java.util.List;

public class BloodBankRepository {
    private final List<BloodUnit> units = new ArrayList<>();

    public BloodBankRepository() {
        units.addAll(Database.getBloodUnits());
    }

    public void add(BloodUnit u) {
        units.add(u);
        Database.saveBloodUnit(u);
    }

    public List<BloodUnit> getAll() {
        return units;
    }

    public List<BloodUnit> getByBankEmail(String bankEmail) {
        List<BloodUnit> owned = new ArrayList<>();
        if (bankEmail == null || bankEmail.isBlank()) {
            return owned;
        }
        for (BloodUnit u : units) {
            if (u.getBankEmail() != null && u.getBankEmail().equalsIgnoreCase(bankEmail.trim())) {
                owned.add(u);
            }
        }
        return owned;
    }

    public List<BloodUnit> getAvailableUnits() {
        List<BloodUnit> available = new ArrayList<>();
        for (BloodUnit u : units) {
            if (u.isAvailable()) {
                available.add(u);
            }
        }
        return available;
    }
}
