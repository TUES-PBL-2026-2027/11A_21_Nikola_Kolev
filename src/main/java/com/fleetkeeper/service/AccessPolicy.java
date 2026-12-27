package com.fleetkeeper.service;

import com.fleetkeeper.domain.User;
import com.fleetkeeper.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class AccessPolicy {

    private final UserRepository users;

    public AccessPolicy(UserRepository users) {
        this.users = users;
    }

    public User requireActiveUser(Long userId) {
        return users.findById(userId)
                .filter(User::isActive)
                .orElseThrow(() -> new ForbiddenException("Unknown or deactivated user"));
    }

    public User requireManager(Long userId) {
        User user = requireActiveUser(userId);
        if (!user.isManager()) {
            throw new ForbiddenException("Only a manager can do this");
        }
        return user;
    }
}
