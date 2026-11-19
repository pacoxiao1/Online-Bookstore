package com.project.bookstore.entity;

public interface AuthorDAO {
    void addAuthor(Author author);
    Author getAuthorByID(int AuthorID);
    void deleteAuthor(Author author);
    void updateAuthor(Author author);
}
