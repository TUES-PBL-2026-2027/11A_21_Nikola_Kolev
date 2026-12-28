package com.fleetkeeper.repository;

import com.fleetkeeper.domain.Assignment;
import com.fleetkeeper.domain.Vehicle;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByVehicleId(Long vehicleId);

    List<Assignment> findByDriverId(Long driverId);

    @Query("""
            select count(a) > 0
            from Assignment a
            where a.driver.id = :driverId
              and a.vehicle.id = :vehicleId
              and a.startDate <= :date
              and (a.endDate is null or a.endDate >= :date)
            """)
    boolean isDriving(Long driverId, Long vehicleId, LocalDate date);

    @Query("""
            select a.vehicle
            from Assignment a
            where a.driver.id = :driverId
              and a.vehicle.retiredOn is null
              and a.startDate <= :date
              and (a.endDate is null or a.endDate >= :date)
            """)
    List<Vehicle> findVehiclesDrivenBy(Long driverId, LocalDate date);
}
