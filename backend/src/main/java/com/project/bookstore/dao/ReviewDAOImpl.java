package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.bookstore.Database;
import com.project.bookstore.entity.Review;

public class ReviewDAOImpl implements ReviewDAO {

    // SQL for create, read, update and delete on the Reviews table
    private static final String INSERT = "INSERT INTO Reviews (UserID, BookID, Rating, ReviewMessage) VALUES (?, ?, ?, ?)";
    private static final String SELECT_BY_ID = "SELECT * FROM Reviews WHERE ReviewID = ?";
    private static final String SELECT_BY_USER = "SELECT * FROM Reviews WHERE UserID = ?";
    private static final String SELECT_BY_BOOK = "SELECT * FROM Reviews WHERE BookID = ?";
    private static final String SELECT_ALL = "SELECT * FROM Reviews ORDER BY ReviewID";
    private static final String UPDATE = "UPDATE Reviews SET UserID = ?, BookID = ?, Rating = ?, ReviewMessage = ? WHERE ReviewID = ?";
    private static final String DELETE = "DELETE FROM Reviews WHERE ReviewID = ?";

    // Inserts a new review and returns its generated ReviewID
    @Override
    public int addReview(Review review) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, review.getUserID());
            ps.setInt(2, review.getBookID());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getReviewMessage());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    review.setReviewID(keys.getInt(1));
                }
            }

            return review.getReviewID();
        }
    }

    // Returns the review with the given ID, or null if none exists
    @Override
    public Review getReviewByID(int reviewID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {

            ps.setInt(1, reviewID);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // Returns all reviews written by a user
    @Override
    public List<Review> getReviewsByUser(int userID) throws SQLException {
        List<Review> reviews = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_USER)) {

            ps.setInt(1, userID);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapRow(rs));
                }
            }
        }

        return reviews;
    }

    // Returns all reviews for a book
    @Override
    public List<Review> getReviewsByBook(int bookID) throws SQLException {
        List<Review> reviews = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_BOOK)) {

            ps.setInt(1, bookID);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapRow(rs));
                }
            }
        }

        return reviews;
    }

    // Returns every review, ordered by ID
    @Override
    public List<Review> getAllReviews() throws SQLException {
        List<Review> reviews = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reviews.add(mapRow(rs));
            }
        }

        return reviews;
    }

    // Overwrites the review's columns; returns false if the ID doesn't exist
    @Override
    public boolean updateReview(Review review) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setInt(1, review.getUserID());
            ps.setInt(2, review.getBookID());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getReviewMessage());
            ps.setInt(5, review.getReviewID());

            return ps.executeUpdate() > 0;
        }
    }

    // Deletes the review; returns false if the ID doesn't exist
    @Override
    public boolean deleteReview(int reviewID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {

            ps.setInt(1, reviewID);

            return ps.executeUpdate() > 0;
        }
    }

    // convert result set to entity
    private Review mapRow(ResultSet rs) throws SQLException {
        return new Review(
                rs.getInt("ReviewID"),
                rs.getInt("UserID"),
                rs.getInt("BookID"),
                rs.getInt("Rating"),
                rs.getString("ReviewMessage"));
    }
}