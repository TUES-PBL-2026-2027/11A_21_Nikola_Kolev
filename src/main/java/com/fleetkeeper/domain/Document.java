package com.fleetkeeper.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_type_id", nullable = false)
    private DocumentType documentType;

    @Column(length = 50)
    private String number;

    @Column(nullable = false, length = 100)
    private String issuer;

    @Column(nullable = false)
    private LocalDate issuedOn;

    @Embedded
    private Deadline deadline;

    @Column(length = 500)
    private String notes;

    // Required by JPA, which creates the object before filling its fields.
    protected Document() {
    }

    public Document(Vehicle vehicle, DocumentType documentType, String number, String issuer,
            LocalDate issuedOn, Deadline deadline, String notes) {
        this.vehicle = vehicle;
        this.documentType = documentType;
        this.number = number;
        this.issuer = issuer;
        this.issuedOn = issuedOn;
        this.deadline = deadline;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public String getNumber() {
        return number;
    }

    public String getIssuer() {
        return issuer;
    }

    public LocalDate getIssuedOn() {
        return issuedOn;
    }

    public Deadline getDeadline() {
        return deadline;
    }

    public String getNotes() {
        return notes;
    }
}
