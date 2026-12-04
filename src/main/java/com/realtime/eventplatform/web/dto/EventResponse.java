package com.realtime.eventplatform.web.dto;

import com.realtime.eventplatform.domain.Event;
import com.realtime.eventplatform.domain.EventStatus;
import java.time.Instant;
import java.util.UUID;

public record EventResponse(
        UUID id, String tenantId, String type, EventStatus status, Instant createdAt, Instant updatedAt) {

    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTenantId(),
                event.getType(),
                event.getStatus(),
                event.getCreatedAt(),
                event.getUpdatedAt());
    }
}
