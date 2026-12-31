package com.hackathon.creditcard.rating.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CreditRatingResponse(
    Long ratingRecordId,
    Long applicationId,
    Long customerId,
    int score,
    String scoreSource,
    String appliedRule,
    List<String> matchedRules,
    String explanation,
    String rulePriorityPolicy,
    BigDecimal annualSalary,
    int existingCreditCardCount,
    Instant evaluatedAt
) {
}
