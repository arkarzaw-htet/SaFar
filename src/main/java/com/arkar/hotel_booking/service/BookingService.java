package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.booking.BookingCreateRequest;
import com.arkar.hotel_booking.dto.booking.BookingResponse;
import com.arkar.hotel_booking.dto.booking.BookingSummaryResponse;
import com.arkar.hotel_booking.dto.booking.BookingUpdateRequest;
import com.arkar.hotel_booking.entity.Booking;
import com.arkar.hotel_booking.entity.BookingStatus;
import com.arkar.hotel_booking.entity.User;
import com.arkar.hotel_booking.entity.Hotel;
import com.arkar.hotel_booking.exception.HotelFullyBookedException;
import com.arkar.hotel_booking.repository.BookingRepository;
import com.arkar.hotel_booking.repository.HotelRepository;
import com.arkar.hotel_booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;

    public BookingResponse createBooking(Long userId, BookingCreateRequest request) {

        User user = getUser(userId);

        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new RuntimeException("Hotel not found"));

        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }

        long bookedRooms = bookingRepository.countBookedRoomsForStay(
                hotel.getId(), null, request.getCheckInDate(), request.getCheckOutDate(),
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED));
        if (bookedRooms + request.getRoomsBooked() > hotel.getTotalRooms()) {
            throw new HotelFullyBookedException(hotel.getId());
        }
        long nights = ChronoUnit.DAYS.between(
                request.getCheckInDate(),
                request.getCheckOutDate()
        );

        BigDecimal totalPrice = hotel.getPricePerNight()
                .multiply(BigDecimal.valueOf(nights))
                .multiply(BigDecimal.valueOf(request.getRoomsBooked()));

        Booking booking = new Booking();

        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setGuestCount(request.getGuestCount());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalPrice(totalPrice);
        booking.setUser(user);
        booking.setRoomsBooked(request.getRoomsBooked());
        booking.setHotel(hotel);

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking);
    }

    public List<BookingSummaryResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::mapToSummaryResponse)
                .toList();
    }

    public BookingResponse getBooking(Long userId, Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        return mapToResponse(booking);
    }

    public BookingResponse updateBooking(Long userId, Long id, BookingUpdateRequest request) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }

        if (request.getStatus() == BookingStatus.PENDING || request.getStatus() == BookingStatus.CONFIRMED) {
            long bookedRooms = bookingRepository.countBookedRoomsForStay(
                    booking.getHotel().getId(), booking.getId(), request.getCheckInDate(), request.getCheckOutDate(),
                    List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED));
            if (bookedRooms + booking.getRoomsBooked() > booking.getHotel().getTotalRooms()) {
                throw new HotelFullyBookedException(booking.getHotel().getId());
            }
        }

        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setGuestCount(request.getGuestCount());
        booking.setStatus(request.getStatus());

        long nights = ChronoUnit.DAYS.between(
                request.getCheckInDate(),
                request.getCheckOutDate()
        );

        BigDecimal totalPrice = booking.getHotel()
                .getPricePerNight()
                .multiply(BigDecimal.valueOf(nights))
                .multiply(BigDecimal.valueOf(booking.getRoomsBooked()));

        booking.setTotalPrice(totalPrice);

        Booking updatedBooking = bookingRepository.save(booking);

        return mapToResponse(updatedBooking);
    }
    private User getUser(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void cancelBooking( Long userId, Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        bookingRepository.save(booking);
    }

    private BookingResponse mapToResponse(Booking booking) {

        return new BookingResponse(
                booking.getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getGuestCount(),
                booking.getStatus(),
                booking.getTotalPrice(),
                booking.getUser().getId(),
                booking.getRoomsBooked(),
                booking.getHotel().getId()
        );
    }
    private Booking getBookingById(Long bookingId) {

        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    private BookingSummaryResponse mapToSummaryResponse(Booking booking) {

        return new BookingSummaryResponse(
                booking.getUser().getFirstName()+" "+booking.getUser().getLastName(),
                booking.getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getStatus()
        );
    }

    public List<BookingSummaryResponse> getMyBookings(Long userId) {
        User user = getUser(userId);

        return bookingRepository.findByUser(user)
                .stream()
                .map(this::mapToSummaryResponse)
                .toList();
    }

    public List<BookingSummaryResponse> getOwnerBookings(Long ownerId) {
        return bookingRepository.findByHotelOwnerId(ownerId)
                .stream()
                .map(this::mapToSummaryResponse)
                .toList();
    }
}
