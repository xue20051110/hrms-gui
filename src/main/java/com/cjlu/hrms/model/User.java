package com.cjlu.hrms.model;

/** An application account. Passwords are stored as SHA-256(salt + password), never in clear text. */
public class User {

    private final String username;
    private final String displayName;
    private final String role;
    private final String salt;
    private final String passwordHash;

    public User(String username, String displayName, String role, String salt, String passwordHash) {
        this.username = username;
        this.displayName = displayName;
        this.role = role;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRole() {
        return role;
    }

    public String getSalt() {
        return salt;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}