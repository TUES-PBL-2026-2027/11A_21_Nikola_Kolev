package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.repository.UserRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccessPolicyTest {

    private static final Long USER_ID = 7L;

    @Mock
    private UserRepository users;

    @InjectMocks
    private AccessPolicy accessPolicy;

    @Test
    void letsActiveManagerThrough() {
        User manager = new User("Maria Ivanova", "maria@example.com", Role.MANAGER);
        when(users.findById(USER_ID)).thenReturn(Optional.of(manager));

        assertThat(accessPolicy.requireManager(USER_ID)).isSameAs(manager);
    }

    @Test
    void stopsDriverFromActingAsManager() {
        User driver = new User("Ivan Petrov", "ivan@example.com", Role.DRIVER);
        when(users.findById(USER_ID)).thenReturn(Optional.of(driver));

        assertThatThrownBy(() -> accessPolicy.requireManager(USER_ID))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void stopsDeactivatedManager() {
        User manager = new User("Maria Ivanova", "maria@example.com", Role.MANAGER);
        manager.deactivate(LocalDate.of(2027, 1, 15));
        when(users.findById(USER_ID)).thenReturn(Optional.of(manager));

        assertThatThrownBy(() -> accessPolicy.requireManager(USER_ID))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void stopsUnknownUser() {
        when(users.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accessPolicy.requireActiveUser(USER_ID))
                .isInstanceOf(ForbiddenException.class);
    }
}
