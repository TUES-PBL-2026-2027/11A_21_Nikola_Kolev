package com.fleetkeeper.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.fleetkeeper.domain.User;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository users;

    @Test
    void newDatabaseContainsOnlyOneActiveManager() {
        List<User> all = users.findAll();

        assertThat(all).hasSize(1);
        assertThat(all.getFirst().isManager()).isTrue();
        assertThat(all.getFirst().isActive()).isTrue();
    }
}
