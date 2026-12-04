package com.realtime.eventplatform.domain;

/** Lifecycle of an ingested event. */
public enum EventStatus {
    /** Persisted, waiting to be published to Kafka. */
    RECEIVED,
    /** Consumed from Kafka, being processed. */
    PROCESSING,
    /** Successfully processed. */
    PROCESSED,
    /** Failed after retries; routed to the dead-letter topic. */
    DEAD_LETTERED
}
