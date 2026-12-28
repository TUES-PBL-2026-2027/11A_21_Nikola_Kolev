package com.fleetkeeper.controller;

import com.fleetkeeper.domain.Assignment;
import java.time.LocalDate;

public record AssignmentResponse(
        Long id, Long vehicleId, Long driverId, String driverName, LocalDate startDate, LocalDate endDate) {

    static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getVehicle().getId(),
                assignment.getDriver().getId(),
                assignment.getDriver().getFullName(),
                assignment.getStartDate(),
                assignment.getEndDate());
    }
}
