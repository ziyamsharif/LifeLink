package com.mycompany.emergencyblood.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notification {
    private int id;
    private String recipientEmail;
    private int requestId;
    private String message;
    private String createdAt;
    private String status;

    public Notification(int id, String recipientEmail, int requestId, String message, String status) {
        this.id = id;
        this.recipientEmail = recipientEmail;
        this.requestId = requestId;
        this.message = message;
        this.status = status;
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public int getId() {
        return id;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getMessage() {
        return message;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        if (createdAt != null && !createdAt.isBlank()) {
            this.createdAt = createdAt;
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "[#" + id + " | " + status + " | " + createdAt + "] " + message;
    }
}
