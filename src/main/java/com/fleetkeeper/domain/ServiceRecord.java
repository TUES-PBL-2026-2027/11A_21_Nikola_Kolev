package com.fleetkeeper.domain;

import jakarta.persistence.Column;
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
@Table(name = "service_records")
public class ServiceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reported_by", nullable = false)
    private User reportedBy;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDate reportedOn;

    // Null while the repair is not finished.
    private LocalDate resolvedOn;

    // Required by JPA, which creates the object before filling its fields.
    protected ServiceRecord() {
    }

    public ServiceRecord(Vehicle vehicle, User reportedBy, String description, LocalDate reportedOn) {
        this.vehicle = vehicle;
        this.reportedBy = reportedBy;
        this.description = description;
        this.reportedOn = reportedOn;
    }

    public void resolve(LocalDate date) {
        if (isResolved()) {
            throw new IllegalStateException("The repair is already finished");
        }
        resolvedOn = date;
    }

    public boolean isResolved() {
        return resolvedOn != null;
    }

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public User getReportedBy() {
        return reportedBy;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getReportedOn() {
        return reportedOn;
    }

    public LocalDate getResolvedOn() {
        return resolvedOn;
    }
}
