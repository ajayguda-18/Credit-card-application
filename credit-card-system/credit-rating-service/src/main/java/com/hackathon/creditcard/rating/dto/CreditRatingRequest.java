package com.hackathon.creditcard.rating.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record CreditRatingRequest(
    Long applicationId,
    Long customerId,

    @NotBlank(message = "Identity document type is required")
    String identityDocumentType,

    @NotBlank(message = "Identity document number is required")
    @Pattern(regexp = "^[A-Za-z0-9\\-]{4,64}$", message = "Identity document number format is invalid")
    String identityDocumentNumber,

    @NotNull(message = "Annual salary is required")
    @DecimalMin(value = "0.00", message = "Annual salary cannot be negative")
    BigDecimal annualSalary,

    @NotNull(message = "Existing credit card count is required")
    @Min(value = 0, message = "Existing credit card count cannot be negative")
    Integer existingCreditCardCount
) {
}
