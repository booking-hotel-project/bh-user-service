package ru.booking.hotel.domain.role;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import ru.booking.hotel.domain.role.query.RoleRowMapper;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleRepository {

    NamedParameterJdbcTemplate jdbcTemplate;

    public Optional<Role> findByName(String name) {
        List<Role> roles = jdbcTemplate.query(
                "SELECT id, name, description FROM roles WHERE name = :name",
                Map.of("name", name),
                new RoleRowMapper()
        );
        return roles.stream().findFirst();
    }

    public List<Role> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, description FROM roles ORDER BY name",
                Map.of(),
                new RoleRowMapper()
        );
    }

    public List<Role> findByUserId(UUID userId) {
        return jdbcTemplate.query(
                """
                SELECT r.id, r.name, r.description
                FROM roles r
                JOIN user_roles ur ON ur.role_id = r.id
                WHERE ur.user_id = :userId
                ORDER BY r.name
                """,
                Map.of("userId", userId),
                new RoleRowMapper()
        );
    }

    public void assignToUser(UUID userId, UUID roleId) {
        jdbcTemplate.update(
                """
                INSERT INTO user_roles (id, user_id, role_id)
                VALUES (:id, :userId, :roleId)
                ON CONFLICT (user_id, role_id) DO NOTHING
                """,
                Map.of("id", UUID.randomUUID(), "userId", userId, "roleId", roleId)
        );
    }

    public void removeFromUser(UUID userId, UUID roleId) {
        jdbcTemplate.update(
                "DELETE FROM user_roles WHERE user_id = :userId AND role_id = :roleId",
                Map.of("userId", userId, "roleId", roleId)
        );
    }
}
