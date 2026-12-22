package com.mycompany.emergencyblood.util;

import com.mycompany.emergencyblood.model.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AppData {
    private static final String FILE = "emergency_blood_data.txt";

    public static void saveRequests(List<BloodRequest> requests) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(FILE))) {
            for (BloodRequest r : requests) {
                w.write(r.toString());
                w.newLine();
            }
        } catch (IOException e) {
            System.out.println("File save error: " + e.getMessage());
        }
    }

    public static List<String> readSavedRequests() {
        List<String> lines = new ArrayList<>();

        try (BufferedReader r = new BufferedReader(new FileReader(FILE))) {
            String s;
            while ((s = r.readLine()) != null) {
                lines.add(s);
            }
        } catch (FileNotFoundException e) {
            return lines;
        } catch (IOException e) {
            System.out.println("File read error: " + e.getMessage());
        }
        return lines;
    }
}
