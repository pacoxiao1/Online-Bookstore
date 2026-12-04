package com.project.bookstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.project.bookstore.entity.Review;

public interface ReviewDAO {
    // Create: inserts the review, sets its generated ID, and returns that ID
    int addReview(Review review) throws SQLException;
    
    // Read: returns null / empty list when no row matches
    Review getReviewByID(int ReviewID) throws SQLException;
    List<Review> getReviewsByUser(int UserID) throws SQLException;
    List<Review> getReviewsByBook(int BookID) throws SQLException;
    List<Review> getAllReviews() throws SQLException;

    // Update / Delete: return true if a row was changed
    boolean updateReview(Review review) throws SQLException;
    boolean deleteReview(int ReviewID) throws SQLException;
}
