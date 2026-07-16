package com.example.finalproject.Models;

public class Notification {
    private int id;              // notification_id
    private int orderId;         // order_id
    private String notificationDate; // notification_date
    private String status;       // status
    private boolean isRead;      // is_read
    private String orderDate;    // order_date từ bảng orders

    public Notification(int id, int orderId, String notificationDate, String status, boolean isRead, String orderDate) {
        this.id = id;
        this.orderId = orderId;
        this.notificationDate = notificationDate;
        this.status = status;
        this.isRead = isRead;
        this.orderDate = orderDate;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getNotificationDate() {
        return notificationDate;
    }

    public String getStatus() {
        return status;
    }

    public boolean isRead() {
        return isRead;
    }

    public String getOrderDate() {
        return orderDate;
    }

    // Setters (nếu cần)
    public void setId(int id) {
        this.id = id;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public void setNotificationDate(String notificationDate) {
        this.notificationDate = notificationDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setRead(boolean isRead) {
        this.isRead = isRead;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }
}