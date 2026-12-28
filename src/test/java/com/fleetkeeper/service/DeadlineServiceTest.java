package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.DeadlineKind;
import com.fleetkeeper.domain.Document;
import com.fleetkeeper.domain.DocumentType;
import com.fleetkeeper.domain.MileageReading;
import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.AssignmentRepository;
import com.fleetkeeper.repository.DocumentRepository;
import com.fleetkeeper.repository.MileageReadingRepository;
import com.fleetkeeper.repository.VehicleRepository;
import com.fleetkeeper.service.deadline.DateDeadlineRule;
import com.fleetkeeper.service.deadline.DeadlineRules;
import com.fleetkeeper.service.deadline.DeadlineStatus;
import com.fleetkeeper.service.deadline.MileageDeadlineRule;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeadlineServiceTest {

    private static final Long USER_ID = 1L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    private final Vehicle vehicle = new Vehicle("CB1234AB", "Skoda", "Octavia");
    private final User manager = new User("Maria Ivanova", "maria@example.com", Role.MANAGER);
    private final User driver = new User("Ivan Petrov", "ivan@example.com", Role.DRIVER);

    @Mock
    private VehicleRepository vehicles;

    @Mock
    private AssignmentRepository assignments;

    @Mock
    private MileageReadingRepository readings;

    @Mock
    private DocumentRepository documents;

    @Mock
    private AccessPolicy accessPolicy;

    private DeadlineService deadlineService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        DeadlineRules rules = new DeadlineRules(List.of(new DateDeadlineRule(), new MileageDeadlineRule()));
        deadlineService = new DeadlineService(
                vehicles, assignments, readings, new LatestDocuments(documents), rules, accessPolicy, clock);
    }

    @Test
    void showsManagerOnlyDocumentsThatNeedAttention() {
        when(accessPolicy.requireActiveUser(USER_ID)).thenReturn(manager);
        when(vehicles.findByRetiredOnIsNull()).thenReturn(List.of(vehicle));
        givenDocuments(
                document("Vignette", DeadlineKind.DATE, new Deadline(TODAY.minusDays(1), null)),
                document("Insurance", DeadlineKind.DATE, new Deadline(TODAY.plusYears(1), null)));

        assertThat(deadlineService.findExpiring(USER_ID))
                .singleElement()
                .satisfies(found -> {
                    assertThat(found.document().getDocumentType().getName()).isEqualTo("Vignette");
                    assertThat(found.status()).isEqualTo(DeadlineStatus.EXPIRED);
                });
    }

    @Test
    void usesLatestMileageForServiceDeadlines() {
        when(accessPolicy.requireActiveUser(USER_ID)).thenReturn(manager);
        when(vehicles.findByRetiredOnIsNull()).thenReturn(List.of(vehicle));
        when(readings.findFirstByVehicleIdOrderByRecordedOnDescIdDesc(any()))
                .thenReturn(Optional.of(new MileageReading(vehicle, driver, 14_500, TODAY)));
        givenDocuments(document("Service", DeadlineKind.MILEAGE, new Deadline(null, 15_000)));

        assertThat(deadlineService.findExpiring(USER_ID))
                .extracting(VehicleDeadline::status)
                .containsExactly(DeadlineStatus.EXPIRING);
    }

    @Test
    void showsDriverOnlyVehiclesTheyDrive() {
        when(accessPolicy.requireActiveUser(USER_ID)).thenReturn(driver);
        when(assignments.findVehiclesDrivenBy(USER_ID, TODAY)).thenReturn(List.of());

        assertThat(deadlineService.findExpiring(USER_ID)).isEmpty();
        verify(vehicles, never()).findByRetiredOnIsNull();
    }

    private void givenDocuments(Document... newestFirst) {
        when(documents.findByVehicleIdOrderByIssuedOnDescIdDesc(any())).thenReturn(List.of(newestFirst));
    }

    private Document document(String typeName, DeadlineKind kind, Deadline deadline) {
        return new Document(vehicle, new DocumentType(typeName, kind), null, "Issuer",
                TODAY.minusYears(1), deadline, null);
    }
}
