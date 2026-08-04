package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.booking.BookingSummaryResponse;
import com.arkar.hotel_booking.dto.user.UserCreateRequest;
import com.arkar.hotel_booking.dto.user.UserResponse;
import com.arkar.hotel_booking.dto.user.UserSummaryResponse;
import com.arkar.hotel_booking.entity.Booking;
import com.arkar.hotel_booking.entity.User;
import com.arkar.hotel_booking.entity.UserRole;
import com.arkar.hotel_booking.repository.BookingRepository;
import com.arkar.hotel_booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse createUser(UserCreateRequest request) {

        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setCountry(request.getCountry());
        user.setRole(UserRole.USER);

        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                savedUser.getCountry(),
                savedUser.getCreatedAt(),
                savedUser.getRole()
        );
    }
    public List<BookingSummaryResponse> getUserBookings(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepository.findByUser(user)
                .stream()
                .map(this::mapBookingToSummary)
                .toList();
    }
    private BookingSummaryResponse mapBookingToSummary(Booking booking) {

        String userName = (booking.getUser() != null)
                ? booking.getUser().getFirstName() + " " + booking.getUser().getLastName()
                : "Unknown User";

        return new BookingSummaryResponse(
                userName,
                booking.getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getStatus()
        );
    }
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail(),
                        user.getPhoneNumber(),
                        user.getCountry(),
                        user.getCreatedAt(),
                        user.getRole()

                ))
                .toList();
    }
    public UserResponse getUser(Long id) {
        User savedUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new UserResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                savedUser.getCountry(),
                savedUser.getCreatedAt(),
                savedUser.getRole()
        );

    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public UserResponse promoteToOwner(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getRole() != UserRole.USER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only a USER can be promoted to OWNER.");
        }

        user.setRole(UserRole.OWNER);
        return toResponse(userRepository.save(user));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getPhoneNumber(), user.getCountry(), user.getCreatedAt(),user.getRole());
    }
}
