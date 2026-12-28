package com.fleetkeeper.service;

import com.fleetkeeper.domain.DeadlineKind;
import com.fleetkeeper.domain.DocumentType;
import com.fleetkeeper.repository.DocumentTypeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentTypeService {

    private final DocumentTypeRepository documentTypes;
    private final AccessPolicy accessPolicy;

    public DocumentTypeService(DocumentTypeRepository documentTypes, AccessPolicy accessPolicy) {
        this.documentTypes = documentTypes;
        this.accessPolicy = accessPolicy;
    }

    @Transactional
    public DocumentType add(Long currentUserId, String name, DeadlineKind deadlineKind) {
        accessPolicy.requireManager(currentUserId);

        String trimmedName = name.strip();
        if (documentTypes.existsByNameIgnoreCase(trimmedName)) {
            throw new ConflictException("Document type " + trimmedName + " already exists");
        }
        return documentTypes.save(new DocumentType(trimmedName, deadlineKind));
    }

    @Transactional(readOnly = true)
    public List<DocumentType> findAll(Long currentUserId) {
        accessPolicy.requireManager(currentUserId);
        return documentTypes.findAll();
    }
}
