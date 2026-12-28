package com.fleetkeeper.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 12)
    private String registrationNumber;

    @Column(nullable = false, length = 50)
    private String make;

    @Column(nullable = false, length = 50)
    private String model;

    private LocalDate retiredOn;

    // Required by JPA, which creates the object before filling its fields.
    protected Vehicle() {
    }

    public Vehicle(String registrationNumber, String make, String model) {
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
    }

    public void retire(LocalDate date) {
        if (isRetired()) {
            throw new IllegalStateException("Vehicle is already retired");
        }
        retiredOn = date;
    }

    public boolean isRetired() {
        return retiredOn != null;
    }

    public Long getId() {
        return id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }
}
