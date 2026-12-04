package com.project.bookstore.entity;
public class Book{
    int BookID;
    String title;
    float price;
    String genre;
    int quantity;
    String ISBN;
    String BookStatus;
    int PublisherID;

    public Book(int BookID, String title, float price, String genre, int quantity, String ISBN, String BookStatus, int PublisherID){
        this.BookID = BookID;
        this.title = title;
        this.price = price;
        this.genre = genre;
        this.quantity = quantity;
        this.ISBN = ISBN;
        this.BookStatus = BookStatus;
        this.PublisherID = PublisherID;
    }

    public int getBookID() { return BookID; }
    public String getTitle() { return title; }
    public float getPrice() { return price; }
    public String getGenre() { return genre; }
    public int getQuantity() { return quantity; }
    public String getISBN() { return ISBN; }
    public String getBookStatus() { return BookStatus; }
    public int getPublisherID() { return PublisherID; }

    public void setBookID(int BookID) { this.BookID = BookID; }
    public void setTitle(String title) { this.title = title; }
    public void setPrice(float price) { this.price = price; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setISBN(String ISBN) { this.ISBN = ISBN; }
    public void setBookStatus(String BookStatus) { this.BookStatus = BookStatus; }
    public void setPublisherID(int PublisherID) { this.PublisherID = PublisherID; }
}
