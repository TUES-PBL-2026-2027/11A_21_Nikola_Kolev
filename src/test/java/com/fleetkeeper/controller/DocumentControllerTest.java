package com.fleetkeeper.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.fleetkeeper.service.DocumentService;
import com.fleetkeeper.service.InvalidInputException;
import com.fleetkeeper.service.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private DocumentService documentService;

    @Test
    void answersNotFoundForUnknownVehicle() {
        when(documentService.add(eq(1L), eq(99L), any())).thenThrow(new NotFoundException("No such vehicle"));

        assertThat(postDocument()).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void answersBadRequestWhenDeadlineDoesNotMatchType() {
        when(documentService.add(eq(1L), eq(99L), any())).thenThrow(new InvalidInputException("Wrong deadline"));

        assertThat(postDocument()).hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MvcTestResult postDocument() {
        return mvc.post().uri("/vehicles/99/documents")
                .header(CurrentUser.HEADER, 1)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"documentTypeId": 1, "issuer": "DZI", "issuedOn": "2027-01-15", "expiresOn": "2028-01-14"}
                        """)
                .exchange();
    }
}
