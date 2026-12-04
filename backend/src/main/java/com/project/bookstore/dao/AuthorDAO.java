package com.project.bookstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.project.bookstore.entity.Author;

public interface AuthorDAO {
    void addAuthor(Author author) throws SQLException;
    Author getAuthorByID(int AuthorID) throws SQLException;
    List<Author> getAllAuthors() throws SQLException;
    void deleteAuthor(int authorID) throws SQLException;
    void updateAuthor(Author author) throws SQLException;
}
