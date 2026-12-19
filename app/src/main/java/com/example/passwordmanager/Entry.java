package com.example.passwordmanager;

public class Entry {
    private String id;
    private String site;
    private String username;
    private String password;

    public Entry(String id, String site, String username, String password) {
        this.id = id;
        this.site = site;
        this.username = username;
        this.password = password;
    }

    public String getId() { return id; }
    public String getSite() { return site; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    @Override
    public String toString() {
        return site;
    }
}