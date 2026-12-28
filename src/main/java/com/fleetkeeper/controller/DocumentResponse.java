package com.fleetkeeper.controller;

import com.fleetkeeper.domain.Document;
import java.time.LocalDate;

public record DocumentResponse(
        Long id, String type, String number, String issuer, LocalDate issuedOn,
        LocalDate expiresOn, Integer expiresAtKm, String notes) {

    static DocumentResponse from(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getDocumentType().getName(),
                document.getNumber(),
                document.getIssuer(),
                document.getIssuedOn(),
                document.getDeadline().expiresOn(),
                document.getDeadline().expiresAtKm(),
                document.getNotes());
    }
}
