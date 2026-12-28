package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.DeadlineKind;
import com.fleetkeeper.domain.Document;
import com.fleetkeeper.domain.DocumentType;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.DocumentRepository;
import com.fleetkeeper.repository.DocumentTypeRepository;
import com.fleetkeeper.repository.VehicleRepository;
import com.fleetkeeper.service.deadline.DateDeadlineRule;
import com.fleetkeeper.service.deadline.DeadlineRules;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    private static final Long CURRENT_USER_ID = 1L;
    private static final Long VEHICLE_ID = 2L;
    private static final Long TYPE_ID = 3L;
    private static final LocalDate ISSUED_ON = LocalDate.of(2027, 1, 15);

    private final Vehicle vehicle = new Vehicle("CB1234AB", "Skoda", "Octavia");
    private final DocumentType vignette = new DocumentType("Vignette", DeadlineKind.DATE);

    @Mock
    private DocumentRepository documents;

    @Mock
    private DocumentTypeRepository documentTypes;

    @Mock
    private VehicleRepository vehicles;

    @Mock
    private AccessPolicy accessPolicy;

    private DocumentService documentService;

    @BeforeEach
    void setUp() {
        DeadlineRules rules = new DeadlineRules(List.of(new DateDeadlineRule()));
        documentService = new DocumentService(
                documents, documentTypes, new VehicleLookup(vehicles), rules, accessPolicy);
    }

    @Test
    void addsDocumentToVehicle() {
        givenVehicleAndType();
        when(documents.save(any(Document.class))).then(AdditionalAnswers.returnsFirstArg());

        Document added = add(new Deadline(ISSUED_ON.plusYears(1), null));

        assertThat(added.getVehicle()).isSameAs(vehicle);
        assertThat(added.getDocumentType()).isSameAs(vignette);
    }

    @Test
    void rejectsDeadlineThatDoesNotMatchDocumentType() {
        givenVehicleAndType();

        assertThatThrownBy(() -> add(new Deadline(null, 15_000))).isInstanceOf(InvalidInputException.class);
        verify(documents, never()).save(any());
    }

    @Test
    void rejectsDocumentThatExpiresBeforeItIsIssued() {
        givenVehicleAndType();

        assertThatThrownBy(() -> add(new Deadline(ISSUED_ON.minusDays(1), null)))
                .isInstanceOf(InvalidInputException.class);
        verify(documents, never()).save(any());
    }

    @Test
    void rejectsUnknownVehicle() {
        when(vehicles.findById(VEHICLE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> add(new Deadline(ISSUED_ON, null))).isInstanceOf(NotFoundException.class);
    }

    private void givenVehicleAndType() {
        when(vehicles.findById(VEHICLE_ID)).thenReturn(Optional.of(vehicle));
        when(documentTypes.findById(TYPE_ID)).thenReturn(Optional.of(vignette));
    }

    private Document add(Deadline deadline) {
        return documentService.add(CURRENT_USER_ID, VEHICLE_ID,
                new NewDocument(TYPE_ID, null, "National Toll Administration", ISSUED_ON, deadline, null));
    }
}
