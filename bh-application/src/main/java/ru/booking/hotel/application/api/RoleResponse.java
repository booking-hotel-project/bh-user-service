package ru.booking.hotel.application.api;

import java.util.UUID;

public record RoleResponse(UUID id, String name, String description) {
}
