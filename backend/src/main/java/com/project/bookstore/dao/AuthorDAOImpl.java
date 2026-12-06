package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.bookstore.Database;
import com.project.bookstore.entity.Author;

public class AuthorDAOImpl implements AuthorDAO{

    // SQL for create, read, update and delete on the Authors table
    public static final String INSERT = "INSERT INTO Authors (FirstName, LastName, PenName) VALUES (?, ?, ?)";
    public static final String SELECT_BY_ID = "SELECT * FROM Authors WHERE AuthorID = ?";
    public static final String SELECT_ALL = "SELECT * FROM Authors ORDER BY AuthorID";
    public static final String UPDATE = "UPDATE Authors SET FirstName = ?, LastName = ?, PenName = ? WHERE AuthorID = ?";
    public static final String DELETE = "DELETE FROM Authors WHERE AuthorID = ?";

    // Inserts a new author and stores the generated AuthorID back on the object
    @Override
    public void addAuthor(Author author) throws SQLException{
        try (Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getFirstName());
            ps.setString(2, author.getLastName());
            ps.setString(3, author.getPenName());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()){
                if (keys.next()){
                    author.setAuthorID(keys.getInt(1));
                }
            }
        }

    }

    // Returns the author with the given ID, or null if none exists
    @Override
    public Author getAuthorByID(int AuthorID) throws SQLException{
        try (Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, AuthorID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // Returns every author, ordered by ID
    @Override
    public List<Author> getAllAuthors() throws SQLException {
        List<Author> authors = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                authors.add(mapRow(rs));
            }
        }
        return authors;
    }

    // Deletes the author with the given ID
    @Override
    public void deleteAuthor(int authorID) throws SQLException{
        try (Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, authorID);
            ps.executeUpdate();
        }
    }

    // Overwrites the author's names using its AuthorID
    @Override
    public void updateAuthor(Author author) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, author.getFirstName());
            ps.setString(2, author.getLastName());
            ps.setString(3, author.getPenName());
            ps.setInt(4, author.getAuthorID());
            ps.executeUpdate();
        }
    }

    // convert result set to entity
    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(
            rs.getInt("AuthorID"),
            rs.getString("FirstName"),
            rs.getString("LastName"),
            rs.getString("PenName"));
    }
}
