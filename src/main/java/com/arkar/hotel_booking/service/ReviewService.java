package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.review.ReviewResponse;
import com.arkar.hotel_booking.entity.Review;
import com.arkar.hotel_booking.repository.ReviewRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public Review createReview(Review review) {
        Review saved = reviewRepository.save(review);

        redisTemplate.delete(
                "hotel:review_summary:" + review.getHotel().getId()
        );

        return saved;    }

    public List<ReviewResponse> getAllReviews() {
        return reviewRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ReviewResponse> getAllReviews(Long id) {
        return reviewRepository.findByHotelId(id).stream().map(this::mapToResponse).toList();
    }


    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }
    private ReviewResponse mapToResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .username(
                        review.getUser().getFirstName()
                                + " " +
                                review.getUser().getLastName()
                )
                .hotelId(review.getHotel().getId())
                .build();
    }
}