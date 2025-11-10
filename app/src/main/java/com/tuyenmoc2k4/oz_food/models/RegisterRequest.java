package com.tuyenmoc2k4.oz_food.models;

public class RegisterRequest {
    private String fullname;
    private String email;
    private String passwd;
    private String phone;
    private String address;
    private String avatar;

    public RegisterRequest(String fullname, String email, String passwd, String phone) {
        this.fullname = fullname;
        this.email = email;
        this.passwd = passwd;
        this.phone = phone;
    }

    // Getters and setters
    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
