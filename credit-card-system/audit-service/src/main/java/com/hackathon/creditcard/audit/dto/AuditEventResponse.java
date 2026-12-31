package com.hackathon.creditcard.audit.dto;

import com.hackathon.creditcard.audit.entity.AuditEvent;

import java.time.Instant;

public record AuditEventResponse(
    Long id,
    String eventId,
    Long applicationId,
    String applicationNumber,
    Long customerId,
    String eventType,
    String serviceName,
    String summary,
    String detailsJson,
    String actor,
    Instant occurredAt
) {
    public static AuditEventResponse fromEntity(AuditEvent event) {
        return new AuditEventResponse(
            event.getId(),
            event.getEventId(),
            event.getApplicationId(),
            event.getApplicationNumber(),
            event.getCustomerId(),
            event.getEventType(),
            event.getServiceName(),
            event.getSummary(),
            event.getDetailsJson(),
            event.getActor(),
            event.getOccurredAt()
        );
    }
}
