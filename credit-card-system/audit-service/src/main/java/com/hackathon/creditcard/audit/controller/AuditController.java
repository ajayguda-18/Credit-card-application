package com.hackathon.creditcard.audit.controller;

import com.hackathon.creditcard.audit.dto.AuditEventRequest;
import com.hackathon.creditcard.audit.dto.AuditEventResponse;
import com.hackathon.creditcard.audit.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audits")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @PostMapping("/events")
    public ResponseEntity<AuditEventResponse> recordEvent(@Valid @RequestBody AuditEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auditService.recordEvent(request));
    }

    @GetMapping("/events")
    public ResponseEntity<List<AuditEventResponse>> getAllEvents(
        @RequestParam(name = "eventType", required = false) String eventType
    ) {
        return ResponseEntity.ok(auditService.getAllEvents(eventType));
    }

    @GetMapping("/applications/{applicationId}")
    public ResponseEntity<List<AuditEventResponse>> getEventsForApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(auditService.getEventsForApplication(applicationId));
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> getSummary() {
        return ResponseEntity.ok(auditService.getEventSummaryCounts());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "audit-service", "status", "UP"));
    }
}
