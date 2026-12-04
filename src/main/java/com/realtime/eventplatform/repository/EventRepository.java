package com.realtime.eventplatform.repository;

import com.realtime.eventplatform.domain.Event;
import com.realtime.eventplatform.domain.EventStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * All read methods are tenant-scoped. There is intentionally no unscoped
 * {@code findById} — a caller must always present a tenant id.
 */
public interface EventRepository extends JpaRepository<Event, UUID> {

    Optional<Event> findByIdAndTenantId(UUID id, String tenantId);

    Page<Event> findByTenantId(String tenantId, Pageable pageable);

    Page<Event> findByTenantIdAndStatus(String tenantId, EventStatus status, Pageable pageable);

    Page<Event> findByTenantIdAndType(String tenantId, String type, Pageable pageable);
}
