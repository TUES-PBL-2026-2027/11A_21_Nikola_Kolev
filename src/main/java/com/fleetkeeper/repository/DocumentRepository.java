package com.fleetkeeper.repository;

import com.fleetkeeper.domain.Document;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    // Loads the type together with the document instead of one more query per row.
    @EntityGraph(attributePaths = "documentType")
    List<Document> findByVehicleIdOrderByIssuedOnDescIdDesc(Long vehicleId);
}
