package com.fleetkeeper.service;

import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.VehicleRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final VehicleRepository vehicles;
    private final VehicleLookup vehicleLookup;
    private final OpenAssignments openAssignments;
    private final AccessPolicy accessPolicy;
    private final Clock clock;

    public VehicleService(VehicleRepository vehicles, VehicleLookup vehicleLookup,
            OpenAssignments openAssignments, AccessPolicy accessPolicy, Clock clock) {
        this.vehicles = vehicles;
        this.vehicleLookup = vehicleLookup;
        this.openAssignments = openAssignments;
        this.accessPolicy = accessPolicy;
        this.clock = clock;
    }

    @Transactional
    public Vehicle add(Long currentUserId, String registrationNumber, String make, String model) {
        accessPolicy.requireManager(currentUserId);

        String normalizedNumber = normalize(registrationNumber);
        if (vehicles.existsByRegistrationNumber(normalizedNumber)) {
            throw new ConflictException("Vehicle " + normalizedNumber + " already exists");
        }
        return vehicles.save(new Vehicle(normalizedNumber, make.strip(), model.strip()));
    }

    @Transactional
    public Vehicle retire(Long currentUserId, Long vehicleId) {
        accessPolicy.requireManager(currentUserId);

        LocalDate today = LocalDate.now(clock);
        Vehicle vehicle = vehicleLookup.getActive(vehicleId);
        vehicle.retire(today);
        openAssignments.closeForVehicle(vehicleId, today);
        return vehicle;
    }

    @Transactional(readOnly = true)
    public List<Vehicle> findAll(Long currentUserId) {
        accessPolicy.requireManager(currentUserId);
        return vehicles.findAll();
    }

    // "cb 1234 ab" and "CB1234AB" are the same plate, but the database would accept both.
    private static String normalize(String registrationNumber) {
        return registrationNumber.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
    }
}
