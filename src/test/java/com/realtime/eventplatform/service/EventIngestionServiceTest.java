package com.realtime.eventplatform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.realtime.eventplatform.domain.Event;
import com.realtime.eventplatform.domain.EventStatus;
import com.realtime.eventplatform.repository.EventRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
class EventIngestionServiceTest {

    @Mock
    private EventRepository repository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    void ingestPersistsThenPublishesWithTenantAsKey() {
        EventIngestionService service = new EventIngestionService(
                repository, kafkaTemplate, new ObjectMapper(), new SimpleMeterRegistry(), "events.incoming");
        Event saved = new Event("tenant-a", "order.created", "{\"orderId\":42}");
        when(repository.save(any(Event.class))).thenReturn(saved);

        Event result = service.ingest("tenant-a", "order.created", "{\"orderId\":42}");

        assertThat(result.getStatus()).isEqualTo(EventStatus.RECEIVED);
        verify(repository).save(any(Event.class));
        // Tenant id as the Kafka key keeps one tenant's events ordered in a partition.
        verify(kafkaTemplate).send(eq("events.incoming"), eq("tenant-a"), any(String.class));
    }
}
