package com.project.bookstore.entity;

public interface BookDAO {
    void addBook(Book book);
    Book getBookbyID(int bookID);
    void deleteBook(Book book);
    void updateBook(Book book);
}
