package com.fleetkeeper.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReportDamageRequest(@NotBlank @Size(max = 1000) String description) {
}
