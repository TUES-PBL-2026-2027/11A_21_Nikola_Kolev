package com.fleetkeeper.controller;

import com.fleetkeeper.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicles/{vehicleId}/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse assign(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @PathVariable Long vehicleId,
            @Valid @RequestBody CreateAssignmentRequest request) {
        return AssignmentResponse.from(assignmentService.assign(
                currentUserId, vehicleId, request.driverId(), request.startDate(), request.endDate()));
    }
}
