package com.example.finalproject.Models;

import java.util.ArrayList;

public class Order {
    private int id;
    private String userEmail;
    private String orderName;
    private String categoryName;
    private String status;
    private double totalFee;
    private String orderDate; // Thêm thuộc tính orderDate
    private String address; // Thêm thuộc tính address
    private float rating;
    private ArrayList<Food> foodItems; // Danh sách món ăn trong đơn hàng


    public Order(int id, String userEmail, String orderName, String status, double totalFee) {
        this.id = id;
        this.userEmail = userEmail;
        this.orderName = orderName;
        this.status = status;
        this.totalFee = totalFee;
        this.foodItems = new ArrayList<>();
        this.rating = -1; // Mặc định chưa đánh giá
    }

    public Order(int id, String userEmail, String orderName, String status, double totalFee, ArrayList<Food> foodItems) {
        this.id = id;
        this.userEmail = userEmail;
        this.orderName = orderName;
        this.status = status;
        this.totalFee = totalFee;
        this.foodItems = foodItems != null ? foodItems : new ArrayList<>();
        this.rating = -1; // Mặc định chưa đánh giá
    }

    // Getter và Setter cho orderDate
    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }
    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    // Các getter/setter khác
    public int getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getOrderName() { return orderName; }
    public String getCategoryName() { return categoryName; }
    public String getStatus() { return status; }
    public double getTotalFee() { return totalFee; }
    // Getter và Setter cho address
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
    public ArrayList<Food> getFoodItems() { return foodItems; }
    public void setFoodItems(ArrayList<Food> foodItems) { this.foodItems = foodItems; }
}