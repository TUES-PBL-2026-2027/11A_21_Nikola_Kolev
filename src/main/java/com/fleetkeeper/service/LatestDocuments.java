package com.fleetkeeper.service;

import com.fleetkeeper.domain.Document;
import com.fleetkeeper.repository.DocumentRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

// A renewed document is a new row, so only the newest one of each type counts.
@Component
public class LatestDocuments {

    private final DocumentRepository documents;

    public LatestDocuments(DocumentRepository documents) {
        this.documents = documents;
    }

    public Map<String, Document> byTypeName(Long vehicleId) {
        Map<String, Document> latest = new LinkedHashMap<>();
        for (Document document : documents.findByVehicleIdOrderByIssuedOnDescIdDesc(vehicleId)) {
            latest.putIfAbsent(document.getDocumentType().getName(), document);
        }
        return latest;
    }
}
