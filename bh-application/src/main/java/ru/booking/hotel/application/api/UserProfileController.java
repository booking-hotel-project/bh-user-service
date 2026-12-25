package ru.booking.hotel.application.api;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import ru.booking.hotel.application.service.user.UserProfileService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/v1/user/users")
@RequiredArgsConstructor
@Tag(name = "User Profiles", description = "Профили пользователей и управление ролями")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserProfileController {

    UserProfileService userProfileService;

    @GetMapping
    @Operation(summary = "Список профилей пользователей")
    public List<UserProfileResponse> findAll() {
        return userProfileService.findAll();
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Профиль пользователя")
    public UserProfileResponse get(@PathVariable("userId") UUID userId) {
        return userProfileService.get(userId);
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Обновить профиль")
    public UserProfileResponse update(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        return userProfileService.update(userId, request);
    }

    @PostMapping("/{userId}/roles")
    @Operation(summary = "Назначить роль")
    public UserProfileResponse assignRole(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody AssignRoleRequest request) {
        return userProfileService.assignRole(userId, request.roleName());
    }

    @DeleteMapping("/{userId}/roles/{roleName}")
    @Operation(summary = "Снять роль")
    public UserProfileResponse removeRole(
            @PathVariable("userId") UUID userId,
            @PathVariable("roleName") String roleName) {
        return userProfileService.removeRole(userId, roleName);
    }
}
