package com.arkar.hotel_booking.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Keeps existing development rows compatible with the USER/OWNER/ADMIN role model. */
@Converter
public class UserRoleConverter implements AttributeConverter<UserRole, String> {

    @Override
    public String convertToDatabaseColumn(UserRole role) {
        return role == null ? null : role.name();
    }

    @Override
    public UserRole convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }
        return switch (value) {
            case "GUEST" -> UserRole.USER;
            case "HOTEL_OWNER" -> UserRole.OWNER;
            default -> UserRole.valueOf(value);
        };
    }
}
