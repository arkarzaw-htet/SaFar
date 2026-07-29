package com.arkar.hotel_booking.repository;

import com.arkar.hotel_booking.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    @Query("""
            select h from Hotel h
            where (:city is null or lower(h.city) like lower(concat('%', :city, '%')))
              and (:country is null or lower(h.country) like lower(concat('%', :country, '%')))
              and (:minPrice is null or h.pricePerNight >= :minPrice)
              and (:maxPrice is null or h.pricePerNight <= :maxPrice)
              and (:guests is null or h.maxGuestsPerRoom >= :guests)
              and (:minRating is null or h.starRating >= :minRating)
            order by h.pricePerNight asc, h.id asc
            """)
    List<Hotel> searchCandidates(
            @Param("city") String city,
            @Param("country") String country,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("guests") Integer guests,
            @Param("minRating") Integer minRating
    );

}
