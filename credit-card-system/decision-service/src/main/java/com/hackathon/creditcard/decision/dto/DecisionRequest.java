package com.hackathon.creditcard.decision.dto;

import jakarta.validation.constraints.NotNull;

public record DecisionRequest(
    Long applicationId,
    Long customerId,

    @NotNull(message = "Credit score is required")
    Integer creditScore
) {
}
