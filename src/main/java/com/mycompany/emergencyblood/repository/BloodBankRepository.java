package com.mycompany.emergencyblood.repository;

import com.mycompany.emergencyblood.model.BloodUnit;
import com.mycompany.emergencyblood.util.Database;
import java.util.ArrayList;
import java.util.List;

public class BloodBankRepository {
    private final List<BloodUnit> units = new ArrayList<>();

    public BloodBankRepository() {
        List<BloodUnit> loaded = Database.getBloodUnits();
        if (!loaded.isEmpty()) {
            units.addAll(loaded);
            return;
        }
        units.add(new BloodUnit("U001", "O+", "2026-12-10", "2027-01-15", true));
        units.add(new BloodUnit("U002", "A+", "2026-12-15", "2027-02-10", true));
        units.add(new BloodUnit("U003", "B+", "2026-12-18", "2027-03-01", false));
        units.add(new BloodUnit("U004", "O-", "2023-11-20", "2024-01-01", true));
    }

    public void add(BloodUnit u) {
        units.add(u);
        Database.saveBloodUnit(u);
    }

    public List<BloodUnit> getAll() {
        return units;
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
