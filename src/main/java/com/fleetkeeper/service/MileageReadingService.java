package com.fleetkeeper.service;

import com.fleetkeeper.domain.MileageReading;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.MileageReadingRepository;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MileageReadingService {

    private final MileageReadingRepository readings;
    private final VehicleLookup vehicleLookup;
    private final VehicleAccessPolicy vehicleAccessPolicy;
    private final Clock clock;

    public MileageReadingService(MileageReadingRepository readings, VehicleLookup vehicleLookup,
            VehicleAccessPolicy vehicleAccessPolicy, Clock clock) {
        this.readings = readings;
        this.vehicleLookup = vehicleLookup;
        this.vehicleAccessPolicy = vehicleAccessPolicy;
        this.clock = clock;
    }

    @Transactional
    public MileageReading record(Long currentUserId, Long vehicleId, int km) {
        Vehicle vehicle = vehicleLookup.getActive(vehicleId);
        User driver = vehicleAccessPolicy.requireCurrentDriver(currentUserId, vehicleId);

        readings.findFirstByVehicleIdOrderByRecordedOnDescIdDesc(vehicleId)
                .filter(previous -> km < previous.getKm())
                .ifPresent(previous -> {
                    throw new ConflictException("The last reading is already " + previous.getKm() + " km");
                });
        return readings.save(new MileageReading(vehicle, driver, km, LocalDate.now(clock)));
    }
}
