package com.arkar.hotel_booking.dto.hotel;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalTime;
import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class HotelResponse {

    private Long id;

    private String name;

    private String description;

    private String address;

    private String city;

    private String country;

    private Double latitude;

    private Double longitude;

    private Integer starRating;

    private LocalTime checkInTime;

    private LocalTime checkOutTime;

    private BigDecimal pricePerNight;

    private Integer maxGuestsPerRoom;

    private Integer totalRooms;

    private Long ownerId;

    private List<Long> amenityIds;
}
