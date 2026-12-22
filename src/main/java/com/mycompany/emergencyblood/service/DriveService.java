
package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.model.DonationDrive;
import com.mycompany.emergencyblood.repository.DriveRepository;

import java.util.*;

public class DriveService {

    private final DriveRepository repository = new DriveRepository();

    public int add(int organizerId, DonationDrive d) {
        return repository.add(organizerId, d);
    }

    public List<DonationDrive> getAll() {
        return repository.getAll();
    }

    public List<DonationDrive> getByOrganizerEmail(String organizerEmail) {
        return repository.getByOrganizerEmail(organizerEmail);
    }

    public int totalDrives() {
        return repository.getAll().size();
    }

    public int countRegistrations(int[] registrations) {
        int total = 0;

        for (int n : registrations) {
            total += n;
        }
        return total;
    }

    public DonationDrive findDriveRecursive(int id) {
        return findDriveRecursive(repository.getAll(), id, 0);
    }

    private DonationDrive findDriveRecursive(
            List<DonationDrive> drives,
            int id,
            int index) 
    {
        if (index >= drives.size()) {
            return null;
        }

        if (drives.get(index).getId() == id) {
            return drives.get(index);
        }

        return findDriveRecursive(drives, id, index + 1);
    }
}
