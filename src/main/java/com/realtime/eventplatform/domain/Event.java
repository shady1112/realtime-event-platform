package com.realtime.eventplatform.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

/**
 * A single business event ingested from an external system.
 *
 * <p>Multi-tenancy is enforced at the row level: every query is scoped by
 * {@code tenantId}, and the API layer never trusts a tenant id supplied by
 * the caller — it comes from the authenticated JWT instead.
 */
@Entity
@Table(
        name = "events",
        indexes = {
            @Index(name = "idx_events_tenant_created", columnList = "tenantId,createdAt"),
            @Index(name = "idx_events_tenant_status", columnList = "tenantId,status")
        })
public class Event {

    @Id
    private UUID id;

    /** Tenant that owns this event. Part of every query — never nullable. */
    @Column(nullable = false, length = 64)
    private String tenantId;

    /** Business event type, e.g. "order.created". */
    @Column(nullable = false, length = 128)
    private String type;

    /** Raw payload as JSON text; kept opaque so new event types need no schema change. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private EventStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /** Optimistic lock for concurrent status transitions. */
    @Version
    private Long version;

    protected Event() {
        // JPA
    }

    public Event(String tenantId, String type, String payload) {
        this.id = UUID.randomUUID();
        this.tenantId = tenantId;
        this.type = type;
        this.payload = payload;
        this.status = EventStatus.RECEIVED;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void transitionTo(EventStatus next) {
        this.status = next;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    public EventStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
