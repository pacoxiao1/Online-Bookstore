package com.project.bookstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.project.bookstore.entity.Book;

public interface BookDAO {
    void addBook(Book book) throws SQLException;
    Book getBookByID(int bookID) throws SQLException;
    List<Book> getAllBooks() throws SQLException;
    void deleteBook(int bookID) throws SQLException;
    void updateBook(Book book) throws SQLException;
}
