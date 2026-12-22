package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.model.Notification;
import com.mycompany.emergencyblood.model.User;
import com.mycompany.emergencyblood.util.Database;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {
    private final List<Notification> allNotifications = new ArrayList<>();
    private int nextId = 1;

    public NotificationService() {
        List<Notification> loaded = Database.getNotifications();
        allNotifications.addAll(loaded);
        for (Notification n : loaded) {
            if (n.getId() >= nextId) {
                nextId = n.getId() + 1;
            }
        }
    }

    public Notification sendNotification(User recipient, int requestId, String message, String status) {
        if (recipient == null) {
            return null;
        }
        Notification n = new Notification(nextId++, recipient.getEmail(), requestId, message, status);
        allNotifications.add(n);
        recipient.receiveNotification(n);
        Database.saveNotification(n);
        return n;
    }

    public List<Notification> getNotificationsFor(String email) {
        List<Notification> result = new ArrayList<>();
        if (email == null) {
            return result;
        }
        for (Notification n : allNotifications) {
            if (n.getRecipientEmail().equalsIgnoreCase(email)) {
                result.add(n);
            }
        }
        return result;
    }

    public boolean respond(int notificationId, String recipientEmail, String response) {
        for (Notification n : allNotifications) {
            if (n.getId() == notificationId && n.getRecipientEmail().equalsIgnoreCase(recipientEmail)) {
                n.setStatus(response);
                Database.saveNotification(n);
                return true;
            }
        }
        return false;
    }

    public List<Notification> getAllNotifications() {
        return allNotifications;
    }
}
