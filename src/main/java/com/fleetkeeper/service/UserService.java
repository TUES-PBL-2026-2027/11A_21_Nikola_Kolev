package com.fleetkeeper.service;

import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.repository.UserRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final AccessPolicy accessPolicy;

    public UserService(UserRepository users, AccessPolicy accessPolicy) {
        this.users = users;
        this.accessPolicy = accessPolicy;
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

    @Transactional(readOnly = true)
    public List<User> findAll(Long currentUserId) {
        accessPolicy.requireManager(currentUserId);
        return users.findAll();
    }
}
