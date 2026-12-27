package com.fleetkeeper.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private UserService userService;

    @Test
    void returnsCreatedUser() {
        when(userService.add(1L, "Ivan Petrov", "ivan@example.com", Role.DRIVER))
                .thenReturn(new User("Ivan Petrov", "ivan@example.com", Role.DRIVER));

        MvcTestResult response = postUser("""
                {"fullName": "Ivan Petrov", "email": "ivan@example.com", "role": "DRIVER"}
                """);

        assertThat(response).hasStatus(HttpStatus.CREATED);
        assertThat(response).bodyJson().extractingPath("$.active").isEqualTo(true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"fullName\": \"Ivan\", \"email\": \"not-an-email\", \"role\": \"DRIVER\"}",
        "{\"fullName\": \"Ivan\", \"email\": \"ivan@example.com\", \"role\": \"ADMIN\"}",
        "{\"fullName\": \" \", \"email\": \"ivan@example.com\", \"role\": \"DRIVER\"}"
    })
    void answersBadRequestForInvalidUser(String body) {
        assertThat(postUser(body)).hasStatus(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(userService);
    }

    private MvcTestResult postUser(String body) {
        return mvc.post().uri("/users")
                .header(CurrentUser.HEADER, 1)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }
}
