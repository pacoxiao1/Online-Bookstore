package com.project.bookstore.entity;
public class Publisher{
    int PublisherID;
    String PublisherName;
    String PublisherLanguage;

    public Publisher() {}
    
    public Publisher(int PublisherID, String PublisherName, String PublisherLanguage){
        this.PublisherID = PublisherID;
        this.PublisherName = PublisherName;
        this.PublisherLanguage = PublisherLanguage;
    }

    public int getPublisherID() { return PublisherID; }
    public String getPublisherName() { return PublisherName; }
    public String getPublisherLanguage() { return PublisherLanguage; }

    public void setPublisherID(int PublisherID) { this.PublisherID = PublisherID; }
    public void setPublisherName(String PublisherName) { this.PublisherName = PublisherName; }
    public void setPublisherLanguage(String PublisherLanguage) { this.PublisherLanguage = PublisherLanguage; }
}