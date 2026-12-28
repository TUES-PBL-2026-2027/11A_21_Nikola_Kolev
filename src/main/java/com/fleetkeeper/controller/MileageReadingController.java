package com.fleetkeeper.controller;

import com.fleetkeeper.service.MileageReadingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicles/{vehicleId}/mileage-readings")
public class MileageReadingController {

    private final MileageReadingService mileageReadingService;

    public MileageReadingController(MileageReadingService mileageReadingService) {
        this.mileageReadingService = mileageReadingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MileageReadingResponse record(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @PathVariable Long vehicleId,
            @Valid @RequestBody CreateMileageReadingRequest request) {
        return MileageReadingResponse.from(
                mileageReadingService.record(currentUserId, vehicleId, request.km()));
    }
}
