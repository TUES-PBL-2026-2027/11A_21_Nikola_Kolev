package com.fleetkeeper.service;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.Document;
import com.fleetkeeper.domain.DocumentType;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.DocumentRepository;
import com.fleetkeeper.repository.DocumentTypeRepository;
import com.fleetkeeper.repository.VehicleRepository;
import com.fleetkeeper.service.deadline.DeadlineRules;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentService {

    private final DocumentRepository documents;
    private final DocumentTypeRepository documentTypes;
    private final VehicleRepository vehicles;
    private final DeadlineRules deadlineRules;
    private final AccessPolicy accessPolicy;

    public DocumentService(DocumentRepository documents, DocumentTypeRepository documentTypes,
            VehicleRepository vehicles, DeadlineRules deadlineRules, AccessPolicy accessPolicy) {
        this.documents = documents;
        this.documentTypes = documentTypes;
        this.vehicles = vehicles;
        this.deadlineRules = deadlineRules;
        this.accessPolicy = accessPolicy;
    }

    // Renewing a document also adds a new one, so the old one stays in the history.
    @Transactional
    public Document add(Long currentUserId, Long vehicleId, NewDocument newDocument) {
        accessPolicy.requireManager(currentUserId);

        Vehicle vehicle = vehicles.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException("Vehicle " + vehicleId + " does not exist"));
        DocumentType type = documentTypes.findById(newDocument.documentTypeId())
                .orElseThrow(() -> new NotFoundException(
                        "Document type " + newDocument.documentTypeId() + " does not exist"));
        requireValidDeadline(type, newDocument.issuedOn(), newDocument.deadline());

        return documents.save(new Document(vehicle, type, newDocument.number(), newDocument.issuer(),
                newDocument.issuedOn(), newDocument.deadline(), newDocument.notes()));
    }

    @Transactional(readOnly = true)
    public List<Document> findByVehicle(Long currentUserId, Long vehicleId) {
        accessPolicy.requireManager(currentUserId);
        if (!vehicles.existsById(vehicleId)) {
            throw new NotFoundException("Vehicle " + vehicleId + " does not exist");
        }
        return documents.findByVehicleIdOrderByIssuedOnDescIdDesc(vehicleId);
    }

    private void requireValidDeadline(DocumentType type, LocalDate issuedOn, Deadline deadline) {
        if (!deadlineRules.forKind(type.getDeadlineKind()).accepts(deadline)) {
            throw new InvalidInputException(
                    type.getName() + " needs a deadline of kind " + type.getDeadlineKind());
        }
        if (deadline.expiresOn() != null && deadline.expiresOn().isBefore(issuedOn)) {
            throw new InvalidInputException("A document cannot expire before it is issued");
        }
    }
}
