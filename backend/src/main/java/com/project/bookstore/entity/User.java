package com.project.bookstore.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class User {
    private int userID;
    private String firstName;
    private String lastName;
    private String email;
    // block password from included in responses
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    private boolean isStaff;

    public User() {}

    // Jackson must build request JSON with the no-arg constructor + setters, not this one
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    public User(int userID, String firstName, String lastName, String email, String password, boolean isStaff) {
        this.userID = userID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.isStaff = isStaff;
    }

    // Getters
    public int getUserID() { return userID; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public boolean isStaff() { return isStaff; }

    // Setters
    public void setUserID(int userID) { this.userID = userID; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setStaff(boolean staff) { isStaff = staff; }
}
