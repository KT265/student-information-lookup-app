package com.example.myapplication.model;

import com.google.gson.annotations.SerializedName;

public class ClassInfo {
    @SerializedName("class_code")
    private String classCode;

    @SerializedName("major")
    private String major;

    public ClassInfo() {
    }

    public String getClassCode() {
        return classCode;
    }

    public void setClassCode(String classCode) {
        this.classCode = classCode;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }
}
