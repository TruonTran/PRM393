package com.example.finalproject.Models;

import java.io.Serializable;

public class Food implements Serializable {
    private String title;
    private String pic;
    private String description;
    private Double fee;
    private int numberIncart;
    private int categoryId;
    private int unitStock; // Thêm thuộc tính unitStock

    // Constructor với categoryId và unitStock mặc định là 5
    public Food(String title, String pic, String description, Double fee, int categoryId) {
        this.title = title;
        this.pic = pic;
        this.description = description;
        this.fee = fee;
        this.categoryId = categoryId;
        this.numberIncart = 0;
        this.unitStock = 5; // Mặc định 5
    }

    // Constructor không có numberIncart, với unitStock mặc định là 5
    public Food(String title, String pic, String description, Double fee) {
        this.title = title;
        this.pic = pic;
        this.description = description;
        this.fee = fee;
        this.categoryId = 0;
        this.numberIncart = 0;
        this.unitStock = 5; // Mặc định 5
    }

    // Constructor đầy đủ với tất cả các thuộc tính
    public Food(String title, String pic, String description, Double fee, int numberIncart, int categoryId, int unitStock) {
        this.title = title;
        this.pic = pic;
        this.description = description;
        this.fee = fee;
        this.numberIncart = numberIncart;
        this.categoryId = categoryId;
        this.unitStock = unitStock;
    }

    // Getter và Setter
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPic() { return pic; }
    public void setPic(String pic) { this.pic = pic; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getFee() { return fee; }
    public void setFee(Double fee) { this.fee = fee; }
    public int getNumberIncart() { return numberIncart; }
    public void setNumberIncart(int numberIncart) { this.numberIncart = numberIncart; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public int getUnitStock() { return unitStock; }
    public void setUnitStock(int unitStock) { this.unitStock = unitStock; }
}