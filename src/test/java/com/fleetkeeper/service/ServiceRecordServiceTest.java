package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.ServiceRecord;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.ServiceRecordRepository;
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
class ServiceRecordServiceTest {

    private static final Long USER_ID = 1L;
    private static final Long VEHICLE_ID = 2L;
    private static final Long RECORD_ID = 3L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    private final Vehicle vehicle = new Vehicle("CB1234AB", "Skoda", "Octavia");
    private final User driver = new User("Ivan Petrov", "ivan@example.com", Role.DRIVER);
    private final ServiceRecord openRecord =
            new ServiceRecord(vehicle, driver, "Brakes squeak", TODAY.minusDays(2));

    @Mock
    private ServiceRecordRepository serviceRecords;

    @Mock
    private VehicleLookup vehicleLookup;

    @Mock
    private VehicleAccessPolicy vehicleAccessPolicy;

    @Mock
    private AccessPolicy accessPolicy;

    private ServiceRecordService serviceRecordService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        serviceRecordService = new ServiceRecordService(
                serviceRecords, vehicleLookup, vehicleAccessPolicy, accessPolicy, clock);
    }

    @Test
    void reportedDamageStartsAsOpenRecord() {
        when(serviceRecords.save(any(ServiceRecord.class))).then(AdditionalAnswers.returnsFirstArg());

        ServiceRecord reported = serviceRecordService.report(USER_ID, VEHICLE_ID, "Brakes squeak");

        assertThat(reported.isResolved()).isFalse();
        assertThat(reported.getReportedOn()).isEqualTo(TODAY);
    }

    @Test
    void rejectsReportFromDriverOfAnotherVehicle() {
        when(vehicleAccessPolicy.requireCurrentDriver(USER_ID, VEHICLE_ID))
                .thenThrow(new ForbiddenException("Not yours"));

        assertThatThrownBy(() -> serviceRecordService.report(USER_ID, VEHICLE_ID, "Brakes squeak"))
                .isInstanceOf(ForbiddenException.class);
        verify(serviceRecords, never()).save(any());
    }

    @Test
    void resolvesOpenRecordToday() {
        when(serviceRecords.findById(RECORD_ID)).thenReturn(Optional.of(openRecord));

        ServiceRecord resolved = serviceRecordService.resolve(USER_ID, RECORD_ID);

        assertThat(resolved.getResolvedOn()).isEqualTo(TODAY);
    }

    @Test
    void cannotResolveRecordTwice() {
        openRecord.resolve(TODAY.minusDays(1));
        when(serviceRecords.findById(RECORD_ID)).thenReturn(Optional.of(openRecord));

        assertThatThrownBy(() -> serviceRecordService.resolve(USER_ID, RECORD_ID))
                .isInstanceOf(ConflictException.class);
        assertThat(openRecord.getResolvedOn()).isEqualTo(TODAY.minusDays(1));
    }
}
