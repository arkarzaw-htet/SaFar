package com.arkar.hotel_booking.dto.user;

import com.arkar.hotel_booking.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseAll {

    private Long id;
    private String firstName;
    private String lastName;
    private UserRole role;
    private String email;
    private String phoneNumber;
    private String country;
    private LocalDateTime createdAt;
}
