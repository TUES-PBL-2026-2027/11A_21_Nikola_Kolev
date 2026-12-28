package com.fleetkeeper.service;

import com.fleetkeeper.domain.Document;
import com.fleetkeeper.domain.MileageReading;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.AssignmentRepository;
import com.fleetkeeper.repository.MileageReadingRepository;
import com.fleetkeeper.repository.VehicleRepository;
import com.fleetkeeper.service.deadline.DeadlineRules;
import com.fleetkeeper.service.deadline.DeadlineStatus;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeadlineService {

    private static final int KM_WITHOUT_READINGS = 0;

    private final VehicleRepository vehicles;
    private final AssignmentRepository assignments;
    private final MileageReadingRepository readings;
    private final LatestDocuments latestDocuments;
    private final DeadlineRules deadlineRules;
    private final AccessPolicy accessPolicy;
    private final Clock clock;

    public DeadlineService(VehicleRepository vehicles, AssignmentRepository assignments,
            MileageReadingRepository readings, LatestDocuments latestDocuments,
            DeadlineRules deadlineRules, AccessPolicy accessPolicy, Clock clock) {
        this.vehicles = vehicles;
        this.assignments = assignments;
        this.readings = readings;
        this.latestDocuments = latestDocuments;
        this.deadlineRules = deadlineRules;
        this.accessPolicy = accessPolicy;
        this.clock = clock;
    }

    // A manager sees the whole fleet, a driver only the vehicles they drive today.
    @Transactional(readOnly = true)
    public List<VehicleDeadline> findExpiring(Long currentUserId) {
        User user = accessPolicy.requireActiveUser(currentUserId);
        LocalDate today = LocalDate.now(clock);
        List<Vehicle> visible = user.isManager()
                ? vehicles.findByRetiredOnIsNull()
                : assignments.findVehiclesDrivenBy(currentUserId, today);

        return visible.stream()
                .flatMap(vehicle -> expiringFor(vehicle, today))
                .toList();
    }

    private Stream<VehicleDeadline> expiringFor(Vehicle vehicle, LocalDate today) {
        int currentKm = readings.findFirstByVehicleIdOrderByRecordedOnDescIdDesc(vehicle.getId())
                .map(MileageReading::getKm)
                .orElse(KM_WITHOUT_READINGS);

        return latestDocuments.byTypeName(vehicle.getId()).values().stream()
                .map(document -> new VehicleDeadline(vehicle, document, statusOf(document, today, currentKm)))
                .filter(deadline -> deadline.status() != DeadlineStatus.VALID);
    }

    private DeadlineStatus statusOf(Document document, LocalDate today, int currentKm) {
        return deadlineRules.forKind(document.getDocumentType().getDeadlineKind())
                .check(document.getDeadline(), today, currentKm);
    }
}
