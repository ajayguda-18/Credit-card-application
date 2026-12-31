package com.hackathon.creditcard.application.service;

import com.hackathon.creditcard.application.dto.DownstreamDtos.AuditEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class HttpAuditEventPublisher implements AuditEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(HttpAuditEventPublisher.class);

    private final RestClient restClient;
    private final String auditBaseUrl;

    public HttpAuditEventPublisher(
        @Value("${services.audit-url:http://localhost:8084}") String auditBaseUrl
    ) {
        this.restClient = RestClient.create();
        this.auditBaseUrl = auditBaseUrl;
    }

    @Override
    public void publish(AuditEventPayload event) {
        try {
            restClient.post()
                .uri(auditBaseUrl + "/api/audits/events")
                .contentType(MediaType.APPLICATION_JSON)
                .body(event)
                .retrieve()
                .toBodilessEntity();
        } catch (Exception ex) {
            // Keep application orchestration resilient if the audit endpoint experiences a transient issue.
            log.warn("Failed to publish audit event {} for application {}: {}",
                event.eventType(), event.applicationNumber(), ex.getMessage());
        }
    }
}
