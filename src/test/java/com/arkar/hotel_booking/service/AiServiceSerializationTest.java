package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.review.ReviewSummaryResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiServiceSerializationTest {

    @Test
    void testDirectCastFailsWithoutTypeInfo() {
        ObjectMapper objectMapper = new ObjectMapper();
        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer(objectMapper);

        ReviewSummaryResponse original = new ReviewSummaryResponse(
                "POSITIVE",
                4.5,
                List.of("Clean rooms", "Good service"),
                List.of("Small pool"),
                true
        );

        byte[] bytes = serializer.serialize(original);
        Object deserialized = serializer.deserialize(bytes);

        // Deserialized is LinkedHashMap, direct cast throws ClassCastException!
        assertThrows(ClassCastException.class, () -> {
            ReviewSummaryResponse directCast = (ReviewSummaryResponse) deserialized;
        });
    }

    @Test
    void testObjectMapperConvertValueFixesIssue() {
        ObjectMapper objectMapper = new ObjectMapper();
        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer(objectMapper);

        ReviewSummaryResponse original = new ReviewSummaryResponse(
                "POSITIVE",
                4.5,
                List.of("Clean rooms", "Good service"),
                List.of("Small pool"),
                true
        );

        byte[] bytes = serializer.serialize(original);
        Object deserialized = serializer.deserialize(bytes);

        ReviewSummaryResponse converted = objectMapper.convertValue(deserialized, ReviewSummaryResponse.class);

        assertEquals(original.sentiment(), converted.sentiment());
        assertEquals(original.averageRating(), converted.averageRating());
        assertEquals(original.strengths(), converted.strengths());
        assertEquals(original.weaknesses(), converted.weaknesses());
        assertEquals(original.recommend(), converted.recommend());
    }
}
