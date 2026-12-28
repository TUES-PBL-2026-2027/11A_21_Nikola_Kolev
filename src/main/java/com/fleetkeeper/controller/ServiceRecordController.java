package com.fleetkeeper.controller;

import com.fleetkeeper.service.ServiceRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServiceRecordController {

    private final ServiceRecordService serviceRecordService;

    public ServiceRecordController(ServiceRecordService serviceRecordService) {
        this.serviceRecordService = serviceRecordService;
    }

    @PostMapping("/vehicles/{vehicleId}/service-records")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRecordResponse report(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @PathVariable Long vehicleId,
            @Valid @RequestBody ReportDamageRequest request) {
        return ServiceRecordResponse.from(
                serviceRecordService.report(currentUserId, vehicleId, request.description()));
    }

    @PostMapping("/service-records/{serviceRecordId}/resolve")
    public ServiceRecordResponse resolve(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @PathVariable Long serviceRecordId) {
        return ServiceRecordResponse.from(serviceRecordService.resolve(currentUserId, serviceRecordId));
    }
}
