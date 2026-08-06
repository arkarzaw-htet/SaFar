package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.booking.BookingCreateRequest;
import com.arkar.hotel_booking.dto.booking.BookingResponse;
import com.arkar.hotel_booking.dto.booking.BookingSummaryResponse;
import com.arkar.hotel_booking.entity.Booking;
import com.arkar.hotel_booking.entity.BookingStatus;
import com.arkar.hotel_booking.entity.Hotel;
import com.arkar.hotel_booking.entity.User;
import com.arkar.hotel_booking.exception.HotelFullyBookedException;
import com.arkar.hotel_booking.repository.BookingRepository;
import com.arkar.hotel_booking.repository.HotelRepository;
import com.arkar.hotel_booking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HotelRepository hotelRepository;

    @InjectMocks
    private BookingService bookingService;

    private User sampleUser;
    private User sampleOwner;
    private Hotel sampleHotel;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setFirstName("Alice");
        sampleUser.setLastName("Smith");
        sampleUser.setEmail("alice@example.com");

        sampleOwner = new User();
        sampleOwner.setId(2L);
        sampleOwner.setFirstName("Bob");
        sampleOwner.setLastName("Owner");
        sampleOwner.setEmail("bob@example.com");

        sampleHotel = new Hotel();
        sampleHotel.setId(100L);
        sampleHotel.setName("Seaside Resort");
        sampleHotel.setPricePerNight(new BigDecimal("150.00"));
        sampleHotel.setTotalRooms(10);
        sampleHotel.setOwner(sampleOwner);
    }

    @Test
    void createBooking_success() {
        BookingCreateRequest request = new BookingCreateRequest();
        request.setHotelId(100L);
        request.setCheckInDate(LocalDate.of(2026, 8, 10));
        request.setCheckOutDate(LocalDate.of(2026, 8, 13)); // 3 nights
        request.setGuestCount(2);
        request.setRoomsBooked(2); // 2 rooms * 3 nights * $150 = $900.00

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(hotelRepository.findById(100L)).thenReturn(Optional.of(sampleHotel));
        when(bookingRepository.countBookedRoomsForStay(
                eq(100L), isNull(), eq(request.getCheckInDate()), eq(request.getCheckOutDate()), any()
        )).thenReturn(3L); // 3 rooms currently booked out of 10

        Booking savedBooking = new Booking();
        savedBooking.setId(500L);
        savedBooking.setCheckInDate(request.getCheckInDate());
        savedBooking.setCheckOutDate(request.getCheckOutDate());
        savedBooking.setGuestCount(2);
        savedBooking.setRoomsBooked(2);
        savedBooking.setTotalPrice(new BigDecimal("900.00"));
        savedBooking.setStatus(BookingStatus.CONFIRMED);
        savedBooking.setUser(sampleUser);
        savedBooking.setHotel(sampleHotel);

        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);

        BookingResponse response = bookingService.createBooking(1L, request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(500L);
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getHotelId()).isEqualTo(100L);
        assertThat(response.getRoomsBooked()).isEqualTo(2);
        assertThat(response.getTotalPrice()).isEqualByComparingTo("900.00");
        assertThat(response.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void createBooking_throwsExceptionWhenCheckOutBeforeCheckIn() {
        BookingCreateRequest request = new BookingCreateRequest();
        request.setHotelId(100L);
        request.setCheckInDate(LocalDate.of(2026, 8, 15));
        request.setCheckOutDate(LocalDate.of(2026, 8, 10));

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(hotelRepository.findById(100L)).thenReturn(Optional.of(sampleHotel));

        assertThatThrownBy(() -> bookingService.createBooking(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Check-out date must be after check-in date");
    }

    @Test
    void createBooking_throwsHotelFullyBookedException() {
        BookingCreateRequest request = new BookingCreateRequest();
        request.setHotelId(100L);
        request.setCheckInDate(LocalDate.of(2026, 8, 10));
        request.setCheckOutDate(LocalDate.of(2026, 8, 13));
        request.setRoomsBooked(5);

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(hotelRepository.findById(100L)).thenReturn(Optional.of(sampleHotel));
        when(bookingRepository.countBookedRoomsForStay(
                eq(100L), isNull(), eq(request.getCheckInDate()), eq(request.getCheckOutDate()), any()
        )).thenReturn(7L); // 7 booked + 5 requested > 10 total rooms

        assertThatThrownBy(() -> bookingService.createBooking(1L, request))
                .isInstanceOf(HotelFullyBookedException.class);
    }

    @Test
    void getMyBookings_returnsUserBookingsMappedToSummary() {
        Booking b1 = new Booking();
        b1.setId(10L);
        b1.setUser(sampleUser);
        b1.setHotel(sampleHotel);
        b1.setCheckInDate(LocalDate.of(2026, 8, 10));
        b1.setCheckOutDate(LocalDate.of(2026, 8, 12));
        b1.setStatus(BookingStatus.CONFIRMED);

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(bookingRepository.findByUser(sampleUser)).thenReturn(List.of(b1));

        List<BookingSummaryResponse> myBookings = bookingService.getMyBookings(1L);

        assertThat(myBookings).hasSize(1);
        assertThat(myBookings.getFirst().getUserName()).isEqualTo("Alice Smith");
        assertThat(myBookings.getFirst().getId()).isEqualTo(10L);
        assertThat(myBookings.getFirst().getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void getOwnerBookings_returnsOwnerPropertiesBookings() {
        Booking b1 = new Booking();
        b1.setId(20L);
        b1.setUser(sampleUser);
        b1.setHotel(sampleHotel);
        b1.setCheckInDate(LocalDate.of(2026, 8, 20));
        b1.setCheckOutDate(LocalDate.of(2026, 8, 25));
        b1.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findByHotelOwnerId(2L)).thenReturn(List.of(b1));

        List<BookingSummaryResponse> ownerBookings = bookingService.getOwnerBookings(2L);

        assertThat(ownerBookings).hasSize(1);
        assertThat(ownerBookings.getFirst().getUserName()).isEqualTo("Alice Smith");
        assertThat(ownerBookings.getFirst().getId()).isEqualTo(20L);
    }

    @Test
    void cancelBooking_successWhenUserOwnsBooking() {
        Booking b1 = new Booking();
        b1.setId(30L);
        b1.setUser(sampleUser);
        b1.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(30L)).thenReturn(Optional.of(b1));

        bookingService.cancelBooking(1L, 30L);

        ArgumentCaptor<Booking> bookingCaptor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(bookingCaptor.capture());
        assertThat(bookingCaptor.getValue().getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void cancelBooking_throwsAccessDeniedWhenUserIdMismatches() {
        Booking b1 = new Booking();
        b1.setId(30L);
        b1.setUser(sampleUser); // User ID is 1L

        when(bookingRepository.findById(30L)).thenReturn(Optional.of(b1));

        assertThatThrownBy(() -> bookingService.cancelBooking(99L, 30L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Access denied");
    }
}
