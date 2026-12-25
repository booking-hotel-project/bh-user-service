package ru.booking.hotel.application.api;

import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
        @Size(max = 255) String name,
        @Size(max = 20) String phone
) {
}
