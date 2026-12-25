package ru.booking.hotel.application.api;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record UserProfileResponse(
        UUID userId,
        String email,
        String phone,
        String name,
        OffsetDateTime createdAt,
        List<String> roles
) {
}
