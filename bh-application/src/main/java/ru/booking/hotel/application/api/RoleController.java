package ru.booking.hotel.application.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import ru.booking.hotel.application.service.user.UserProfileService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/v1/user/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "Справочник ролей")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleController {

    UserProfileService userProfileService;

    @GetMapping
    @Operation(summary = "Список ролей")
    public List<RoleResponse> findAll() {
        return userProfileService.findAllRoles();
    }
}
