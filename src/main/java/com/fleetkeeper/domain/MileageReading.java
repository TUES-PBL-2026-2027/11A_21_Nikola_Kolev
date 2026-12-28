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
@Table(name = "mileage_readings")
public class MileageReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by", nullable = false)
    private User recordedBy;

    @Column(nullable = false)
    private int km;

    @Column(nullable = false)
    private LocalDate recordedOn;

    // Required by JPA, which creates the object before filling its fields.
    protected MileageReading() {
    }

    public MileageReading(Vehicle vehicle, User recordedBy, int km, LocalDate recordedOn) {
        this.vehicle = vehicle;
        this.recordedBy = recordedBy;
        this.km = km;
        this.recordedOn = recordedOn;
    }

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public User getRecordedBy() {
        return recordedBy;
    }

    public int getKm() {
        return km;
    }

    public LocalDate getRecordedOn() {
        return recordedOn;
    }
}
