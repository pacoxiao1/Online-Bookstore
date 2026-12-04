package com.project.bookstore.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.bookstore.entity.Review;
import com.project.bookstore.service.ReviewService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    public record ReviewRequest(int userID, int bookID, int rating, String reviewMessage) {}

    @PostMapping
    public Review createReview(@RequestBody ReviewRequest body) throws SQLException {
        return reviewService.createReview(body.userID(), body.bookID(), body.rating(), body.reviewMessage());
    }

    @GetMapping
    public List<Review> getAllReviews() throws SQLException {
        return reviewService.getAllReviews();
    }

    @GetMapping("/user/{userID}")
    public List<Review> getReviewsByUser(@PathVariable int userID) throws SQLException {
        return reviewService.getReviewsByUser(userID);
    }

    @GetMapping("/book/{bookID}")
    public List<Review> getReviewsByBook(@PathVariable int bookID) throws SQLException {
        return reviewService.getReviewsByBook(bookID);
    }

    @GetMapping("/{reviewID}")
    public Review getReview(@PathVariable int reviewID) throws SQLException {
        return reviewService.getReview(reviewID);
    }

    @PutMapping("/{reviewID}")
    public Review updateReview(@PathVariable int reviewID, @RequestBody ReviewRequest body) throws SQLException {
        Review review = new Review(reviewID, body.userID(), body.bookID(), body.rating(), body.reviewMessage());
        return reviewService.updateReview(review);
    }

    @DeleteMapping("/{reviewID}")
    public void deleteReview(@PathVariable int reviewID) throws SQLException {
        reviewService.deleteReview(reviewID);
    }
}
