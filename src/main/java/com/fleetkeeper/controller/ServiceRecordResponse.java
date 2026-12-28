package com.fleetkeeper.controller;

import com.fleetkeeper.domain.ServiceRecord;
import java.time.LocalDate;

public record ServiceRecordResponse(
        Long id, Long vehicleId, String description, LocalDate reportedOn, LocalDate resolvedOn) {

    static ServiceRecordResponse from(ServiceRecord serviceRecord) {
        return new ServiceRecordResponse(
                serviceRecord.getId(),
                serviceRecord.getVehicle().getId(),
                serviceRecord.getDescription(),
                serviceRecord.getReportedOn(),
                serviceRecord.getResolvedOn());
    }
}
