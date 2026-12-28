package com.fleetkeeper.repository;

import com.fleetkeeper.domain.MileageReading;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MileageReadingRepository extends JpaRepository<MileageReading, Long> {

    Optional<MileageReading> findFirstByVehicleIdOrderByRecordedOnDescIdDesc(Long vehicleId);
}
