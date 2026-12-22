package com.mycompany.emergencyblood.repository;

import com.mycompany.emergencyblood.model.*;
import com.mycompany.emergencyblood.util.Database;
import com.mycompany.emergencyblood.util.Validation;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private final List<User> users = new ArrayList<>();

    public UserRepository() {
        List<User> loaded = Database.getUsers();
        if (!loaded.isEmpty()) {
            users.addAll(loaded);
            return;
        }
        // Fallback defaults if DB is unavailable.
        String defaultHash = Validation.hashPassword("1234");
        NormalUser u1 = new NormalUser(1, "Ali Khan", "user@demo.com", "03000000000", defaultHash, "O+");
        u1.setAvailable(true);
        u1.setLocation(new Location("Latifabad, Hyderabad", 25.3679, 68.3526));
        u1.setVerified(true);
        users.add(u1);

        NormalUser u2 = new NormalUser(4, "Sara Ahmed", "donor2@demo.com", "03333333333", defaultHash, "O-");
        u2.setAvailable(true);
        u2.setLocation(new Location("Clifton, Karachi", 24.8138, 67.0299));
        u2.setVerified(true);
        users.add(u2);

        BloodBank bank = new BloodBank(2, "Bank Manager", "bank@demo.com", "03111111111", defaultHash, "Hyderabad Blood Bank");
        bank.setLocation(new Location("Saddar, Hyderabad", 25.3969, 68.3688));
        bank.setVerified(true);
        users.add(bank);

        Organization org = new Organization(3, "Drive Manager", "org@demo.com", "03222222222", defaultHash, "City Welfare Organization");
        org.setLocation(new Location("Qasimabad, Hyderabad", 25.3944, 68.3340));
        org.setVerified(true);
        users.add(org);

        Admin admin = new Admin(5, "System Admin", "admin@demo.com", "03444444444", defaultHash);
        admin.setLocation(new Location("Hyderabad", 25.3960, 68.3578));
        users.add(admin);
    }

    public int nextId() {
        int max = 0;
        for (User u : users) {
            if (u.getId() > max) {
                max = u.getId();
            }
        }
        return max + 1;
    }

    public void add(User u) {
        users.add(u);
        Database.saveUser(u);
    }

    public void update(User u) {
        Database.saveUser(u);
    }

    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        return null;
    }

    public User authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && Validation.verifyPassword(password, u.getPassword())) {
                if (u.getPassword() == null || !u.getPassword().startsWith("PBKDF2$")) {
                    u.setPassword(Validation.hashPassword(password));
                    update(u);
                }
                return u;
            }
        }
        return null;
    }

    public List<User> getAll() {
        return users;
    }
}
