package com.fleetkeeper.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class UserTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    private final User user = new User("Ivan Petrov", "ivan@example.com", Role.DRIVER);

    @Test
    void isNotActiveAfterDeactivation() {
        user.deactivate(TODAY);

        assertThat(user.isActive()).isFalse();
    }

    @Test
    void cannotBeDeactivatedTwice() {
        user.deactivate(TODAY);

        assertThatThrownBy(() -> user.deactivate(TODAY.plusDays(1)))
                .isInstanceOf(IllegalStateException.class);
    }
}
