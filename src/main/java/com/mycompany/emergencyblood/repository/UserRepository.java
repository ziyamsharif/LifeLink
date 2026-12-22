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
        // Fallback Admin if DB is unavailable.
        Admin admin = new Admin(1, "System Admin", "admin@demo.com", "03444444444", Validation.hashPassword("1234"));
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
