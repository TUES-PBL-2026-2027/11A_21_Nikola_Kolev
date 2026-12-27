package com.fleetkeeper.controller;

import com.fleetkeeper.domain.Vehicle;

public record VehicleResponse(Long id, String registrationNumber, String make, String model) {

    static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(), vehicle.getRegistrationNumber(), vehicle.getMake(), vehicle.getModel());
    }
}
