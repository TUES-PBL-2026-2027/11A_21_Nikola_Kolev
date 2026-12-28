package com.fleetkeeper.controller;

import com.fleetkeeper.service.VehicleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse add(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @Valid @RequestBody CreateVehicleRequest request) {
        return VehicleResponse.from(vehicleService.add(
                currentUserId, request.registrationNumber(), request.make(), request.model()));
    }

    @GetMapping
    public List<VehicleResponse> findAll(@RequestHeader(CurrentUser.HEADER) Long currentUserId) {
        return vehicleService.findAll(currentUserId).stream()
                .map(VehicleResponse::from)
                .toList();
    }

    @PostMapping("/{vehicleId}/retire")
    public VehicleResponse retire(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId, @PathVariable Long vehicleId) {
        return VehicleResponse.from(vehicleService.retire(currentUserId, vehicleId));
    }
}
