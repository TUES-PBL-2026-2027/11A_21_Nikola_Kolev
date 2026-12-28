package com.fleetkeeper.repository;

import com.fleetkeeper.domain.Vehicle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByRegistrationNumber(String registrationNumber);

    List<Vehicle> findByRetiredOnIsNull();
}
