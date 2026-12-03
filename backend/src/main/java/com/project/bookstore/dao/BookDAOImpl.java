package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.project.bookstore.Database;
import com.project.bookstore.entity.Book;

public class BookDAOImpl implements BookDAO {

    public static final String INSERT = "INSERT INTO Books (Price, Quantity, ISBN, BookStatus, PublisherID) VALUES (?, ?, ?, ?, ?)";
    public static final String SELECT_BY_ID = "SELECT * FROM Books WHERE BookID = ?";
    public static final String UPDATE = "UPDATE Books SET Price = ?, Quantity = ?, ISBN = ?, BookStatus = ?, PublisherID = ? WHERE BookID = ?";
    public static final String DELETE = "DELETE FROM Books WHERE BookID = ?";

    @Override
    public void addBook(Book book) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setFloat(1, book.getPrice());
            ps.setInt(2, book.getQuantity());
            ps.setString(3, book.getISBN());
            ps.setString(4, book.getBookStatus());
            ps.setInt(5, book.getPublisherID());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.setBookID(keys.getInt(1));
                }
            }
        }
    }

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

    @Override
    public void updateBook(Book book) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setFloat(1, book.getPrice());
            ps.setInt(2, book.getQuantity());
            ps.setString(3, book.getISBN());
            ps.setString(4, book.getBookStatus());
            ps.setInt(5, book.getPublisherID());
            ps.setInt(6, book.getBookID());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteBook(int bookID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, bookID);
            ps.executeUpdate();
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("BookID"),
            rs.getFloat("Price"),
            rs.getInt("Quantity"),
            rs.getString("ISBN"),
            rs.getString("BookStatus"),
            rs.getInt("PublisherID"));
    }
}