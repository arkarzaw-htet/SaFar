package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.hotel.HotelSearchResponse;
import com.arkar.hotel_booking.entity.Amenity;
import com.arkar.hotel_booking.entity.BookingStatus;
import com.arkar.hotel_booking.entity.Hotel;
import com.arkar.hotel_booking.repository.AmenityRepository;
import com.arkar.hotel_booking.repository.BookingRepository;
import com.arkar.hotel_booking.repository.HotelRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private AmenityRepository amenityRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private HotelService hotelService;

    @Test
    void searchHotels_returnsOnlyHotelsWithEveryRequestedAmenityAndEnoughAvailability() {
        Amenity wifi = amenity(1L, "Free Wi-Fi");
        Amenity pool = amenity(2L, "Swimming Pool");
        Hotel matchingHotel = hotel(10L, "Bangkok Grand Hotel", List.of(wifi, pool), 10);
        Hotel missingAmenity = hotel(11L, "Bangkok Budget Hotel", List.of(wifi), 20);
        Hotel fullyBooked = hotel(12L, "Bangkok Beach Hotel", List.of(wifi, pool), 3);

        when(amenityRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(wifi, pool));
        when(hotelRepository.searchCandidates("Bangkok", "Thailand", new BigDecimal("50"),
                new BigDecimal("200"), 2, 4)).thenReturn(List.of(matchingHotel, missingAmenity, fullyBooked));
        when(bookingRepository.countBookedRoomsForStay(eq(10L), isNull(), any(LocalDate.class), any(LocalDate.class),
                any())).thenReturn(2L);
        when(bookingRepository.countBookedRoomsForStay(eq(12L), isNull(), any(LocalDate.class), any(LocalDate.class),
                any())).thenReturn(3L);

        List<HotelSearchResponse> results = hotelService.searchHotels(
                "Bangkok", "Thailand", new BigDecimal("50"), new BigDecimal("200"), 2, 4,
                List.of(1L, 2L), LocalDate.of(2026, 8, 10), LocalDate.of(2026, 8, 14), 2);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().id()).isEqualTo(10L);
        assertThat(results.getFirst().availableRooms()).isEqualTo(8);
        assertThat(results.getFirst().amenities()).containsExactly("Free Wi-Fi", "Swimming Pool");
    }

    @Test
    void searchHotels_usesSafeDefaultsWhenOptionalFiltersAreMissing() {
        when(hotelRepository.searchCandidates(anyString(), anyString(), any(BigDecimal.class), any(BigDecimal.class),
                anyInt(), anyInt())).thenReturn(List.of());

        List<HotelSearchResponse> results = hotelService.searchHotels(
                null, null, null, null, null, null, null, null, null, null);

        ArgumentCaptor<BigDecimal> minPrice = ArgumentCaptor.forClass(BigDecimal.class);
        ArgumentCaptor<BigDecimal> maxPrice = ArgumentCaptor.forClass(BigDecimal.class);
        verify(hotelRepository).searchCandidates(eq(""), eq(""), minPrice.capture(), maxPrice.capture(), eq(0), eq(0));
        assertThat(results).isEmpty();
        assertThat(minPrice.getValue()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(maxPrice.getValue()).isEqualByComparingTo("999999999.99");
    }

    @Test
    void searchHotels_rejectsInvalidDateRangeBeforeQuerying() {
        assertThatThrownBy(() -> hotelService.searchHotels(
                null, null, null, null, null, null, null,
                LocalDate.of(2026, 8, 14), LocalDate.of(2026, 8, 10), null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Check-out date must be after check-in date");
    }

    private Hotel hotel(Long id, String name, List<Amenity> amenities, int totalRooms) {
        Hotel hotel = new Hotel();
        hotel.setId(id);
        hotel.setName(name);
        hotel.setCity("Bangkok");
        hotel.setCountry("Thailand");
        hotel.setStarRating(4);
        hotel.setPricePerNight(new BigDecimal("120"));
        hotel.setMaxGuestsPerRoom(3);
        hotel.setTotalRooms(totalRooms);
        hotel.setAmenities(amenities);
        return hotel;
    }

    private Amenity amenity(Long id, String name) {
        Amenity amenity = new Amenity();
        amenity.setId(id);
        amenity.setName(name);
        return amenity;
    }
}
