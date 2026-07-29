package com.arkar.hotel_booking.exception;

public class HotelFullyBookedException extends RuntimeException {

    public HotelFullyBookedException(Long hotelId) {
        super("Hotel with ID " + hotelId + " does not have enough rooms available for those dates.");
    }
}
