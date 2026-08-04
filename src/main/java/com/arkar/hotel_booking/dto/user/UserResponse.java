package com.arkar.hotel_booking.dto.user;

import com.arkar.hotel_booking.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private String country;

    private LocalDateTime createdAt;
    private UserRole role;

}