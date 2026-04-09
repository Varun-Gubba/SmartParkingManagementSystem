package com.parking.models;

public class Notification {
    private int notificationId;
    private int userId;
    private String bookingId;
    private String type;
    private String message;
    private String createdAt;
    private boolean isRead;

    public Notification(int userId, String bookingId, String type, String message, String createdAt) {
        this.userId = userId;
        this.bookingId = bookingId;
        this.type = type;
        this.message = message;
        this.createdAt = createdAt;
        this.isRead = false;
    }

    public Notification(int notificationId, int userId, String bookingId, String type, String message, String createdAt, boolean isRead) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.bookingId = bookingId;
        this.type = type;
        this.message = message;
        this.createdAt = createdAt;
        this.isRead = isRead;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public int getUserId() {
        return userId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
