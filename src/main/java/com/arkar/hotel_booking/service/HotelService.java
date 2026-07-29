package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.hotel.HotelCreateRequest;
import com.arkar.hotel_booking.dto.hotel.HotelResponse;
import com.arkar.hotel_booking.dto.hotel.HotelSummaryResponse;
import com.arkar.hotel_booking.dto.hotel.HotelUpdateRequest;
import com.arkar.hotel_booking.dto.hotel.HotelSearchResponse;
import com.arkar.hotel_booking.entity.Amenity;
import com.arkar.hotel_booking.entity.Hotel;
import com.arkar.hotel_booking.entity.BookingStatus;
import com.arkar.hotel_booking.repository.AmenityRepository;
import com.arkar.hotel_booking.repository.BookingRepository;
import com.arkar.hotel_booking.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final AmenityRepository amenityRepository;
    private final BookingRepository bookingRepository;

    public HotelResponse createHotel(HotelCreateRequest request) {

        Hotel hotel = new Hotel();

        hotel.setName(request.getName());
        hotel.setDescription(request.getDescription());
        hotel.setAddress(request.getAddress());
        hotel.setCity(request.getCity());
        hotel.setCountry(request.getCountry());
        hotel.setLatitude(request.getLatitude());
        hotel.setLongitude(request.getLongitude());
        hotel.setStarRating(request.getStarRating());
        hotel.setCheckInTime(request.getCheckInTime());
        hotel.setCheckOutTime(request.getCheckOutTime());
        hotel.setPricePerNight(request.getPricePerNight());
        hotel.setMaxGuestsPerRoom(request.getMaxGuestsPerRoom());
        hotel.setTotalRooms(request.getTotalRooms());

        if (request.getAmenityIds() != null) {
            List<Amenity> amenities =
                    amenityRepository.findAllById(request.getAmenityIds());
            hotel.setAmenities(amenities);
        }

        Hotel savedHotel = hotelRepository.save(hotel);

        return mapToResponse(savedHotel);
    }

    public List<HotelSummaryResponse> getAllHotels() {

        return hotelRepository.findAll()
                .stream()
                .map(this::mapToSummaryResponse)
                .toList();
    }

    public HotelResponse getHotelById(Long id) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));

        return mapToResponse(hotel);
    }

    public HotelResponse updateHotel(Long id, HotelUpdateRequest request) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));

        hotel.setName(request.getName());
        hotel.setDescription(request.getDescription());
        hotel.setAddress(request.getAddress());
        hotel.setCity(request.getCity());
        hotel.setCountry(request.getCountry());
        hotel.setLatitude(request.getLatitude());
        hotel.setLongitude(request.getLongitude());
        hotel.setStarRating(request.getStarRating());
        hotel.setCheckInTime(request.getCheckInTime());
        hotel.setCheckOutTime(request.getCheckOutTime());
        hotel.setPricePerNight(request.getPricePerNight());
        hotel.setMaxGuestsPerRoom(request.getMaxGuestsPerRoom());
        hotel.setTotalRooms(request.getTotalRooms());

        if (request.getAmenityIds() != null) {
            List<Amenity> amenities =
                    amenityRepository.findAllById(request.getAmenityIds());
            hotel.setAmenities(amenities);
        }

        Hotel updatedHotel = hotelRepository.save(hotel);

        return mapToResponse(updatedHotel);
    }

    public void deleteHotel(Long id) {
        hotelRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<HotelSearchResponse> searchHotels(
            String city,
            String country,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer guests,
            Integer minRating,
            List<Long> amenityIds,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer roomsRequested
    ) {
        validateSearch(minPrice, maxPrice, guests, minRating, checkIn, checkOut, roomsRequested);

        List<Long> requiredAmenityIds = amenityIds == null ? List.of() : amenityIds.stream().distinct().toList();
        if (!requiredAmenityIds.isEmpty() && amenityRepository.findAllById(requiredAmenityIds).size() != requiredAmenityIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more amenity IDs do not exist.");
        }

        return hotelRepository.searchCandidates(blankToNull(city), blankToNull(country), minPrice, maxPrice, guests, minRating)
                .stream()
                .filter(hotel -> hotel.getAmenities().stream().map(Amenity::getId).collect(java.util.stream.Collectors.toSet()).containsAll(requiredAmenityIds))
                .map(hotel -> mapToSearchResponse(hotel, checkIn, checkOut, roomsRequested == null ? 1 : roomsRequested))
                .filter(response -> response.availableRooms() >= (roomsRequested == null ? 1 : roomsRequested))
                .toList();
    }

    private HotelResponse mapToResponse(Hotel hotel) {

        List<Long> amenityIds = hotel.getAmenities()
                .stream()
                .map(Amenity::getId)
                .toList();

        return new HotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                hotel.getAddress(),
                hotel.getCity(),
                hotel.getCountry(),
                hotel.getLatitude(),
                hotel.getLongitude(),
                hotel.getStarRating(),
                hotel.getCheckInTime(),
                hotel.getCheckOutTime(),
                hotel.getPricePerNight(),
                hotel.getMaxGuestsPerRoom(),
                hotel.getTotalRooms(),
                amenityIds
        );
    }

    private HotelSummaryResponse mapToSummaryResponse(Hotel hotel) {

        return new HotelSummaryResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                hotel.getCountry(),
                hotel.getStarRating()
        );
    }

    private HotelSearchResponse mapToSearchResponse(Hotel hotel, LocalDate checkIn, LocalDate checkOut, Integer roomsRequested) {
        int availableRooms = hotel.getTotalRooms();
        if (checkIn != null) {
            Long bookedRooms = bookingRepository.countBookedRoomsForStay(
                    hotel.getId(), null, checkIn, checkOut, List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED));
            availableRooms -= bookedRooms.intValue();
        }

        return new HotelSearchResponse(
                hotel.getId(), hotel.getName(), hotel.getCity(), hotel.getCountry(), hotel.getStarRating(),
                hotel.getPricePerNight(), hotel.getMaxGuestsPerRoom(), Math.max(availableRooms, 0),
                hotel.getAmenities().stream().map(Amenity::getName).toList()
        );
    }

    private void validateSearch(BigDecimal minPrice, BigDecimal maxPrice, Integer guests, Integer minRating,
                                LocalDate checkIn, LocalDate checkOut, Integer roomsRequested) {
        if ((checkIn == null) != (checkOut == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-in and check-out dates must be supplied together.");
        }
        if (checkIn != null && !checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-out date must be after check-in date.");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum price cannot exceed maximum price.");
        }
        if (guests != null && guests < 1 || minRating != null && (minRating < 1 || minRating > 5) || roomsRequested != null && roomsRequested < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Guests, rooms requested, and rating must be within valid ranges.");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
