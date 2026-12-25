package ru.booking.hotel.application.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import ru.booking.hotel.domain.user.User;
import ru.booking.hotel.domain.user.UserRepository;

class UserContactControllerTest {

    @Test
    void returnsContactForExistingUser() {
        UUID userId = UUID.randomUUID();
        UserRepository repository = new StubUserRepository(Optional.of(
                User.builder()
                        .id(userId)
                        .phone("+79990000001")
                        .name("Гость")
                        .build()
        ));

        UserContactController controller = new UserContactController(repository);
        ResponseEntity<UserContactController.UserContactResponse> response =
                controller.getContact(userId);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("+79990000001", response.getBody().phone());
        assertEquals("Гость", response.getBody().name());
    }

    @Test
    void returnsNotFoundForMissingUser() {
        UserRepository repository = new StubUserRepository(Optional.empty());
        UserContactController controller = new UserContactController(repository);

        ResponseEntity<UserContactController.UserContactResponse> response =
                controller.getContact(UUID.randomUUID());

        assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());
    }

    private static class StubUserRepository extends UserRepository {

        private final Optional<User> result;

        private StubUserRepository(Optional<User> result) {
            super(null, null);
            this.result = result;
        }

        @Override
        public Optional<User> findById(UUID id) {
            return result;
        }
    }
}
