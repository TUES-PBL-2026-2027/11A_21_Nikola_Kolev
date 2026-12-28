package com.fleetkeeper.service;

import com.fleetkeeper.domain.User;
import com.fleetkeeper.repository.AssignmentRepository;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

// A driver may act only for the vehicle that is assigned to them today.
@Component
public class VehicleAccessPolicy {

    private final AccessPolicy accessPolicy;
    private final AssignmentRepository assignments;
    private final Clock clock;

    public VehicleAccessPolicy(AccessPolicy accessPolicy, AssignmentRepository assignments, Clock clock) {
        this.accessPolicy = accessPolicy;
        this.assignments = assignments;
        this.clock = clock;
    }

    public User requireCurrentDriver(Long userId, Long vehicleId) {
        User user = accessPolicy.requireActiveUser(userId);
        if (!assignments.isDriving(userId, vehicleId, LocalDate.now(clock))) {
            throw new ForbiddenException("The vehicle is not assigned to you today");
        }
        return user;
    }
}
