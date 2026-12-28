package com.fleetkeeper.service;

import com.fleetkeeper.domain.Document;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.service.deadline.DeadlineStatus;

public record VehicleDeadline(Vehicle vehicle, Document document, DeadlineStatus status) {
}
