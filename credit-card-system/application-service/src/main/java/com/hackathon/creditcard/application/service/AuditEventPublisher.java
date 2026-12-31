package com.hackathon.creditcard.application.service;

import com.hackathon.creditcard.application.dto.DownstreamDtos.AuditEventPayload;

/**
 * Abstraction for publishing business audit events.
 * Defaults to HTTP REST delivery to {@code audit-service}.
 * Can be swapped for a Kafka producer implementation without changing core orchestration logic.
 */
public interface AuditEventPublisher {

    void publish(AuditEventPayload event);
}
