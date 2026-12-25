package ru.booking.hotel.application.api;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import ru.booking.hotel.domain.user.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/v1/user/users")
@RequiredArgsConstructor
@Tag(name = "User Contacts", description = "Контактные данные пользователя для внутренних сервисов")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserContactController {

    UserRepository userRepository;

    @GetMapping("/{userId}/contact")
    @Operation(summary = "Контакт пользователя")
    public ResponseEntity<UserContactResponse> getContact(
            @PathVariable("userId") UUID userId) {
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(new UserContactResponse(
                        user.getId(),
                        user.getPhone(),
                        user.getName()
                )))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public record UserContactResponse(UUID userId, String phone, String name) {
    }
}
