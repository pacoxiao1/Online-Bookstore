package com.project.bookstore.entity;
public class Review {
    int ReviewID;
    int UserID;
    int BookID;
    int Rating;
    String ReviewMessage;

    public Review() {}

    public Review(int ReviewID, int UserID, int BookID, int Rating, String ReviewMessage) {
        this.ReviewID = ReviewID;
        this.UserID = UserID;
        this.BookID = BookID;
        this.Rating = Rating;
        this.ReviewMessage = ReviewMessage;
    }

    public int getReviewID() { return ReviewID; }
    public int getUserID() { return UserID; }
    public int getBookID() { return BookID; }
    public int getRating() { return Rating; }
    public String getReviewMessage() { return ReviewMessage; }

    public void setReviewID(int ReviewID) { this.ReviewID = ReviewID; }
    public void setUserID(int UserID) { this.UserID = UserID; }
    public void setBookID(int BookID) { this.BookID = BookID; }
    public void setRating(int Rating) { this.Rating = Rating; }
    public void setReviewMessage(String ReviewMessage) { this.ReviewMessage = ReviewMessage; }
} 