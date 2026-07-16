package com.example.finalproject.Models;

import java.io.Serializable;

public class Category implements Serializable {
    private int id;
    private String title;
    private String pic;

    public Category(int id, String title, String pic) {
        this.id = id;
        this.title = title;
        this.pic = pic;
    }

    // Constructor với hai tham số
    public Category(String title, String pic) {
        this.id = 0; // Giá trị mặc định, có thể thay đổi nếu cần
        this.title = title;
        this.pic = pic;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getPic() {
        return pic;
    }
}