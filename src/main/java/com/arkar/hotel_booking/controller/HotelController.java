package com.arkar.hotel_booking.controller;

import com.arkar.hotel_booking.dto.hotel.HotelCreateRequest;
import com.arkar.hotel_booking.dto.hotel.HotelResponse;
import com.arkar.hotel_booking.dto.hotel.HotelSummaryResponse;
import com.arkar.hotel_booking.dto.hotel.HotelUpdateRequest;
import com.arkar.hotel_booking.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    public HotelResponse createHotel(@Valid @RequestBody HotelCreateRequest request) {
        return hotelService.createHotel(request);
    }

    @GetMapping
    public List<HotelSummaryResponse> getAllHotels() {
        return hotelService.getAllHotels();
    }

    @GetMapping("/search")
    public List<com.arkar.hotel_booking.dto.hotel.HotelSearchResponse> searchHotels(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) Integer minRating,
            @RequestParam(required = false) List<Long> amenityIds,
            @RequestParam(required = false) LocalDate checkIn,
            @RequestParam(required = false) LocalDate checkOut,
            @RequestParam(required = false) Integer roomsRequested
    ) {
        return hotelService.searchHotels(city, country, minPrice, maxPrice, guests, minRating,
                amenityIds, checkIn, checkOut, roomsRequested);
    }

    @GetMapping("/{id}")
    public HotelResponse getHotel(@PathVariable Long id) {
        return hotelService.getHotelById(id);
    }

    @PutMapping("/{id}")
    public HotelResponse updateHotel(
            @PathVariable Long id,
            @Valid @RequestBody HotelUpdateRequest request
    ) {
        return hotelService.updateHotel(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
    }
}
