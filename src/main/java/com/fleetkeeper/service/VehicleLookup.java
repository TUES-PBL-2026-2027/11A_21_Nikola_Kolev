package com.fleetkeeper.service;

import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.VehicleRepository;
import org.springframework.stereotype.Component;

@Component
public class VehicleLookup {

    private final VehicleRepository vehicles;

    public VehicleLookup(VehicleRepository vehicles) {
        this.vehicles = vehicles;
    }

    public Vehicle get(Long vehicleId) {
        return vehicles.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException("Vehicle " + vehicleId + " does not exist"));
    }

    public Vehicle getActive(Long vehicleId) {
        Vehicle vehicle = get(vehicleId);
        if (vehicle.isRetired()) {
            throw new ConflictException("Vehicle " + vehicleId + " is retired");
        }
        return vehicle;
    }
}
