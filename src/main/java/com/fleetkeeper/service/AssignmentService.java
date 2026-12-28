package com.fleetkeeper.service;

import com.fleetkeeper.domain.Assignment;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.AssignmentRepository;
import com.fleetkeeper.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignmentService {

    private final AssignmentRepository assignments;
    private final UserRepository users;
    private final VehicleLookup vehicleLookup;
    private final RequiredDocuments requiredDocuments;
    private final AccessPolicy accessPolicy;
    private final Clock clock;

    public AssignmentService(AssignmentRepository assignments, UserRepository users,
            VehicleLookup vehicleLookup, RequiredDocuments requiredDocuments,
            AccessPolicy accessPolicy, Clock clock) {
        this.assignments = assignments;
        this.users = users;
        this.vehicleLookup = vehicleLookup;
        this.requiredDocuments = requiredDocuments;
        this.accessPolicy = accessPolicy;
        this.clock = clock;
    }

    @Transactional
    public Assignment assign(Long currentUserId, Long vehicleId, Long driverId, LocalDate start, LocalDate end) {
        accessPolicy.requireManager(currentUserId);
        if (end != null && end.isBefore(start)) {
            throw new InvalidInputException("An assignment cannot end before it starts");
        }

        Vehicle vehicle = vehicleLookup.getActive(vehicleId);
        User driver = getActiveDriver(driverId);
        requireFreeVehicle(vehicleId, start, end);
        requiredDocuments.requireValid(vehicleId, laterOf(start, LocalDate.now(clock)));

        return assignments.save(new Assignment(vehicle, driver, start, end));
    }

    private User getActiveDriver(Long driverId) {
        User driver = users.findById(driverId)
                .orElseThrow(() -> new NotFoundException("User " + driverId + " does not exist"));
        if (driver.isManager()) {
            throw new InvalidInputException("A vehicle can be assigned only to a driver");
        }
        if (!driver.isActive()) {
            throw new ConflictException("The driver is deactivated");
        }
        return driver;
    }

    private void requireFreeVehicle(Long vehicleId, LocalDate start, LocalDate end) {
        boolean taken = assignments.findByVehicleId(vehicleId).stream()
                .anyMatch(existing -> existing.overlaps(start, end));
        if (taken) {
            throw new ConflictException("The vehicle already has a driver in this period");
        }
    }

    private static LocalDate laterOf(LocalDate first, LocalDate second) {
        return first.isAfter(second) ? first : second;
    }
}
