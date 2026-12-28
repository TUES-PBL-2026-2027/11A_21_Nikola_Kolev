package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Assignment;
import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.AssignmentRepository;
import com.fleetkeeper.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    private static final Long CURRENT_USER_ID = 1L;
    private static final Long VEHICLE_ID = 2L;
    private static final Long DRIVER_ID = 3L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    private final Vehicle vehicle = new Vehicle("CB1234AB", "Skoda", "Octavia");
    private final User driver = new User("Ivan Petrov", "ivan@example.com", Role.DRIVER);

    @Mock
    private AssignmentRepository assignments;

    @Mock
    private UserRepository users;

    @Mock
    private VehicleLookup vehicleLookup;

    @Mock
    private RequiredDocuments requiredDocuments;

    @Mock
    private AccessPolicy accessPolicy;

    private AssignmentService assignmentService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        assignmentService = new AssignmentService(
                assignments, users, vehicleLookup, requiredDocuments, accessPolicy, clock);
    }

    @Test
    void assignsFreeVehicleToDriver() {
        givenVehicleAndUser(driver);
        when(assignments.save(any(Assignment.class))).then(AdditionalAnswers.returnsFirstArg());

        Assignment assignment = assign(TODAY, null);

        assertThat(assignment.getVehicle()).isSameAs(vehicle);
        assertThat(assignment.getDriver()).isSameAs(driver);
    }

    @Test
    void rejectsPeriodThatOverlapsAnotherAssignment() {
        givenVehicleAndUser(driver);
        when(assignments.findByVehicleId(VEHICLE_ID))
                .thenReturn(List.of(new Assignment(vehicle, driver, TODAY.minusDays(5), TODAY)));

        assertRejected(ConflictException.class, TODAY, null);
    }

    @Test
    void rejectsVehicleWithoutValidDocuments() {
        givenVehicleAndUser(driver);
        doThrow(new ConflictException("Expired")).when(requiredDocuments).requireValid(VEHICLE_ID, TODAY);

        assertRejected(ConflictException.class, TODAY, null);
    }

    @Test
    void checksDocumentsOnTheFirstDayOfFutureAssignment() {
        givenVehicleAndUser(driver);

        assign(TODAY.plusMonths(1), null);

        verify(requiredDocuments).requireValid(VEHICLE_ID, TODAY.plusMonths(1));
    }

    @Test
    void rejectsManagerAsDriver() {
        givenVehicleAndUser(new User("Maria Ivanova", "maria@example.com", Role.MANAGER));

        assertRejected(InvalidInputException.class, TODAY, null);
    }

    @Test
    void rejectsDeactivatedDriver() {
        driver.deactivate(TODAY);
        givenVehicleAndUser(driver);

        assertRejected(ConflictException.class, TODAY, null);
    }

    @Test
    void rejectsEndBeforeStart() {
        assertRejected(InvalidInputException.class, TODAY, TODAY.minusDays(1));
    }

    private void givenVehicleAndUser(User user) {
        when(vehicleLookup.getActive(VEHICLE_ID)).thenReturn(vehicle);
        when(users.findById(DRIVER_ID)).thenReturn(Optional.of(user));
    }

    private Assignment assign(LocalDate start, LocalDate end) {
        return assignmentService.assign(CURRENT_USER_ID, VEHICLE_ID, DRIVER_ID, start, end);
    }

    private void assertRejected(Class<? extends Exception> expected, LocalDate start, LocalDate end) {
        assertThatThrownBy(() -> assign(start, end)).isInstanceOf(expected);
        verify(assignments, never()).save(any());
    }
}
