package com.fleetkeeper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fleetkeeper.domain.Role;
import com.fleetkeeper.domain.User;
import com.fleetkeeper.repository.UserRepository;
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
class UserServiceTest {

    private static final Long CURRENT_USER_ID = 1L;
    private static final Long DRIVER_ID = 2L;
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    @Mock
    private UserRepository users;

    @Mock
    private AccessPolicy accessPolicy;

    @Mock
    private OpenAssignments openAssignments;

    private UserService userService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        userService = new UserService(users, openAssignments, accessPolicy, clock);
    }

    @Test
    void addsUserWithNormalizedEmail() {
        when(users.save(any(User.class))).then(AdditionalAnswers.returnsFirstArg());

        User added = userService.add(CURRENT_USER_ID, "Ivan Petrov", " Ivan@Example.com ", Role.DRIVER);

        assertThat(added.getEmail()).isEqualTo("ivan@example.com");
        assertThat(added.getRole()).isEqualTo(Role.DRIVER);
    }

    @Test
    void rejectsEmailThatIsAlreadyUsed() {
        when(users.existsByEmail("ivan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.add(CURRENT_USER_ID, "Ivan Petrov", "IVAN@example.com", Role.DRIVER))
                .isInstanceOf(ConflictException.class);
        verify(users, never()).save(any());
    }

    @Test
    void savesNothingWhenCurrentUserIsNotManager() {
        when(accessPolicy.requireManager(CURRENT_USER_ID)).thenThrow(new ForbiddenException("Only a manager"));

        assertThatThrownBy(() -> userService.add(CURRENT_USER_ID, "Ivan Petrov", "ivan@example.com", Role.DRIVER))
                .isInstanceOf(ForbiddenException.class);
        verify(users, never()).save(any());
    }

    @Test
    void deactivatesDriverAndClosesTheirAssignments() {
        User driver = new User("Ivan Petrov", "ivan@example.com", Role.DRIVER);
        when(users.findById(DRIVER_ID)).thenReturn(Optional.of(driver));

        userService.deactivate(CURRENT_USER_ID, DRIVER_ID);

        assertThat(driver.isActive()).isFalse();
        verify(openAssignments).closeForDriver(DRIVER_ID, TODAY);
    }

    @Test
    void managerCannotDeactivateThemselves() {
        assertThatThrownBy(() -> userService.deactivate(CURRENT_USER_ID, CURRENT_USER_ID))
                .isInstanceOf(ConflictException.class);
    }
}
