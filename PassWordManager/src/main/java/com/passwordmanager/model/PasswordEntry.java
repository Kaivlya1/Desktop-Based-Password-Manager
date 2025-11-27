package com.passwordmanager.model;

public class PasswordEntry {

    private int id;
    private String website;
    private String username;
    private String password; // encrypted password

    public PasswordEntry(int id, String website, String username, String password) {
        this.id = id;
        this.website = website;
        this.username = username;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public String getWebsite() {
        return website;
    }

    public String getUsername() {
        return username;
    }

    // 🔥 THIS METHOD WAS MISSING
    public String getPassword() {
        return password;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
