package com.arkar.hotel_booking.dto.review;

import java.util.List;

public record ReviewSummaryResponse(
        String sentiment,
        double averageRating,
        List<String> strengths,
        List<String> weaknesses,
        boolean recommend
) {}