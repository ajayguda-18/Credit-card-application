package com.hackathon.creditcard.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateDecisionRequest(
    @NotBlank(message = "Decision code is required")
    String decisionCode,

    BigDecimal creditLimit,

    @NotBlank(message = "Reason for decision change is required")
    @Size(max = 400, message = "Reason must not exceed 400 characters")
    String reason,

    @Size(max = 80, message = "Reviewer name must not exceed 80 characters")
    String reviewer
) {
}
