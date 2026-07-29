package com.arkar.hotel_booking.service;

import com.arkar.hotel_booking.dto.booking.BookingSummaryResponse;
import com.arkar.hotel_booking.dto.user.UserCreateRequest;
import com.arkar.hotel_booking.dto.user.UserResponse;
import com.arkar.hotel_booking.entity.Booking;
import com.arkar.hotel_booking.entity.BookingStatus;
import com.arkar.hotel_booking.entity.User;
import com.arkar.hotel_booking.repository.BookingRepository;
import com.arkar.hotel_booking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserCreateRequest validUserCreateRequest;
    private User savedUser;
    private Booking booking;

    @BeforeEach
    void setUp() {
        validUserCreateRequest = new UserCreateRequest(
                "John",
                "Doe",
                "john.doe@example.com",
                "password123",
                "+1234567890",
                "USA"
        );

        savedUser = new User();
        savedUser.setId(1L);
        savedUser.setFirstName("John");
        savedUser.setLastName("Doe");
        savedUser.setEmail("john.doe@example.com");
        savedUser.setPassword("encodedPassword123");
        savedUser.setPhoneNumber("+1234567890");
        savedUser.setCountry("USA");
        savedUser.setCreatedAt(LocalDateTime.of(2024, 1, 15, 10, 30));

        booking = new Booking();
        booking.setId(10L);
        booking.setCheckInDate(LocalDate.of(2024, 6, 1));
        booking.setCheckOutDate(LocalDate.of(2024, 6, 5));
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setUser(savedUser);
    }

    @Test
    void createUser_ShouldSaveUserAndReturnUserResponse() {
        // Given
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword123");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // When
        UserResponse response = userService.createUser(validUserCreateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("John");
        assertThat(response.getLastName()).isEqualTo("Doe");
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getPhoneNumber()).isEqualTo("+1234567890");
        assertThat(response.getCountry()).isEqualTo("USA");
        assertThat(response.getCreatedAt()).isEqualTo(LocalDateTime.of(2024, 1, 15, 10, 30));

        // Verify interactions
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void getAllUsers_ShouldReturnListOfUserResponses() {
        // Given
        User user2 = new User();
        user2.setId(2L);
        user2.setFirstName("Jane");
        user2.setLastName("Smith");
        user2.setEmail("jane.smith@example.com");
        user2.setPhoneNumber("+9876543210");
        user2.setCountry("UK");
        user2.setCreatedAt(LocalDateTime.of(2024, 2, 20, 14, 0));

        when(userRepository.findAll()).thenReturn(List.of(savedUser, user2));

        // When
        List<UserResponse> responses = userService.getAllUsers();

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getId()).isEqualTo(1L);
        assertThat(responses.get(0).getEmail()).isEqualTo("john.doe@example.com");
        assertThat(responses.get(1).getId()).isEqualTo(2L);
        assertThat(responses.get(1).getEmail()).isEqualTo("jane.smith@example.com");

        verify(userRepository).findAll();
    }

    @Test
    void getUser_WhenUserExists_ShouldReturnUserResponse() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));

        // When
        UserResponse response = userService.getUser(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");

        verify(userRepository).findById(1L);
    }

    @Test
    void getUser_WhenUserDoesNotExist_ShouldThrowRuntimeException() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> userService.getUser(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");

        verify(userRepository).findById(999L);
    }

    @Test
    void deleteUser_ShouldDeleteUserById() {
        // When
        userService.deleteUser(1L);

        // Then
        verify(userRepository).deleteById(1L);
    }

    @Test
    void getUserBookings_WhenUserExists_ShouldReturnBookingSummaries() {
        // Given
        Booking booking2 = new Booking();
        booking2.setId(11L);
        booking2.setCheckInDate(LocalDate.of(2024, 7, 10));
        booking2.setCheckOutDate(LocalDate.of(2024, 7, 15));
        booking2.setStatus(BookingStatus.PENDING);
        booking2.setUser(savedUser);

        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));
        when(bookingRepository.findByUser(savedUser)).thenReturn(List.of(booking, booking2));

        // When
        List<BookingSummaryResponse> summaries = userService.getUserBookings(1L);

        // Then
        assertThat(summaries).hasSize(2);
        assertThat(summaries.get(0).getId()).isEqualTo(10L);
        assertThat(summaries.get(0).getCheckInDate()).isEqualTo(LocalDate.of(2024, 6, 1));
        assertThat(summaries.get(0).getCheckOutDate()).isEqualTo(LocalDate.of(2024, 6, 5));
        assertThat(summaries.get(0).getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(summaries.get(1).getId()).isEqualTo(11L);
        assertThat(summaries.get(1).getStatus()).isEqualTo(BookingStatus.PENDING);

        verify(userRepository).findById(1L);
        verify(bookingRepository).findByUser(savedUser);
    }

    @Test
    void getUserBookings_WhenUserDoesNotExist_ShouldThrowRuntimeException() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> userService.getUserBookings(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");

        verify(userRepository).findById(999L);
        verify(bookingRepository, never()).findByUser(any());
    }

    @Test
    void getUserBookings_WhenUserHasNoBookings_ShouldReturnEmptyList() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));
        when(bookingRepository.findByUser(savedUser)).thenReturn(List.of());

        // When
        List<BookingSummaryResponse> summaries = userService.getUserBookings(1L);

        // Then
        assertThat(summaries).isEmpty();

        verify(userRepository).findById(1L);
        verify(bookingRepository).findByUser(savedUser);
    }
}