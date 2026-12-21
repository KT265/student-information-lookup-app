package com.example.myapplication.model;

import com.google.gson.annotations.SerializedName;

public class Admin {
    @SerializedName("admin_id")
    private int adminId;

    @SerializedName("username")
    private String username;

    @SerializedName("full_name")
    private String fullName;

    public Admin() {
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
