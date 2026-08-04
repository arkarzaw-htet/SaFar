package com.arkar.hotel_booking.dto.review;

import lombok.Builder;

@Builder
public record ReviewResponse(
        Long id,
        Integer rating,
        String comment,
        String username,
        Long hotelId
) {}