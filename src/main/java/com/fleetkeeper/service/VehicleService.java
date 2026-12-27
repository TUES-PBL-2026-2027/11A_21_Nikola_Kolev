package com.fleetkeeper.service;

import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.VehicleRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final VehicleRepository vehicles;
    private final AccessPolicy accessPolicy;

    public VehicleService(VehicleRepository vehicles, AccessPolicy accessPolicy) {
        this.vehicles = vehicles;
        this.accessPolicy = accessPolicy;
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
