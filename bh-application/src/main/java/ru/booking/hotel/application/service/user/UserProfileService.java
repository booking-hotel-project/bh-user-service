package ru.booking.hotel.application.service.user;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.safoev.audit.aop.Audit;
import ru.safoev.audit.aop.AuditDetail;
import ru.booking.hotel.application.api.RoleResponse;
import ru.booking.hotel.application.api.UpdateUserProfileRequest;
import ru.booking.hotel.application.api.UserProfileResponse;
import ru.booking.hotel.domain.error.NotFoundException;
import ru.booking.hotel.domain.role.Role;
import ru.booking.hotel.domain.role.RoleRepository;
import ru.booking.hotel.domain.user.User;
import ru.booking.hotel.domain.user.UserRepository;
import ru.booking.hotel.domain.user.exception.UserErrorReason;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserProfileService {

    UserRepository userRepository;
    RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public List<UserProfileResponse> findAll() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserProfileResponse get(UUID userId) {
        return toResponse(findUser(userId));
    }

    @Audit(
            eventType = "USER_PROFILE_UPDATED",
            targetId = "#userId"
    )
    @Transactional
    public UserProfileResponse update(UUID userId, UpdateUserProfileRequest request) {
        User user = findUser(userId);
        if (request.name() != null) {
            user.setName(request.name());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        return toResponse(userRepository.update(user));
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> findAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::toRoleResponse)
                .toList();
    }

    @Audit(
            eventType = "USER_ROLE_ASSIGNED",
            targetId = "#userId",
            details = {
                    @AuditDetail(key = "role", value = "#roleName")
            }
    )
    @Transactional
    public UserProfileResponse assignRole(UUID userId, String roleName) {
        findUser(userId);
        Role role = findRole(roleName);
        roleRepository.assignToUser(userId, role.getId());
        return get(userId);
    }

    @Audit(
            eventType = "USER_ROLE_REMOVED",
            targetId = "#userId",
            details = {
                    @AuditDetail(key = "role", value = "#roleName")
            }
    )
    @Transactional
    public UserProfileResponse removeRole(UUID userId, String roleName) {
        findUser(userId);
        Role role = findRole(roleName);
        roleRepository.removeFromUser(userId, role.getId());
        return get(userId);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(
                        UserErrorReason.UserNotFoundErrorReason.builder()
                                .email("id=" + userId)
                                .build()
                ));
    }

    private Role findRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new NotFoundException(
                        UserErrorReason.UserNotFoundErrorReason.builder()
                                .email("role=" + roleName)
                                .build()
                ));
    }

    private UserProfileResponse toResponse(User user) {
        List<String> roles = roleRepository.findByUserId(user.getId()).stream()
                .map(Role::getName)
                .toList();
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getPhone(),
                user.getName(),
                user.getCreatedAt(),
                roles
        );
    }

    private RoleResponse toRoleResponse(Role role) {
        return new RoleResponse(role.getId(), role.getName(), role.getDescription());
    }
}
