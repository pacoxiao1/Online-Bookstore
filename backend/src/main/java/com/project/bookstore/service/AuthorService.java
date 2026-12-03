package com.project.bookstore.service;

import java.sql.SQLException;

import com.project.bookstore.dao.AuthorDAO;
import com.project.bookstore.dao.AuthorDAOImpl;
import com.project.bookstore.entity.Author;

public class AuthorService {

    private final AuthorDAO authorDAO;

    public AuthorService() {
        this(new AuthorDAOImpl());
    }

    public AuthorService(AuthorDAO authorDAO) {
        this.authorDAO = authorDAO;
    }

    public Author createAuthor(String firstName, String lastName, String penName) throws SQLException {
        validateName(firstName, lastName);
        Author author = new Author(0, firstName.trim(), lastName.trim(), penName);
        authorDAO.addAuthor(author); // sets the generated AuthorID on the object
        return author;
    }

    public Author getAuthor(int authorID) throws SQLException {
        Author author = authorDAO.getAuthorByID(authorID);
        if (author == null) {
            throw new IllegalArgumentException("No author found with ID " + authorID);
        }
        return author;
    }

    public void updateAuthor(Author author) throws SQLException {
        if (author == null) {
            throw new IllegalArgumentException("Author cannot be null");
        }
        validateName(author.getFirstName(), author.getLastName());
        getAuthor(author.getAuthorID()); // makes sure the author exists first
        authorDAO.updateAuthor(author);
    }

    public void deleteAuthor(int authorID) throws SQLException {
        getAuthor(authorID); // makes sure the author exists first
        authorDAO.deleteAuthor(authorID);
    }

    private void validateName(String firstName, String lastName) {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
    }
}