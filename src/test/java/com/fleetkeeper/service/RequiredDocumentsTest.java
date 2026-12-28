package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.DeadlineKind;
import com.fleetkeeper.domain.Document;
import com.fleetkeeper.domain.DocumentType;
import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.repository.DocumentRepository;
import com.fleetkeeper.service.deadline.DateDeadlineRule;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RequiredDocumentsTest {

    private static final Long VEHICLE_ID = 2L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);
    private static final String INSPECTION = RequiredDocuments.TYPE_NAMES.get(0);
    private static final String INSURANCE = RequiredDocuments.TYPE_NAMES.get(1);

    @Mock
    private DocumentRepository documents;

    private RequiredDocuments requiredDocuments;

    @BeforeEach
    void setUp() {
        requiredDocuments = new RequiredDocuments(new LatestDocuments(documents), new DateDeadlineRule());
    }

    @Test
    void acceptsVehicleWhenBothDocumentsAreValid() {
        givenNewestFirst(expiring(INSPECTION, TODAY), expiring(INSURANCE, TODAY.plusDays(1)));

        assertThatCode(() -> requiredDocuments.requireValid(VEHICLE_ID, TODAY)).doesNotThrowAnyException();
    }

    @Test
    void rejectsVehicleWithExpiredDocument() {
        givenNewestFirst(expiring(INSPECTION, TODAY.minusDays(1)), expiring(INSURANCE, TODAY.plusDays(1)));

        assertThatThrownBy(() -> requiredDocuments.requireValid(VEHICLE_ID, TODAY))
                .isInstanceOf(ConflictException.class).hasMessageContaining(INSPECTION);
    }

    @Test
    void rejectsVehicleWithMissingDocument() {
        givenNewestFirst(expiring(INSPECTION, TODAY.plusDays(1)));

        assertThatThrownBy(() -> requiredDocuments.requireValid(VEHICLE_ID, TODAY))
                .isInstanceOf(ConflictException.class).hasMessageContaining(INSURANCE);
    }

    @Test
    void ignoresOldDocumentThatWasRenewed() {
        givenNewestFirst(expiring(INSPECTION, TODAY.plusYears(1)), expiring(INSPECTION, TODAY.minusDays(1)),
                expiring(INSURANCE, TODAY.plusDays(1)));

        assertThatCode(() -> requiredDocuments.requireValid(VEHICLE_ID, TODAY)).doesNotThrowAnyException();
    }

    private void givenNewestFirst(Document... newestFirst) {
        when(documents.findByVehicleIdOrderByIssuedOnDescIdDesc(VEHICLE_ID)).thenReturn(List.of(newestFirst));
    }

    private static Document expiring(String typeName, LocalDate expiresOn) {
        return new Document(new Vehicle("CB1234AB", "Skoda", "Octavia"),
                new DocumentType(typeName, DeadlineKind.DATE), null, "Issuer",
                expiresOn.minusYears(1), new Deadline(expiresOn, null), null);
    }
}
