package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.VehicleRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    private static final Long CURRENT_USER_ID = 1L;
    private static final Long VEHICLE_ID = 2L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    @Mock
    private VehicleRepository vehicles;

    @Mock
    private AccessPolicy accessPolicy;

    @Mock
    private VehicleLookup vehicleLookup;

    @Mock
    private OpenAssignments openAssignments;

    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        vehicleService = new VehicleService(vehicles, vehicleLookup, openAssignments, accessPolicy, clock);
    }

    @Test
    void addsVehicleWithNormalizedRegistrationNumber() {
        when(vehicles.save(any(Vehicle.class))).then(AdditionalAnswers.returnsFirstArg());

        Vehicle added = vehicleService.add(CURRENT_USER_ID, "cb 1234 ab", "Skoda", "Octavia");

        assertThat(added.getRegistrationNumber()).isEqualTo("CB1234AB");
    }

    @Test
    void rejectsSameRegistrationNumberWrittenDifferently() {
        when(vehicles.existsByRegistrationNumber("CB1234AB")).thenReturn(true);

        assertThatThrownBy(() -> vehicleService.add(CURRENT_USER_ID, "cb 1234 ab", "Dacia", "Duster"))
                .isInstanceOf(ConflictException.class);
        verify(vehicles, never()).save(any());
    }

    @Test
    void savesNothingWhenCurrentUserIsNotManager() {
        when(accessPolicy.requireManager(CURRENT_USER_ID)).thenThrow(new ForbiddenException("Only a manager"));

        assertThatThrownBy(() -> vehicleService.add(CURRENT_USER_ID, "CB1234AB", "Skoda", "Octavia"))
                .isInstanceOf(ForbiddenException.class);
        verify(vehicles, never()).save(any());
    }

    @Test
    void retiresVehicleAndClosesItsAssignments() {
        Vehicle vehicle = new Vehicle("CB1234AB", "Skoda", "Octavia");
        when(vehicleLookup.getActive(VEHICLE_ID)).thenReturn(vehicle);

        vehicleService.retire(CURRENT_USER_ID, VEHICLE_ID);

        assertThat(vehicle.isRetired()).isTrue();
        verify(openAssignments).closeForVehicle(VEHICLE_ID, TODAY);
    }
}
