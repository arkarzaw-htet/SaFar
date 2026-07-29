package com.arkar.hotel_booking.dto.hotel;

import java.math.BigDecimal;
import java.util.List;

public record HotelSearchResponse(
        Long id,
        String name,
        String city,
        String country,
        Integer starRating,
        BigDecimal pricePerNight,
        Integer maxGuestsPerRoom,
        Integer availableRooms,
        List<String> amenities
) {
}
