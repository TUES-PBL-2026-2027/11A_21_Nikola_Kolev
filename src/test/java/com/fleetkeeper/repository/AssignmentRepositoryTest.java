package com.fleetkeeper.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.fleetkeeper.domain.Assignment;
import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class AssignmentRepositoryTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);
    private static final LocalDate END = LocalDate.of(2027, 1, 20);

    @Autowired
    private AssignmentRepository assignments;

    @Autowired
    private VehicleRepository vehicles;

    @Autowired
    private UserRepository users;

    private Vehicle vehicle;
    private User driver;

    @BeforeEach
    void setUp() {
        vehicle = vehicles.save(new Vehicle("CB1234AB", "Skoda", "Octavia"));
        driver = users.save(new User("Ivan Petrov", "ivan@example.com", Role.DRIVER));
    }

    @Test
    void driverDrivesVehicleFromFirstToLastDay() {
        assignments.save(new Assignment(vehicle, driver, START, END));

        assertThat(isDrivingOn(START.minusDays(1))).isFalse();
        assertThat(isDrivingOn(START)).isTrue();
        assertThat(isDrivingOn(END)).isTrue();
        assertThat(isDrivingOn(END.plusDays(1))).isFalse();
    }

    @Test
    void assignmentWithoutEndStaysCurrent() {
        assignments.save(new Assignment(vehicle, driver, START, null));

        assertThat(isDrivingOn(START.plusYears(1))).isTrue();
    }

    private boolean isDrivingOn(LocalDate date) {
        return assignments.isDriving(driver.getId(), vehicle.getId(), date);
    }
}
