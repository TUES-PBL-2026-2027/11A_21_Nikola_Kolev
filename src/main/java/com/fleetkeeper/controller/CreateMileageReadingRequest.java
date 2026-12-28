package com.fleetkeeper.controller;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateMileageReadingRequest(@NotNull @PositiveOrZero Integer km) {
}
