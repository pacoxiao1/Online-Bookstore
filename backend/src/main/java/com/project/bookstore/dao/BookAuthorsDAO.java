package com.project.bookstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.project.bookstore.entity.Author;
import com.project.bookstore.entity.Book;

public interface BookAuthorsDAO {
    void addBookAuthor(int bookID, int authorID) throws SQLException;
    boolean removeBookAuthor(int bookID, int authorID) throws SQLException;
    boolean linkExists(int bookID, int authorID) throws SQLException;
    List<Author> getAuthorsByBook(int bookID) throws SQLException;
    List<Book> getBooksByAuthor(int authorID) throws SQLException;
}
