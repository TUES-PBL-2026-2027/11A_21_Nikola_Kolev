package com.fleetkeeper.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fleetkeeper.domain.Vehicle;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class VehicleRepositoryTest {

    private static final String REGISTRATION_NUMBER = "CB1234AB";

    @Autowired
    private VehicleRepository vehicles;

    @Test
    void recognizesTakenRegistrationNumber() {
        vehicles.saveAndFlush(new Vehicle(REGISTRATION_NUMBER, "Skoda", "Octavia"));

        assertThat(vehicles.existsByRegistrationNumber(REGISTRATION_NUMBER)).isTrue();
        assertThat(vehicles.existsByRegistrationNumber("CB9999XX")).isFalse();
    }

    @Test
    void rejectsDuplicateRegistrationNumber() {
        vehicles.saveAndFlush(new Vehicle(REGISTRATION_NUMBER, "Skoda", "Octavia"));

        Vehicle duplicate = new Vehicle(REGISTRATION_NUMBER, "Dacia", "Duster");

        assertThatThrownBy(() -> vehicles.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
