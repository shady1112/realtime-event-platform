package com.realtime.eventplatform.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.realtime.eventplatform.domain.Event;
import com.realtime.eventplatform.repository.EventRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ingests an external event: persist first (the database is the source of
 * truth), then publish to Kafka with the tenant id as the partition key so
 * all events of one tenant stay ordered within a partition.
 */
@Service
public class EventIngestionService {

    private static final Logger log = LoggerFactory.getLogger(EventIngestionService.class);

    private final EventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;
    private final Counter ingestedCounter;

    public EventIngestionService(
            EventRepository repository,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry,
            @Value("${app.kafka.topic}") String topic) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
        this.ingestedCounter = meterRegistry.counter("events.ingested");
    }

    @Transactional
    public Event ingest(String tenantId, String type, String payload) {
        Event event = new Event(tenantId, type, payload);
        Event saved = repository.save(event);
        kafkaTemplate.send(topic, tenantId, toEnvelope(saved));
        ingestedCounter.increment();
        log.info("ingested event id={} tenant={} type={}", saved.getId(), tenantId, type);
        return saved;
    }

    private String toEnvelope(Event event) {
        try {
            return objectMapper.writeValueAsString(
                    Map.of(
                            "id", event.getId().toString(),
                            "tenantId", event.getTenantId(),
                            "type", event.getType(),
                            "payload", event.getPayload()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("failed to serialise event " + event.getId(), e);
        }
    }
}
