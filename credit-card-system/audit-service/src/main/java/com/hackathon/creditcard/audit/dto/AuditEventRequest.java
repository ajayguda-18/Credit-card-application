package com.hackathon.creditcard.audit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuditEventRequest(
    Long applicationId,
    String applicationNumber,
    Long customerId,

    @NotBlank(message = "Event type is required")
    @Size(max = 60, message = "Event type must not exceed 60 characters")
    String eventType,

    @NotBlank(message = "Service name is required")
    @Size(max = 60, message = "Service name must not exceed 60 characters")
    String serviceName,

    @NotBlank(message = "Event summary is required")
    @Size(max = 300, message = "Summary must not exceed 300 characters")
    String summary,

    String detailsJson,

    @Size(max = 80, message = "Actor must not exceed 80 characters")
    String actor
) {
}
