package ru.booking.hotel.application.api;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import ru.booking.hotel.application.service.user.UserProfileService;
import ru.booking.hotel.domain.error.UnauthorizedException;
import ru.booking.hotel.domain.user.exception.UserErrorReason;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Профиль текущего пользователя")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserMeController {

    UserProfileService userProfileService;

    @GetMapping("/me")
    @Operation(summary = "Текущий профиль пользователя")
    public UserProfileResponse me(
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        return userProfileService.get(requireUser(userId));
    }

    @PutMapping("/me")
    @Operation(summary = "Обновить текущий профиль")
    public UserProfileResponse updateMe(
            @RequestHeader(value = "X-User-Id", required = false) UUID userId,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        return userProfileService.update(requireUser(userId), request);
    }

    private UUID requireUser(UUID userId) {
        if (userId == null) {
            throw new UnauthorizedException(
                    UserErrorReason.UserUnauthorizedErrorReason.builder().build());
        }
        return userId;
    }
}
