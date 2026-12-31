package com.hackathon.creditcard.audit.service;

import com.hackathon.creditcard.audit.dto.AuditEventRequest;
import com.hackathon.creditcard.audit.dto.AuditEventResponse;
import com.hackathon.creditcard.audit.entity.AuditEvent;
import com.hackathon.creditcard.audit.repository.AuditEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuditService {

    private final AuditEventRepository auditEventRepository;

    public AuditService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Transactional
    public AuditEventResponse recordEvent(AuditEventRequest request) {
        AuditEvent event = new AuditEvent();
        event.setApplicationId(request.applicationId());
        event.setApplicationNumber(request.applicationNumber());
        event.setCustomerId(request.customerId());
        event.setEventType(request.eventType().trim().toUpperCase());
        event.setServiceName(request.serviceName().trim());
        event.setSummary(request.summary().trim());
        event.setDetailsJson(request.detailsJson());
        event.setActor(request.actor() != null && !request.actor().isBlank() ? request.actor().trim() : "SYSTEM");
        return AuditEventResponse.fromEntity(auditEventRepository.save(event));
    }

    @Transactional(readOnly = true)
    public List<AuditEventResponse> getEventsForApplication(Long applicationId) {
        return auditEventRepository.findByApplicationIdOrderByOccurredAtAsc(applicationId).stream()
            .map(AuditEventResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditEventResponse> getAllEvents(String eventType) {
        List<AuditEvent> events = (eventType != null && !eventType.isBlank())
            ? auditEventRepository.findByEventTypeIgnoreCaseOrderByOccurredAtDesc(eventType.trim())
            : auditEventRepository.findAllByOrderByOccurredAtDesc();

        return events.stream()
            .map(AuditEventResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getEventSummaryCounts() {
        return auditEventRepository.findAll().stream()
            .collect(Collectors.groupingBy(AuditEvent::getEventType, Collectors.counting()));
    }
}
