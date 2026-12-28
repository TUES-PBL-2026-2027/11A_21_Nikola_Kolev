package com.fleetkeeper.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "document_types")
public class DocumentType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeadlineKind deadlineKind;

    // Required by JPA, which creates the object before filling its fields.
    protected DocumentType() {
    }

    public DocumentType(String name, DeadlineKind deadlineKind) {
        this.name = name;
        this.deadlineKind = deadlineKind;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public DeadlineKind getDeadlineKind() {
        return deadlineKind;
    }
}
