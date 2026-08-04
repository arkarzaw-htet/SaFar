package com.arkar.hotel_booking.config;

import com.arkar.hotel_booking.entity.*;
import com.arkar.hotel_booking.repository.AmenityRepository;
import com.arkar.hotel_booking.repository.HotelRepository;
import com.arkar.hotel_booking.repository.ReviewRepository;
import com.arkar.hotel_booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Seeds a local development database once. Set app.seed.enabled=false to disable it. */
@Configuration
@RequiredArgsConstructor
public class DataSeeder {
    private final ReviewRepository reviewRepository;

    private static final List<String> AMENITY_NAMES = List.of(
            "Free Wi-Fi", "Swimming Pool", "Breakfast Included", "Fitness Center",
            "Airport Shuttle", "Free Parking", "Spa", "Restaurant", "Air Conditioning", "Pet Friendly"
    );

    private static final List<Destination> DESTINATIONS = List.of(
            new Destination("Bangkok", "Thailand", 13.7563, 100.5018),
            new Destination("Chiang Mai", "Thailand", 18.7883, 98.9853),
            new Destination("Phuket", "Thailand", 7.8804, 98.3923),
            new Destination("Singapore", "Singapore", 1.3521, 103.8198),
            new Destination("Tokyo", "Japan", 35.6762, 139.6503),
            new Destination("Bali", "Indonesia", -8.3405, 115.0920),
            new Destination("Kuala Lumpur", "Malaysia", 3.1390, 101.6869),
            new Destination("Da Nang", "Vietnam", 16.0544, 108.2022)
    );

    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final AmenityRepository amenityRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
    CommandLineRunner seedDevelopmentData() {
        return args -> seed();
    }

    @Transactional
    void seed() {
        String encodedPassword = passwordEncoder.encode("password123");
        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            User admin = new User();
            admin.setFirstName("System");
            admin.setLastName("Admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(encodedPassword);
            admin.setPhoneNumber("+660800000000");
            admin.setCountry("Thailand");
            admin.setRole(UserRole.ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
        }

        if (hotelRepository.count() > 0) {
            return;
        }

        List<Amenity> amenities = AMENITY_NAMES.stream()
                .map(name -> amenityRepository.findByName(name)
                        .orElseGet(() -> amenityRepository.save(Amenity.builder().name(name).build())))
                .toList();

        List<User> owners = new ArrayList<>();
        for (int index = 1; index <= 50; index++) {
            String email = "owner" + index + "@example.com";
            User owner = userRepository.findByEmail(email).orElse(null);
            if (owner == null) {
                owner = new User();
                owner.setFirstName("Hotel");
                owner.setLastName("Owner " + index);
                owner.setEmail(email);
                owner.setPassword(encodedPassword);
                owner.setPhoneNumber("+66080000" + String.format("%04d", index));
                owner.setCountry("Thailand");
                owner.setRole(UserRole.OWNER);
                owner.setCreatedAt(LocalDateTime.now());
                owner = userRepository.save(owner);
            }
            owners.add(owner);
        }

        Random random = new Random(20260730L);
        List<Hotel> hotels = new ArrayList<>();
        for (int index = 1; index <= 100; index++) {
            Destination destination = DESTINATIONS.get((index - 1) % DESTINATIONS.size());
            Hotel hotel = new Hotel();
            hotel.setName("" + destination.city() + " " + hotelStyle(index) + " Hotel");
            hotel.setDescription("A comfortable " + (3 + index % 3) + "-star stay in " + destination.city() + ".");
            hotel.setAddress((100 + index) + " " + destination.city() + " Central Road");
            hotel.setCity(destination.city());
            hotel.setCountry(destination.country());
            hotel.setLatitude(destination.latitude() + (random.nextDouble() - 0.5) / 10);
            hotel.setLongitude(destination.longitude() + (random.nextDouble() - 0.5) / 10);
            hotel.setStarRating(3 + index % 3);
            hotel.setCheckInTime(LocalTime.of(14, 0));
            hotel.setCheckOutTime(LocalTime.of(12, 0));
            hotel.setPricePerNight(BigDecimal.valueOf(35 + random.nextInt(220)));
            hotel.setMaxGuestsPerRoom(2 + random.nextInt(3));
            hotel.setTotalRooms(10 + random.nextInt(91));
            hotel.setOwner(owners.get((index - 1) % owners.size()));
            hotel.setAmenities(selectAmenities(amenities, random));
            hotels.add(hotel);
        }
        hotelRepository.saveAll(hotels);
        Hotel hotel = hotelRepository.findById(1L).orElse(null);

        if (hotel != null && reviewRepository.count() == 0) {

            List<String> comments = List.of(
                    "Fantastic location and very friendly staff. Highly recommended!",
                    "The room was spotless and the bed was extremely comfortable.",
                    "Breakfast buffet had many delicious choices.",
                    "Excellent value for money. I would definitely come back.",
                    "The swimming pool was clean and perfect for relaxing.",
                    "Check-in was quick and the staff were very professional.",
                    "Loved the modern rooms and beautiful city view.",
                    "Wi-Fi was fast enough for work and streaming.",
                    "Very quiet hotel despite being in the city center.",
                    "Housekeeping did an excellent job every day.",
                    "The room was a little smaller than expected.",
                    "Wi-Fi occasionally disconnected during peak hours.",
                    "Air conditioning was slightly noisy at night.",
                    "Breakfast could have offered more vegetarian options.",
                    "Parking spaces were limited.",
                    "The elevator was slow during busy hours.",
                    "The bathroom needed a little maintenance.",
                    "The pool closed earlier than expected.",
                    "Some furniture looked slightly outdated.",
                    "Overall a pleasant stay with only a few minor issues."
            );

            Random reviewRandom = new Random();

            List<Review> reviews = new ArrayList<>();

            for (String comment : comments) {

                Review review = Review.builder()
                        .hotel(hotel)
                        .user(owners.get(reviewRandom.nextInt(owners.size())))
                        .rating(3 + reviewRandom.nextInt(3)) // 3-5 stars
                        .comment(comment)
                        .build();

                reviews.add(review);
            }

            reviewRepository.saveAll(reviews);
        }
    }


    private List<Amenity> selectAmenities(List<Amenity> amenities, Random random) {
        List<Amenity> selection = new ArrayList<>();
        for (Amenity amenity : amenities) {
            if (random.nextBoolean()) {
                selection.add(amenity);
            }
        }
        return selection.isEmpty() ? List.of(amenities.getFirst()) : selection;
    }

    private String hotelStyle(int index) {
        return List.of("Grand", "Riverside", "Garden", "Skyline", "Harbor", "Golden", "Urban", "Palm")
                .get((index - 1) % 8);
    }

    private record Destination(String city, String country, double latitude, double longitude) {
    }
}
