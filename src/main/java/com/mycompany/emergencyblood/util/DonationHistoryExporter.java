package com.mycompany.emergencyblood.util;

import com.mycompany.emergencyblood.model.Donation;
import com.mycompany.emergencyblood.model.NormalUser;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Demonstrates OOP encapsulation + abstraction (Exportable) + Java file writing.
public class DonationHistoryExporter implements Exportable {
    private final NormalUser donor;

    public DonationHistoryExporter(NormalUser donor) {
        if (donor == null) {
            throw new IllegalArgumentException("Donor cannot be null.");
        }
        this.donor = donor;
    }

    public String buildReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("     DONATION HISTORY REPORT\n");
        sb.append("========================================\n");
        sb.append("Donor Name    : ").append(donor.getName()).append("\n");
        sb.append("Email         : ").append(donor.getEmail()).append("\n");
        sb.append("Blood Group   : ").append(donor.getBloodGroup()).append("\n");
        sb.append("Total Donations: ").append(donor.getDonations()).append("\n");
        sb.append("Last Donation : ").append(
                donor.getLastDonationDate() == null || donor.getLastDonationDate().isBlank()
                        ? "None"
                        : donor.getLastDonationDate()
        ).append("\n");
        sb.append("Exported At   : ").append(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        ).append("\n");
        sb.append("----------------------------------------\n");

        List<Donation> history = donor.getDonationHistory();
        if (history.isEmpty()) {
            sb.append("No donation records found.\n");
        } else {
            int i = 1;
            for (Donation d : history) {
                sb.append(i++).append(". ").append(d.toString()).append("\n");
            }
        }
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public void exportToFile(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IOException("Export file path cannot be empty.");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(buildReport());
        }
    }
}
