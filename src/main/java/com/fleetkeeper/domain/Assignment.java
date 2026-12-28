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
@Table(name = "vehicle_assignments")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private User driver;

    @Column(nullable = false)
    private LocalDate startDate;

    // Null while there is no planned end. The end date itself is still part of the period.
    private LocalDate endDate;

    // Required by JPA, which creates the object before filling its fields.
    protected Assignment() {
    }

    public Assignment(Vehicle vehicle, User driver, LocalDate startDate, LocalDate endDate) {
        this.vehicle = vehicle;
        this.driver = driver;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public boolean overlaps(LocalDate otherStart, LocalDate otherEnd) {
        boolean startsBeforeOtherEnds = otherEnd == null || !startDate.isAfter(otherEnd);
        boolean endsAfterOtherStarts = endDate == null || !endDate.isBefore(otherStart);
        return startsBeforeOtherEnds && endsAfterOtherStarts;
    }

    public boolean startsAfter(LocalDate date) {
        return startDate.isAfter(date);
    }

    public void endOn(LocalDate date) {
        if (startsAfter(date)) {
            throw new IllegalStateException("An assignment cannot end before it starts");
        }
        endDate = date;
    }

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public User getDriver() {
        return driver;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
}
