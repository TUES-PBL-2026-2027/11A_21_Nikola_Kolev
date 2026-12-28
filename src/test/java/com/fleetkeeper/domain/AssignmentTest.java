package com.fleetkeeper.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AssignmentTest {

    private final Vehicle vehicle = new Vehicle("CB1234AB", "Skoda", "Octavia");
    private final User driver = new User("Ivan Petrov", "ivan@example.com", Role.DRIVER);

    // The existing assignment is from 10 to 20 January; an empty end means "no planned end".
    @ParameterizedTest
    @CsvSource({
        "2027-01-01, 2027-01-09, false",
        "2027-01-01, 2027-01-10, true",
        "2027-01-12, 2027-01-15, true",
        "2027-01-01, 2027-01-31, true",
        "2027-01-20, 2027-01-31, true",
        "2027-01-21, 2027-01-31, false",
        "2027-01-01,           , true",
        "2027-01-21,           , false"
    })
    void overlapsOnlyWhenPeriodsShareAtLeastOneDay(LocalDate start, LocalDate end, boolean expected) {
        Assignment existing = new Assignment(
                vehicle, driver, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 20));

        assertThat(existing.overlaps(start, end)).isEqualTo(expected);
    }

    @Test
    void assignmentWithoutEndOverlapsEverythingAfterItsStart() {
        Assignment existing = new Assignment(vehicle, driver, LocalDate.of(2027, 1, 10), null);

        assertThat(existing.overlaps(LocalDate.of(2030, 1, 1), null)).isTrue();
        assertThat(existing.overlaps(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 9))).isFalse();
    }
}
