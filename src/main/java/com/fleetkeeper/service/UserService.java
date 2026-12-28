package com.fleetkeeper.service;

import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final OpenAssignments openAssignments;
    private final AccessPolicy accessPolicy;
    private final Clock clock;

    public UserService(UserRepository users, OpenAssignments openAssignments,
            AccessPolicy accessPolicy, Clock clock) {
        this.users = users;
        this.openAssignments = openAssignments;
        this.accessPolicy = accessPolicy;
        this.clock = clock;
    }

    @Transactional
    public User add(Long currentUserId, String fullName, String email, Role role) {
        accessPolicy.requireManager(currentUserId);

        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(normalizedEmail)) {
            throw new ConflictException("A user with email " + normalizedEmail + " already exists");
        }
        return users.save(new User(fullName.strip(), normalizedEmail, role));
    }

    @Transactional
    public User deactivate(Long currentUserId, Long userId) {
        accessPolicy.requireManager(currentUserId);
        // Otherwise the last manager could lock everyone out of the system.
        if (currentUserId.equals(userId)) {
            throw new ConflictException("You cannot deactivate yourself");
        }

        User user = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " does not exist"));
        if (!user.isActive()) {
            throw new ConflictException("The user is already deactivated");
        }
        LocalDate today = LocalDate.now(clock);
        user.deactivate(today);
        openAssignments.closeForDriver(userId, today);
        return user;
    }

    @Transactional(readOnly = true)
    public List<User> findAll(Long currentUserId) {
        accessPolicy.requireManager(currentUserId);
        return users.findAll();
    }
}
