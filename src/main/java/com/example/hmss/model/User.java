package com.example.hmss.model;

import java.io.Serializable;
import java.util.Objects;

public abstract class User implements Serializable {
    static private int userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private final String role;


    public User( String username, String password, String fullName, String email,String role) {
        userId++;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role=role;
    }


    // Standard Getters and Setters
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "User{userId='" + userId + "', username='" + username + "', fullName='" + fullName + "', role='" + getRole() + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
}
