package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.MileageReading;
import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.MileageReadingRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MileageReadingServiceTest {

    private static final Long DRIVER_ID = 1L;
    private static final Long VEHICLE_ID = 2L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);
    private static final int PREVIOUS_KM = 50_000;

    private final Vehicle vehicle = new Vehicle("CB1234AB", "Skoda", "Octavia");
    private final User driver = new User("Ivan Petrov", "ivan@example.com", Role.DRIVER);

    @Mock
    private MileageReadingRepository readings;

    @Mock
    private VehicleLookup vehicleLookup;

    @Mock
    private VehicleAccessPolicy vehicleAccessPolicy;

    private MileageReadingService mileageReadingService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        mileageReadingService = new MileageReadingService(readings, vehicleLookup, vehicleAccessPolicy, clock);
    }

    @Test
    void recordsReadingEqualToThePreviousOne() {
        givenPreviousReading();
        when(readings.save(any(MileageReading.class))).then(AdditionalAnswers.returnsFirstArg());

        MileageReading reading = mileageReadingService.record(DRIVER_ID, VEHICLE_ID, PREVIOUS_KM);

        assertThat(reading.getKm()).isEqualTo(PREVIOUS_KM);
        assertThat(reading.getRecordedOn()).isEqualTo(TODAY);
    }

    @Test
    void rejectsReadingLowerThanThePreviousOne() {
        givenPreviousReading();

        assertThatThrownBy(() -> mileageReadingService.record(DRIVER_ID, VEHICLE_ID, PREVIOUS_KM - 1))
                .isInstanceOf(ConflictException.class);
        verify(readings, never()).save(any());
    }

    @Test
    void rejectsDriverOfAnotherVehicle() {
        when(vehicleAccessPolicy.requireCurrentDriver(DRIVER_ID, VEHICLE_ID))
                .thenThrow(new ForbiddenException("Not yours"));

        assertThatThrownBy(() -> mileageReadingService.record(DRIVER_ID, VEHICLE_ID, PREVIOUS_KM))
                .isInstanceOf(ForbiddenException.class);
        verify(readings, never()).save(any());
    }

    private void givenPreviousReading() {
        when(readings.findFirstByVehicleIdOrderByRecordedOnDescIdDesc(VEHICLE_ID))
                .thenReturn(Optional.of(new MileageReading(vehicle, driver, PREVIOUS_KM, TODAY.minusDays(7))));
    }
}
