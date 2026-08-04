package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.review.ReviewResponse;
import com.arkar.hotel_booking.dto.review.ReviewSummaryResponse;
import com.arkar.hotel_booking.entity.Review;
import com.arkar.hotel_booking.repository.ReviewRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.ai.converter.BeanOutputConverter;

import java.time.Duration;
import java.util.List;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final ReviewRepository reviewRepository;
    private final RedisTemplate<String,Object> redisTemplate;

    public AiService(ChatClient.Builder builder,
                     ReviewRepository reviewRepository, RedisTemplate<String,Object> redisTemplate ) {

        this.chatClient = builder.build();
        this.reviewRepository = reviewRepository;
        this.redisTemplate = redisTemplate;
    }
    public ReviewSummaryResponse getHotelReviewSummary(Long hotelId) {
        String key = "hotel:review_summary:" + hotelId;


        ReviewSummaryResponse cached =
                (ReviewSummaryResponse) redisTemplate
                        .opsForValue()
                        .get(key);


        if (cached != null) {
            return cached;
        }

        List<Review> reviews = reviewRepository.findByHotelId(hotelId);

        if (reviews.isEmpty()) {
            return new ReviewSummaryResponse(
                    "Review Not Found",
                    0,
                    List.of(),
                    List.of(),
                    false
            );
        }

        String reviewText = reviews.stream()
                .map(review ->
                        "Rating: " + review.getRating()
                                + "/5\nComment: " + review.getComment())
                .reduce("", (a, b) -> a + "\n\n" + b);


        BeanOutputConverter<ReviewSummaryResponse> converter =
                new BeanOutputConverter<>(ReviewSummaryResponse.class);


        String prompt = """
            You are an expert travel assistant.

            Analyze these hotel reviews.

            Return ONLY JSON.

            %s

            Reviews:

            %s
            """.formatted(
                converter.getFormat(),
                reviewText
        );


        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();


        ReviewSummaryResponse summary = converter.convert(response);
        redisTemplate.opsForValue()
                .set(
                        key,
                        summary,
                        Duration.ofHours(24)
                );

        return summary;
    }

}
