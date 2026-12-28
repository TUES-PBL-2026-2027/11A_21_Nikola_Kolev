package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.DeadlineKind;
import com.fleetkeeper.domain.DocumentType;
import com.fleetkeeper.repository.DocumentTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DocumentTypeServiceTest {

    private static final Long CURRENT_USER_ID = 1L;

    @Mock
    private DocumentTypeRepository documentTypes;

    @Mock
    private AccessPolicy accessPolicy;

    @InjectMocks
    private DocumentTypeService documentTypeService;

    @Test
    void addsDocumentType() {
        when(documentTypes.save(any(DocumentType.class))).then(AdditionalAnswers.returnsFirstArg());

        DocumentType added = documentTypeService.add(CURRENT_USER_ID, " Vignette ", DeadlineKind.DATE);

        assertThat(added.getName()).isEqualTo("Vignette");
        assertThat(added.getDeadlineKind()).isEqualTo(DeadlineKind.DATE);
    }

    @Test
    void rejectsNameThatIsAlreadyUsed() {
        when(documentTypes.existsByNameIgnoreCase("Vignette")).thenReturn(true);

        assertThatThrownBy(() -> documentTypeService.add(CURRENT_USER_ID, "Vignette", DeadlineKind.DATE))
                .isInstanceOf(ConflictException.class);
        verify(documentTypes, never()).save(any());
    }
}
