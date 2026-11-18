package com.project.bookstore.entity;

public class Book{
    int BookID;
    float price;
    int quantity;
    String ISBN;
    String BookStatus;
    int PublisherID;

    public Book(int BookID, float price, int quantity, String ISBN, String BookStatus, int PublisherID){
        this.BookID = BookID;
        this.price = price; 
        this.quantity = quantity;
        this.ISBN = ISBN;
        this.BookStatus = BookStatus;
        this.PublisherID = PublisherID;
    }

    public int getBookID() { return BookID; }
    public float getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getISBN() { return ISBN; }
    public String getBookStatus() { return BookStatus; }
    public int getPublisherID() { return PublisherID; }

    public void setBookID(int BookID) { this.BookID = BookID; }
    public void setPrice(float price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setISBN(String ISBN) { this.ISBN = ISBN; }
    public void setBookStatus(String BookStatus) { this.BookStatus = BookStatus; }
    public void setPublisherID(int PublisherID) { this.PublisherID = PublisherID; }
}
    