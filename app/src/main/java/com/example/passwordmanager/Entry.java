package com.example.passwordmanager;

// One saved item: a website password or a Wi-Fi network.
public class Entry {

    public static final String TYPE_ACCOUNT = "account";
    public static final String TYPE_WIFI = "wifi";

    private final String id;
    private final String type;
    private final String site;        // website name, or Wi-Fi network name
    private final String username;
    private final String password;
    private final boolean deleted;
    private final long deletedAt;     // time of deletion in milliseconds
    private String issue;             // security problem text, null = no problem

    public Entry(String id, String type, String site, String username,
                 String password, boolean deleted, long deletedAt) {
        this.id = id;
        this.type = type;
        this.site = site;
        this.username = username;
        this.password = password;
        this.deleted = deleted;
        this.deletedAt = deletedAt;
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public String getSite() { return site; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public boolean isDeleted() { return deleted; }
    public long getDeletedAt() { return deletedAt; }
    public String getIssue() { return issue; }
    public void setIssue(String issue) { this.issue = issue; }
}
