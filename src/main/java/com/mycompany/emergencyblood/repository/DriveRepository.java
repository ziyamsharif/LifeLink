package com.mycompany.emergencyblood.repository;

import com.mycompany.emergencyblood.model.DonationDrive;
import com.mycompany.emergencyblood.util.Database;
import java.util.ArrayList;
import java.util.List;

public class DriveRepository {

    public int add(int organizerId, DonationDrive d) {
        return Database.saveDrive(d);
    }

    public List<DonationDrive> getAll() {
        return Database.getDrives();
    }

    public List<DonationDrive> getByOrganizerEmail(String organizerEmail) {
        List<DonationDrive> owned = new ArrayList<>();
        if (organizerEmail == null || organizerEmail.isBlank()) {
            return owned;
        }
        for (DonationDrive d : getAll()) {
            if (d.getOrganizerEmail() != null && d.getOrganizerEmail().equalsIgnoreCase(organizerEmail.trim())) {
                owned.add(d);
            }
        }
        return owned;
    }
}
