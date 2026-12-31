package com.hackathon.creditcard.audit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_events")
public class AuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 40)
    private String eventId;

    @Column(name = "application_id")
    private Long applicationId;

    @Column(name = "application_number", length = 40)
    private String applicationNumber;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "event_type", nullable = false, length = 60)
    private String eventType;

    @Column(name = "service_name", nullable = false, length = 60)
    private String serviceName;

    @Column(name = "summary", nullable = false, length = 300)
    private String summary;

    @Column(name = "details_json", columnDefinition = "TEXT")
    private String detailsJson;

    @Column(name = "actor", nullable = false, length = 80)
    private String actor = "SYSTEM";

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @PrePersist
    void onCreate() {
        if (this.eventId == null || this.eventId.isBlank()) {
            this.eventId = "EVT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (this.actor == null || this.actor.isBlank()) {
            this.actor = "SYSTEM";
        }
        this.occurredAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public String getApplicationNumber() { return applicationNumber; }
    public void setApplicationNumber(String applicationNumber) { this.applicationNumber = applicationNumber; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getDetailsJson() { return detailsJson; }
    public void setDetailsJson(String detailsJson) { this.detailsJson = detailsJson; }
    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }
    public Instant getOccurredAt() { return occurredAt; }
}
