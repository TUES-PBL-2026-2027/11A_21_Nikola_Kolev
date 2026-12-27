package com.fleetkeeper.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateVehicleRequest(
        @NotBlank @Size(max = 12) String registrationNumber,
        @NotBlank @Size(max = 50) String make,
        @NotBlank @Size(max = 50) String model) {
}
