package com.fleetkeeper.controller;

import com.fleetkeeper.domain.DeadlineKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateDocumentTypeRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull DeadlineKind deadlineKind) {
}
