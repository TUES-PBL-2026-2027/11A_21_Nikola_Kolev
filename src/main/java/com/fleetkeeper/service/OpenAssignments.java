package com.fleetkeeper.service;

import com.fleetkeeper.domain.Assignment;
import com.fleetkeeper.repository.AssignmentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

// Ends the current assignments and cancels the ones that have not started yet.
@Component
public class OpenAssignments {

    private final AssignmentRepository assignments;

    public OpenAssignments(AssignmentRepository assignments) {
        this.assignments = assignments;
    }

    public void closeForVehicle(Long vehicleId, LocalDate today) {
        close(assignments.findByVehicleId(vehicleId), today);
    }

    public void closeForDriver(Long driverId, LocalDate today) {
        close(assignments.findByDriverId(driverId), today);
    }

    private void close(List<Assignment> candidates, LocalDate today) {
        for (Assignment assignment : candidates) {
            if (assignment.startsAfter(today)) {
                assignments.delete(assignment);
            } else if (assignment.overlaps(today, null)) {
                assignment.endOn(today);
            }
        }
    }
}
