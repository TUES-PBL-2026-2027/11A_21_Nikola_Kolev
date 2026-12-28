package com.fleetkeeper.controller;

import com.fleetkeeper.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse add(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @Valid @RequestBody CreateUserRequest request) {
        return UserResponse.from(userService.add(
                currentUserId, request.fullName(), request.email(), request.role()));
    }

    @GetMapping
    public List<UserResponse> findAll(@RequestHeader(CurrentUser.HEADER) Long currentUserId) {
        return userService.findAll(currentUserId).stream()
                .map(UserResponse::from)
                .toList();
    }

    @PostMapping("/{userId}/deactivate")
    public UserResponse deactivate(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId, @PathVariable Long userId) {
        return UserResponse.from(userService.deactivate(currentUserId, userId));
    }
}
