package com.realtime.eventplatform.web;

import com.realtime.eventplatform.domain.Event;
import com.realtime.eventplatform.domain.EventStatus;
import com.realtime.eventplatform.repository.EventRepository;
import com.realtime.eventplatform.service.EventIngestionService;
import com.realtime.eventplatform.web.dto.EventRequest;
import com.realtime.eventplatform.web.dto.EventResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Event API. The tenant id is always taken from the authenticated principal
 * (the JWT subject), never from a request parameter — that is what makes
 * the multi-tenant isolation hold.
 */
@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventIngestionService ingestionService;
    private final EventRepository repository;

    public EventController(EventIngestionService ingestionService, EventRepository repository) {
        this.ingestionService = ingestionService;
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public EventResponse ingest(@Valid @RequestBody EventRequest request, Authentication authentication) {
        Event saved = ingestionService.ingest(authentication.getName(), request.type(), request.payload());
        return EventResponse.from(saved);
    }

    @GetMapping("/{id}")
    public EventResponse getById(@PathVariable UUID id, Authentication authentication) {
        Event event = repository
                .findByIdAndTenantId(id, authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "event not found"));
        return EventResponse.from(event);
    }

    @GetMapping
    public Page<EventResponse> list(
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) String type,
            Pageable pageable,
            Authentication authentication) {
        String tenantId = authentication.getName();
        Page<Event> page;
        if (status != null) {
            page = repository.findByTenantIdAndStatus(tenantId, status, pageable);
        } else if (type != null) {
            page = repository.findByTenantIdAndType(tenantId, type, pageable);
        } else {
            page = repository.findByTenantId(tenantId, pageable);
        }
        return page.map(EventResponse::from);
    }
}
