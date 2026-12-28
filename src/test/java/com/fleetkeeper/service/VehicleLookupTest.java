package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.VehicleRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleLookupTest {

    private static final Long VEHICLE_ID = 2L;

    @Mock
    private VehicleRepository vehicles;

    @InjectMocks
    private VehicleLookup vehicleLookup;

    @Test
    void retiredVehicleCanBeReadButNotUsed() {
        Vehicle retired = new Vehicle("CB1234AB", "Skoda", "Octavia");
        retired.retire(LocalDate.of(2027, 1, 15));
        when(vehicles.findById(VEHICLE_ID)).thenReturn(Optional.of(retired));

        assertThat(vehicleLookup.get(VEHICLE_ID)).isSameAs(retired);
        assertThatThrownBy(() -> vehicleLookup.getActive(VEHICLE_ID)).isInstanceOf(ConflictException.class);
    }

    @Test
    void unknownVehicleIsNotFound() {
        when(vehicles.findById(VEHICLE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vehicleLookup.get(VEHICLE_ID)).isInstanceOf(NotFoundException.class);
    }
}
