package com.hackathon.creditcard.decision.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record DecisionResponse(
    Long decisionRecordId,
    Long applicationId,
    Long customerId,
    int creditScore,
    String decisionCode,
    String decisionLabel,
    BigDecimal creditLimit,
    String formattedCreditLimit,
    boolean cardEligible,
    String reason,
    Instant decidedAt
) {
}
