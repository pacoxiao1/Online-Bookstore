package com.project.bookstore.entity;

public class Author{
    int AuthorID;
    String FirstName;
    String LastName;
    String PenName;

    public Author(int AuthorID, String FirstName, String LastName, String PenName){
        this.AuthorID = AuthorID;
        this.FirstName = FirstName;
        this.LastName = LastName;
        this.PenName = PenName;
    }
    
    public int getAuthorID() { return AuthorID; }
    public String getFirstName() { return FirstName; }
    public String getLastName() { return LastName; }
    public String getPenName() { return PenName; }

    public void setAuthorID(int AuthorID) { this.AuthorID = AuthorID; }
    public void setFirstName(String FirstName) { this.FirstName = FirstName; }
    public void setLastName(String LastName) { this.LastName = LastName; }
    public void setPenName(String PenName) { this.PenName = PenName; }
}