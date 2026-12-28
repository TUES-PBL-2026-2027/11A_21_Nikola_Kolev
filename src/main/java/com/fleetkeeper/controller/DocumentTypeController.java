package com.fleetkeeper.controller;

import com.fleetkeeper.service.DocumentTypeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/document-types")
public class DocumentTypeController {

    private final DocumentTypeService documentTypeService;

    public DocumentTypeController(DocumentTypeService documentTypeService) {
        this.documentTypeService = documentTypeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentTypeResponse add(
            @RequestHeader(CurrentUser.HEADER) Long currentUserId,
            @Valid @RequestBody CreateDocumentTypeRequest request) {
        return DocumentTypeResponse.from(documentTypeService.add(
                currentUserId, request.name(), request.deadlineKind()));
    }

    @GetMapping
    public List<DocumentTypeResponse> findAll(@RequestHeader(CurrentUser.HEADER) Long currentUserId) {
        return documentTypeService.findAll(currentUserId).stream()
                .map(DocumentTypeResponse::from)
                .toList();
    }
}
