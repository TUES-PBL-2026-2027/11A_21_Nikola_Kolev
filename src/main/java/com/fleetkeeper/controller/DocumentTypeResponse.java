package com.fleetkeeper.controller;

import com.fleetkeeper.domain.DeadlineKind;
import com.fleetkeeper.domain.DocumentType;

public record DocumentTypeResponse(Long id, String name, DeadlineKind deadlineKind) {

    static DocumentTypeResponse from(DocumentType documentType) {
        return new DocumentTypeResponse(
                documentType.getId(), documentType.getName(), documentType.getDeadlineKind());
    }
}
