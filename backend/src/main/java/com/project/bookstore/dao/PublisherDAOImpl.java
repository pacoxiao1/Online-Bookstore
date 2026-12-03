package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.project.bookstore.Database;
import com.project.bookstore.entity.Publisher;

public class PublisherDAOImpl implements PublisherDAO {

    public static final String INSERT = "INSERT INTO Publishers (PublisherName, PublisherLanguage) VALUES (?, ?)";
    public static final String SELECT_BY_ID = "SELECT * FROM Publishers WHERE PublisherID = ?";
    public static final String UPDATE = "UPDATE Publishers SET PublisherName = ?, PublisherLanguage = ? WHERE PublisherID = ?";
    public static final String DELETE = "DELETE FROM Publishers WHERE PublisherID = ?";

    @Override
    public void addPublisher(Publisher publisher) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, publisher.getPublisherName());
            ps.setString(2, publisher.getPublisherLanguage());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    publisher.setPublisherID(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public Publisher getPublisherByID(int publisherID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, publisherID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public void updatePublisher(Publisher publisher) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, publisher.getPublisherName());
            ps.setString(2, publisher.getPublisherLanguage());
            ps.setInt(3, publisher.getPublisherID());
            ps.executeUpdate();
        }
    }

    @Override
    public void deletePublisher(int publisherID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, publisherID);
            ps.executeUpdate();
        }
    }

    private Publisher mapRow(ResultSet rs) throws SQLException {
        return new Publisher(
            rs.getInt("PublisherID"),
            rs.getString("PublisherName"),
            rs.getString("PublisherLanguage"));
    }
}