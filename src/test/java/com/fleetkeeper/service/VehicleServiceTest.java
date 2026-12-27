package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    private static final Long CURRENT_USER_ID = 1L;

    @Mock
    private VehicleRepository vehicles;

    @Mock
    private AccessPolicy accessPolicy;

    @InjectMocks
    private VehicleService vehicleService;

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
}
