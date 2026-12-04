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

    // SQL QUERY CONSTANTS
    private static final String INSERT = "INSERT INTO Publishers (PublisherName, PublishLanguage) VALUES (?, ?)";

    private static final String SELECT_BY_ID = "SELECT * FROM Publishers WHERE PublisherID = ?";

    private static final String SELECT_ALL = "SELECT * FROM Publishers ORDER BY PublisherID";

    private static final String UPDATE = "UPDATE Publishers SET PublisherName = ?, PublishLanguage = ? WHERE PublisherID = ?";

    private static final String DELETE = "DELETE FROM Publishers WHERE PublisherID = ?";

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