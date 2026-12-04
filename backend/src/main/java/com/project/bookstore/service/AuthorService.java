package com.project.bookstore.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.bookstore.dao.AuthorDAO;
import com.project.bookstore.dao.AuthorDAOImpl;
import com.project.bookstore.entity.Author;

@Service
public class AuthorService {

    private final AuthorDAO authorDAO;

    @Autowired
    public AuthorService() {
        this(new AuthorDAOImpl());
    }

    public AuthorService(AuthorDAO authorDAO) {
        this.authorDAO = authorDAO;
    }

    public Author createAuthor(String firstName, String lastName, String penName) throws SQLException {
        validateName(firstName, lastName);
        Author author = new Author(0, firstName.trim(), lastName.trim(), requirePenName(penName));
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

    public List<Author> getAllAuthors() throws SQLException {
        return authorDAO.getAllAuthors();
    }

    public void updateAuthor(Author author) throws SQLException {
        if (author == null) {
            throw new IllegalArgumentException("Author cannot be null");
        }
        validateName(author.getFirstName(), author.getLastName());
        getAuthor(author.getAuthorID()); // makes sure the author exists first
        author.setFirstName(author.getFirstName().trim());
        author.setLastName(author.getLastName().trim());
        author.setPenName(requirePenName(author.getPenName()));
        authorDAO.updateAuthor(author);
    }

    public void deleteAuthor(int authorID) throws SQLException {
        getAuthor(authorID); // makes sure the author exists first
        try {
            authorDAO.deleteAuthor(authorID);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY")) {
                throw new IllegalArgumentException("This author is linked to books and can't be deleted");
            }
            throw e;
        }
    }

    private void validateName(String firstName, String lastName) {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
    }

    private String requirePenName(String penName) {
        if (penName == null || penName.isBlank()) {
            throw new IllegalArgumentException("Pen name is required");
        }
        return penName.trim();
    }
}
