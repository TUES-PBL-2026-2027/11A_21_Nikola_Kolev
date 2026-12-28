package com.fleetkeeper.controller;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateAssignmentRequest(
        @NotNull Long driverId,
        @NotNull LocalDate startDate,
        LocalDate endDate) {
}
