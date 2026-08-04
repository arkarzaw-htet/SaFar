package com.arkar.hotel_booking.controller;

import com.arkar.hotel_booking.dto.booking.BookingCreateRequest;
import com.arkar.hotel_booking.dto.booking.BookingResponse;
import com.arkar.hotel_booking.dto.booking.BookingSummaryResponse;
import com.arkar.hotel_booking.dto.booking.BookingUpdateRequest;
import com.arkar.hotel_booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /**
     * User creates a booking.
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public BookingResponse createBooking(
            Authentication authentication,
            @Valid @RequestBody BookingCreateRequest request
    ) {
        Long userId = (Long) authentication.getPrincipal();
        return bookingService.createBooking(userId, request);
    }

    /**
     * Logged-in user sees only his bookings.
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public List<BookingSummaryResponse> getMyBookings(
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();
        return bookingService.getMyBookings(userId);
    }

    /**
     * Owner sees bookings for hotels he owns.
     */
    @GetMapping("/owner")
    @PreAuthorize("hasRole('OWNER')")
    public List<BookingSummaryResponse> getOwnerBookings(
            Authentication authentication
    ) {
        Long ownerId = (Long) authentication.getPrincipal();
        return bookingService.getOwnerBookings(ownerId);
    }

    /**
     * Admin sees every booking.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<BookingSummaryResponse> getAllBookings() {
        return bookingService.getAllBookings();
    }

    /**
     * Booking details.
     * Service will check whether the user is allowed to view it.
     */
    @GetMapping("/{id}")
    public BookingResponse getBooking(
            Authentication authentication,
            @PathVariable Long id
    ) {
        Long userId = (Long) authentication.getPrincipal();
        return bookingService.getBooking(userId, id);
    }

    /**
     * Update booking.
     * Service verifies ownership.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public BookingResponse updateBooking(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody BookingUpdateRequest request
    ) {
        Long userId = (Long) authentication.getPrincipal();
        return bookingService.updateBooking(userId, id, request);
    }

    /**
     * Cancel booking.
     * Service verifies ownership.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public void cancelBooking(
            Authentication authentication,
            @PathVariable Long id
    ) {
        Long userId = (Long) authentication.getPrincipal();
        bookingService.cancelBooking(userId, id);
    }
}