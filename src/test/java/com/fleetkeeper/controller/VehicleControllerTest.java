package com.fleetkeeper.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Vehicle;
import com.fleetkeeper.service.ConflictException;
import com.fleetkeeper.service.ForbiddenException;
import com.fleetkeeper.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@WebMvcTest(VehicleController.class)
class VehicleControllerTest {

    private static final String VALID_BODY = """
            {"registrationNumber": "CB1234AB", "make": "Skoda", "model": "Octavia"}
            """;

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private VehicleService vehicleService;

    @Test
    void returnsCreatedVehicle() {
        when(vehicleService.add(1L, "CB1234AB", "Skoda", "Octavia"))
                .thenReturn(new Vehicle("CB1234AB", "Skoda", "Octavia"));

        MvcTestResult response = postVehicle(VALID_BODY);

        assertThat(response).hasStatus(HttpStatus.CREATED);
        assertThat(response).bodyJson().extractingPath("$.registrationNumber").isEqualTo("CB1234AB");
    }

    @Test
    void answersBadRequestWhenMakeIsMissing() {
        MvcTestResult response = postVehicle("""
                {"registrationNumber": "CB1234AB", "model": "Octavia"}
                """);

        assertThat(response).hasStatus(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(vehicleService);
    }

    @Test
    void answersBadRequestWithoutCurrentUser() {
        assertThat(mvc.get().uri("/vehicles")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void answersForbiddenWhenServiceDeniesAccess() {
        when(vehicleService.add(1L, "CB1234AB", "Skoda", "Octavia"))
                .thenThrow(new ForbiddenException("Only a manager can do this"));

        assertThat(postVehicle(VALID_BODY)).hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void answersConflictForDuplicateVehicle() {
        when(vehicleService.add(1L, "CB1234AB", "Skoda", "Octavia"))
                .thenThrow(new ConflictException("Vehicle CB1234AB already exists"));

        assertThat(postVehicle(VALID_BODY)).hasStatus(HttpStatus.CONFLICT);
    }

    private MvcTestResult postVehicle(String body) {
        return mvc.post().uri("/vehicles")
                .header(CurrentUser.HEADER, 1)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }
}
