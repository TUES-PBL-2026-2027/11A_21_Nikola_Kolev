package com.fleetkeeper.controller;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.service.NewDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateDocumentRequest(
        @NotNull Long documentTypeId,
        @Size(max = 50) String number,
        @NotBlank @Size(max = 100) String issuer,
        @NotNull LocalDate issuedOn,
        LocalDate expiresOn,
        @Positive Integer expiresAtKm,
        @Size(max = 500) String notes) {

    NewDocument toNewDocument() {
        return new NewDocument(
                documentTypeId, number, issuer, issuedOn, new Deadline(expiresOn, expiresAtKm), notes);
    }
}
