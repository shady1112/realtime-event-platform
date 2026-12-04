package com.realtime.eventplatform.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.realtime.eventplatform.domain.Event;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Repository test against a real PostgreSQL (Testcontainers). The schema is
 * created by Flyway in tests as well — see {@code application-test.yml}.
 */
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EventRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private EventRepository repository;

    @Test
    void findByIdAndTenantIdNeverLeaksAcrossTenants() {
        Event saved = repository.save(new Event("tenant-a", "order.created", "{}"));

        assertThat(repository.findByIdAndTenantId(saved.getId(), "tenant-a")).isPresent();
        assertThat(repository.findByIdAndTenantId(saved.getId(), "tenant-b")).isEmpty();
    }
}
