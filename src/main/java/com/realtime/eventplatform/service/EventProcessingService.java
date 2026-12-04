package com.realtime.eventplatform.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.realtime.eventplatform.domain.Event;
import com.realtime.eventplatform.domain.EventStatus;
import com.realtime.eventplatform.repository.EventRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consumes events and applies the (currently minimal) business processing.
 * Retries and dead-letter routing are configured in {@link KafkaConfig};
 * this listener only has to do the work and acknowledge, or throw so the
 * error handler can retry.
 */
@Service
public class EventProcessingService {

    private static final Logger log = LoggerFactory.getLogger(EventProcessingService.class);

    private final EventRepository repository;
    private final ObjectMapper objectMapper;
    private final Counter processedCounter;
    private final Counter failedCounter;

    public EventProcessingService(EventRepository repository, ObjectMapper objectMapper, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.processedCounter = meterRegistry.counter("events.processed");
        this.failedCounter = meterRegistry.counter("events.failed");
    }

    @KafkaListener(topics = "${app.kafka.topic}")
    @Transactional
    public void process(String message, Acknowledgment acknowledgment) {
        try {
            JsonNode envelope = objectMapper.readTree(message);
            UUID id = UUID.fromString(envelope.get("id").asText());
            String tenantId = envelope.get("tenantId").asText();

            Event event = repository
                    .findByIdAndTenantId(id, tenantId)
                    .orElseThrow(() -> new IllegalStateException("event not found: " + id));
            event.transitionTo(EventStatus.PROCESSING);
            // TODO (day 3): real business rules per event type go here.
            event.transitionTo(EventStatus.PROCESSED);
            repository.save(event);
            processedCounter.increment();
            log.info("processed event id={} tenant={}", id, tenantId);
            acknowledgment.acknowledge();
        } catch (Exception e) {
            failedCounter.increment();
            log.warn("processing failed, will retry via error handler: {}", e.getMessage());
            throw new IllegalStateException("event processing failed", e);
        }
    }
}
