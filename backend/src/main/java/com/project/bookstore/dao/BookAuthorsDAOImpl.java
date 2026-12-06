package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.project.bookstore.Database;
import com.project.bookstore.entity.Author;
import com.project.bookstore.entity.Book;

public class BookAuthorsDAOImpl implements BookAuthorsDAO {

    // SQL for the BookAuthors link table; the last two join it to Authors or Books
    private static final String INSERT = "INSERT INTO BookAuthors (BookID, AuthorID) VALUES (?, ?)";
    private static final String DELETE = "DELETE FROM BookAuthors WHERE BookID = ? AND AuthorID = ?";
    private static final String EXISTS = "SELECT 1 FROM BookAuthors WHERE BookID = ? AND AuthorID = ?";
    private static final String AUTHORS_BY_BOOK =
            "SELECT a.AuthorID, a.FirstName, a.LastName, a.PenName FROM Authors a "
                    + "JOIN BookAuthors ba ON a.AuthorID = ba.AuthorID "
                    + "WHERE ba.BookID = ? ORDER BY a.AuthorID";
    private static final String BOOKS_BY_AUTHOR =
            "SELECT b.BookID, b.Title, b.Price, b.Genre, b.Quantity, b.Isbn, b.BookStatus, b.PublisherID FROM Books b "
                    + "JOIN BookAuthors ba ON b.BookID = ba.BookID "
                    + "WHERE ba.AuthorID = ? ORDER BY b.BookID";

    // Links an author to a book
    @Override
    public void addBookAuthor(int bookID, int authorID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setInt(1, bookID);
            ps.setInt(2, authorID);
            ps.executeUpdate();
        }
    }

    // Removes the link between a book and an author; returns false if there was no link
    @Override
    public boolean removeBookAuthor(int bookID, int authorID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, bookID);
            ps.setInt(2, authorID);
            return ps.executeUpdate() > 0;
        }
    }

    // Checks whether the book and author are already linked
    @Override
    public boolean linkExists(int bookID, int authorID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS)) {
            ps.setInt(1, bookID);
            ps.setInt(2, authorID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Returns all authors of a book
    @Override
    public List<Author> getAuthorsByBook(int bookID) throws SQLException {
        List<Author> authors = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(AUTHORS_BY_BOOK)) {
            ps.setInt(1, bookID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    authors.add(new Author(
                            rs.getInt("AuthorID"),
                            rs.getString("FirstName"),
                            rs.getString("LastName"),
                            rs.getString("PenName")));
                }
            }
        }
        return authors;
    }

    // Returns all books written by an author
    @Override
    public List<Book> getBooksByAuthor(int authorID) throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(BOOKS_BY_AUTHOR)) {
            ps.setInt(1, authorID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(new Book(
                            rs.getInt("BookID"),
                            rs.getString("Title"),
                            rs.getFloat("Price"),
                            rs.getString("Genre"),
                            rs.getInt("Quantity"),
                            rs.getString("Isbn"),
                            rs.getString("BookStatus"),
                            rs.getInt("PublisherID")));
                }
            }
        }
        return books;
    }
}
