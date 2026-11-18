package com.project.bookstore.entity;

public class BookAuthors {
    int BookID;
    int AuthorID;

    public BookAuthors(int BookID, int AuthorID) {
        this.BookID = BookID;
        this.AuthorID = AuthorID;
    }

    public int getBookID() { return BookID; }
    public int getAuthorID() { return AuthorID; }

    public void setBookID(int BookID) { this.BookID = BookID; }
    public void setAuthorID(int AuthorID) { this.AuthorID = AuthorID; }
}