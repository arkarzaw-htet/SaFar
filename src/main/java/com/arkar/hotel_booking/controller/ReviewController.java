package com.arkar.hotel_booking.controller;

import com.arkar.hotel_booking.dto.review.ReviewResponse;
import com.arkar.hotel_booking.dto.review.ReviewSummaryResponse;
import com.arkar.hotel_booking.entity.Review;
import com.arkar.hotel_booking.service.AiService;
import com.arkar.hotel_booking.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final AiService aiService;


    @PostMapping
    public Review createReview(@RequestBody Review review) {
        return reviewService.createReview(review);
    }

    @GetMapping
    public List<ReviewResponse> getAllReviews() {
        return reviewService.getAllReviews();
    }
    @GetMapping(params = "id")
    public List<ReviewResponse> getReviewsById(@RequestParam Long id) {
        return reviewService.getAllReviews(id);
    }
    @GetMapping("/{id}/summary")
    public ReviewSummaryResponse getSummaryOfHotel(@PathVariable Long id){
        return aiService.getHotelReviewSummary(id);
    }


    @DeleteMapping("/{id}")
    public void deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
    }

}