package com.fleetkeeper.controller;

import com.fleetkeeper.service.DocumentService;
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
@RequestMapping("/vehicles/{vehicleId}/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse add(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @PathVariable Long vehicleId,
            @Valid @RequestBody CreateDocumentRequest request) {
        return DocumentResponse.from(
                documentService.add(currentUserId, vehicleId, request.toNewDocument()));
    }

    @GetMapping
    public List<DocumentResponse> findByVehicle(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @PathVariable Long vehicleId) {
        return documentService.findByVehicle(currentUserId, vehicleId).stream()
                .map(DocumentResponse::from)
                .toList();
    }
}
