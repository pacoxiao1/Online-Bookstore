package com.project.bookstore.entity;

public interface ReviewDAO {
    void AddReview(Review review);
    Review getReviewbyID(int ReviewID);
    void deleteReview(Review review);
    void updateReview(Review review);
}
