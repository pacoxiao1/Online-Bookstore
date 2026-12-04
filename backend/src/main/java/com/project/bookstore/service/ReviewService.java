package com.project.bookstore.service;

import static com.project.bookstore.service.UserService.requireText;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.project.bookstore.dao.ReviewDAO;
import com.project.bookstore.dao.ReviewDAOImpl;
import com.project.bookstore.entity.Review;

@Service
public class ReviewService {

    private final ReviewDAO reviewDAO = new ReviewDAOImpl();
    private final BookService bookService;
    private final UserService userService;

    public ReviewService(BookService bookService, UserService userService) {
        this.bookService = bookService;
        this.userService = userService;
    }

    public Review createReview(int userID, int bookID, int rating, String reviewMessage) throws SQLException {
        validateReview(rating, reviewMessage);
        userService.getUser(userID);
        bookService.getBook(bookID);
        Review review = new Review(0, userID, bookID, rating, reviewMessage.trim());
        reviewDAO.addReview(review);
        return review;
    }

    public Review getReview(int reviewID) throws SQLException {
        Review review = reviewDAO.getReviewByID(reviewID);
        if (review == null) {
            throw new IllegalArgumentException("No review found with ID " + reviewID);
        }
        return review;
    }

    public List<Review> getAllReviews() throws SQLException {
        return reviewDAO.getAllReviews();
    }

    public List<Review> getReviewsByUser(int userID) throws SQLException {
        userService.getUser(userID);
        return reviewDAO.getReviewsByUser(userID);
    }

    public List<Review> getReviewsByBook(int bookID) throws SQLException {
        bookService.getBook(bookID);
        return reviewDAO.getReviewsByBook(bookID);
    }

    public Review updateReview(Review review) throws SQLException {
        if (review == null) {
            throw new IllegalArgumentException("Review cannot be null");
        }
        validateReview(review.getRating(), review.getReviewMessage());
        Review existing = getReview(review.getReviewID());
        userService.getUser(review.getUserID());
        bookService.getBook(review.getBookID());
        existing.setUserID(review.getUserID());
        existing.setBookID(review.getBookID());
        existing.setRating(review.getRating());
        existing.setReviewMessage(review.getReviewMessage().trim());
        reviewDAO.updateReview(existing);
        return existing;
    }

    public void deleteReview(int reviewID) throws SQLException {
        getReview(reviewID);
        reviewDAO.deleteReview(reviewID);
    }

    private void validateReview(int rating, String reviewMessage) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        requireText(reviewMessage, "Review message");
    }
}
