package com.fleetkeeper.controller;

import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;

public record UserResponse(Long id, String fullName, String email, Role role, boolean active) {

    static UserResponse from(User user) {
        return new UserResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isActive());
    }
}
