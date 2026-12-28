package com.fleetkeeper.service;

import com.fleetkeeper.domain.ServiceRecord;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.ServiceRecordRepository;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceRecordService {

    private final ServiceRecordRepository serviceRecords;
    private final VehicleLookup vehicleLookup;
    private final VehicleAccessPolicy vehicleAccessPolicy;
    private final AccessPolicy accessPolicy;
    private final Clock clock;

    public ServiceRecordService(ServiceRecordRepository serviceRecords, VehicleLookup vehicleLookup,
            VehicleAccessPolicy vehicleAccessPolicy, AccessPolicy accessPolicy, Clock clock) {
        this.serviceRecords = serviceRecords;
        this.vehicleLookup = vehicleLookup;
        this.vehicleAccessPolicy = vehicleAccessPolicy;
        this.accessPolicy = accessPolicy;
        this.clock = clock;
    }

    @Transactional
    public ServiceRecord report(Long currentUserId, Long vehicleId, String description) {
        Vehicle vehicle = vehicleLookup.getActive(vehicleId);
        User driver = vehicleAccessPolicy.requireCurrentDriver(currentUserId, vehicleId);
        return serviceRecords.save(
                new ServiceRecord(vehicle, driver, description.strip(), LocalDate.now(clock)));
    }

    // The loaded record is saved by the transaction, so there is no call to save().
    @Transactional
    public ServiceRecord resolve(Long currentUserId, Long serviceRecordId) {
        accessPolicy.requireManager(currentUserId);

        ServiceRecord serviceRecord = serviceRecords.findById(serviceRecordId)
                .orElseThrow(() -> new NotFoundException("Service record " + serviceRecordId + " does not exist"));
        if (serviceRecord.isResolved()) {
            throw new ConflictException("The repair is already finished");
        }
        serviceRecord.resolve(LocalDate.now(clock));
        return serviceRecord;
    }
}
