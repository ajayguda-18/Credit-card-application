package com.hackathon.creditcard.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Lightweight DTO contracts for inter-service REST calls. */
public final class DownstreamDtos {

    private DownstreamDtos() {
    }

    public record CustomerUpsertResponse(
        Long id,
        String fullName,
        String email,
        String employmentStatus,
        String employerName,
        BigDecimal annualSalary,
        Integer existingCreditCardCount,
        String identityDocumentType,
        String identityDocumentNumber
    ) {
    }

    public record CreditRatingEvalRequest(
        Long applicationId,
        Long customerId,
        String identityDocumentType,
        String identityDocumentNumber,
        BigDecimal annualSalary,
        Integer existingCreditCardCount
    ) {
    }

    public record CreditRatingEvalResponse(
        Long ratingRecordId,
        int score,
        String scoreSource,
        String appliedRule,
        List<String> matchedRules,
        String explanation,
        String rulePriorityPolicy
    ) {
    }

    public record DecisionEvalRequest(
        Long applicationId,
        Long customerId,
        Integer creditScore
    ) {
    }

    public record DecisionEvalResponse(
        Long decisionRecordId,
        int creditScore,
        String decisionCode,
        String decisionLabel,
        BigDecimal creditLimit,
        String formattedCreditLimit,
        boolean cardEligible,
        String reason
    ) {
    }

    public record AuditEventPayload(
        Long applicationId,
        String applicationNumber,
        Long customerId,
        String eventType,
        String serviceName,
        String summary,
        String detailsJson,
        String actor
    ) {
    }

    public record AuditEventView(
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
    }
}
