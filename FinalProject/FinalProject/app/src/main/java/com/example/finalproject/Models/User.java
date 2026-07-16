package com.example.finalproject.Models;

public class User {
    private String name;
    private String email;
    private String phone; // Thêm số điện thoại
    private String password;
    private String role;

    public User(String name, String email, String phone, String password) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = "User";
    }

    public User(String name, String email, String phone, String password, String role) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role != null ? role : "User";
    }

    public void setRole(String role) {
        this.role = role;
    }
}