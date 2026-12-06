package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.bookstore.Database;
import com.project.bookstore.entity.Book;

public class BookDAOImpl implements BookDAO {

    // SQL for create, read, update and delete on the Books table
    public static final String INSERT = "INSERT INTO Books (Title, Price, Genre, Quantity, Isbn, BookStatus, PublisherID) VALUES (?, ?, ?, ?, ?, ?, ?)";
    public static final String SELECT_BY_ID = "SELECT * FROM Books WHERE BookID = ?";
    public static final String SELECT_ALL = "SELECT * FROM Books ORDER BY BookID";
    public static final String UPDATE = "UPDATE Books SET Title = ?, Price = ?, Genre = ?, Quantity = ?, Isbn = ?, BookStatus = ?, PublisherID = ? WHERE BookID = ?";
    public static final String DELETE = "DELETE FROM Books WHERE BookID = ?";

    // Inserts a new book and stores the generated BookID back on the object
    @Override
    public void addBook(Book book) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getTitle());
            ps.setFloat(2, book.getPrice());
            ps.setString(3, book.getGenre());
            ps.setInt(4, book.getQuantity());
            ps.setString(5, book.getISBN());
            ps.setString(6, book.getBookStatus());
            ps.setInt(7, book.getPublisherID());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.setBookID(keys.getInt(1));
                }
            }
        }
    }

    // Returns the book with the given ID, or null if none exists
    @Override
    public Book getBookByID(int bookID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, bookID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // Returns every book, ordered by ID
    @Override
    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        }
        return books;
    }

    // Overwrites all of the book's columns using its BookID
    @Override
    public void updateBook(Book book) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, book.getTitle());
            ps.setFloat(2, book.getPrice());
            ps.setString(3, book.getGenre());
            ps.setInt(4, book.getQuantity());
            ps.setString(5, book.getISBN());
            ps.setString(6, book.getBookStatus());
            ps.setInt(7, book.getPublisherID());
            ps.setInt(8, book.getBookID());
            ps.executeUpdate();
        }
    }

    // Deletes the book with the given ID
    @Override
    public void deleteBook(int bookID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, bookID);
            ps.executeUpdate();
        }
    }

    // convert result set to entity
    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("BookID"),
            rs.getString("Title"),
            rs.getFloat("Price"),
            rs.getString("Genre"),
            rs.getInt("Quantity"),
            rs.getString("Isbn"),
            rs.getString("BookStatus"),
            rs.getInt("PublisherID"));
    }
}
