package com.fleetkeeper.repository;

import com.fleetkeeper.domain.Assignment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByVehicleId(Long vehicleId);
}
