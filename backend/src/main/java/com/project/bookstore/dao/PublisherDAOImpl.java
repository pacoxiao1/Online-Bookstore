package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.bookstore.Database;
import com.project.bookstore.entity.Publisher;

public class PublisherDAOImpl implements PublisherDAO {

    // SQL for create, read, update and delete on the Publishers table
    private static final String INSERT = "INSERT INTO Publishers (PublisherName, PublishLanguage) VALUES (?, ?)";

    private static final String SELECT_BY_ID = "SELECT * FROM Publishers WHERE PublisherID = ?";

    private static final String SELECT_ALL = "SELECT * FROM Publishers ORDER BY PublisherID";

    private static final String UPDATE = "UPDATE Publishers SET PublisherName = ?, PublishLanguage = ? WHERE PublisherID = ?";

    private static final String DELETE = "DELETE FROM Publishers WHERE PublisherID = ?";

    // Inserts a new publisher and returns its generated PublisherID
    @Override
    public int addPublisher(Publisher publisher) throws SQLException {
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

            return publisher.getPublisherID();
        }
    }

    // Returns the publisher with the given ID, or null if none exists
    @Override
    public Publisher getPublisher(int PublisherID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {

            ps.setInt(1, PublisherID);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // Returns every publisher, ordered by ID
    @Override
    public List<Publisher> getAllPublishers() throws SQLException {
        List<Publisher> publishers = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                publishers.add(mapRow(rs));
            }
        }

        return publishers;
    }

    // Updates the publisher's name and language; returns false if the ID doesn't exist
    @Override
    public boolean updatePublisher(Publisher publisher) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setString(1, publisher.getPublisherName());
            ps.setString(2, publisher.getPublisherLanguage());
            ps.setInt(3, publisher.getPublisherID());

            return ps.executeUpdate() > 0;
        }
    }

    // Deletes the publisher; returns false if the ID doesn't exist
    @Override
    public boolean deletePublisher(int PublisherID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {

            ps.setInt(1, PublisherID);

            return ps.executeUpdate() > 0;
        }
    }

    // convert result set to entity
    private Publisher mapRow(ResultSet rs) throws SQLException {
        return new Publisher(
                rs.getInt("PublisherID"),
                rs.getString("PublisherName"),
                rs.getString("PublishLanguage"));
    }
}