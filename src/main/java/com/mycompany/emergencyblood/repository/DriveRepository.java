package com.mycompany.emergencyblood.repository;

import com.mycompany.emergencyblood.model.DonationDrive;
import com.mycompany.emergencyblood.util.Database;
import java.util.List;

public class DriveRepository {

    public int add(int organizerId, DonationDrive d) {
        return Database.saveDrive(d);
    }

    public List<DonationDrive> getAll() {
        return Database.getDrives();
    }
}
