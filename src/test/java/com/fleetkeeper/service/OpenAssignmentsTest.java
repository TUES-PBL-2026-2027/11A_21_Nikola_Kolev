package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Assignment;
import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.AssignmentRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OpenAssignmentsTest {

    private static final Long VEHICLE_ID = 2L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    @Mock
    private AssignmentRepository assignments;

    @InjectMocks
    private OpenAssignments openAssignments;

    @Test
    void currentAssignmentEndsToday() {
        Assignment current = givenAssignment(TODAY.minusDays(5), null);

        openAssignments.closeForVehicle(VEHICLE_ID, TODAY);

        assertThat(current.getEndDate()).isEqualTo(TODAY);
        verify(assignments, never()).delete(any());
    }

    @Test
    void finishedAssignmentKeepsItsEndDate() {
        Assignment finished = givenAssignment(TODAY.minusDays(5), TODAY.minusDays(1));

        openAssignments.closeForVehicle(VEHICLE_ID, TODAY);

        assertThat(finished.getEndDate()).isEqualTo(TODAY.minusDays(1));
    }

    @Test
    void futureAssignmentIsCancelled() {
        Assignment future = givenAssignment(TODAY.plusDays(1), null);

        openAssignments.closeForVehicle(VEHICLE_ID, TODAY);

        verify(assignments).delete(future);
    }

    private Assignment givenAssignment(LocalDate start, LocalDate end) {
        Assignment assignment = new Assignment(
                new Vehicle("CB1234AB", "Skoda", "Octavia"),
                new User("Ivan Petrov", "ivan@example.com", Role.DRIVER), start, end);
        when(assignments.findByVehicleId(VEHICLE_ID)).thenReturn(List.of(assignment));
        return assignment;
    }
}
