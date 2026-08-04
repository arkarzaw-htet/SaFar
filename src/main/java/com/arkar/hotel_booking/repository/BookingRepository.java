package com.arkar.hotel_booking.repository;

import com.arkar.hotel_booking.entity.Booking;
import com.arkar.hotel_booking.entity.BookingStatus;
import com.arkar.hotel_booking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUser(User user);

    // Get all bookings for hotels owned by this owner
    List<Booking> findByHotelOwnerId(Long ownerId);

    @Query("""
            select coalesce(sum(b.roomsBooked), 0)
            from Booking b
            where b.hotel.id = :hotelId
              and b.status in :statuses
              and (:excludedBookingId is null or b.id <> :excludedBookingId)
              and b.checkInDate < :checkOutDate
              and b.checkOutDate > :checkInDate
            """)
    Long countBookedRoomsForStay(
            @Param("hotelId") Long hotelId,
            @Param("excludedBookingId") Long excludedBookingId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("statuses") List<BookingStatus> statuses
    );
}