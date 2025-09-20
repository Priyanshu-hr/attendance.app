package com.android.attendancemanagementsystem.pojo;

public class Teacher {
    String name, email, phone, password;
    int branch, approved;

    public Teacher() {
    }

    public Teacher(String name, String email, String phone, String password, int branch, int approved) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.branch = branch;
        this.approved = approved;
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

    public int getBranch() {
        return branch;
    }

    public int getApproved() {
        return approved;
    }
}
