package com.fleetkeeper.controller;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.service.VehicleDeadline;
import com.fleetkeeper.service.deadline.DeadlineStatus;
import java.time.LocalDate;

public record DeadlineResponse(
        Long vehicleId, String registrationNumber, String documentType,
        LocalDate expiresOn, Integer expiresAtKm, DeadlineStatus status) {

    static DeadlineResponse from(VehicleDeadline vehicleDeadline) {
        Deadline deadline = vehicleDeadline.document().getDeadline();
        return new DeadlineResponse(
                vehicleDeadline.vehicle().getId(),
                vehicleDeadline.vehicle().getRegistrationNumber(),
                vehicleDeadline.document().getDocumentType().getName(),
                deadline.expiresOn(),
                deadline.expiresAtKm(),
                vehicleDeadline.status());
    }
}
