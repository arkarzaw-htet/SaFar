package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.entity.Review;
import com.arkar.hotel_booking.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public Review createReview(Review review) {
        return reviewRepository.save(review);
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public List<Review> getAllReviews(Long id) {
        return reviewRepository.findById(id).stream().toList();
    }


    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }
}