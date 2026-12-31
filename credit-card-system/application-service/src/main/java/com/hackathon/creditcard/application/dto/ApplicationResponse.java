package com.hackathon.creditcard.application.dto;

import com.hackathon.creditcard.application.entity.ApplicationStatus;
import com.hackathon.creditcard.application.entity.CardWorkflowStage;
import com.hackathon.creditcard.application.entity.CreditCardApplication;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public record ApplicationResponse(
    Long id,
    String applicationNumber,
    Long customerId,
    String customerName,
    String customerEmail,
    String employmentStatus,
    String employerName,
    BigDecimal annualSalary,
    Integer existingCreditCardCount,
    String identityDocumentType,
    String identityDocumentNumber,
    ApplicationStatus status,
    Integer creditScore,
    String scoreSource,
    String appliedRule,
    List<String> matchedRules,
    String scoreExplanation,
    String decisionCode,
    String decisionLabel,
    BigDecimal creditLimit,
    String formattedCreditLimit,
    String decisionReason,
    String demoCardReference,
    CardWorkflowStage cardWorkflowStage,
    boolean demoPinChanged,
    String workflowDisclaimer,
    Instant cardIssuedAt,
    Instant cardDispatchedAt,
    Instant cardActivatedAt,
    Instant pinChangedAt,
    Instant createdAt,
    Instant updatedAt
) {
    private static final String DISCLAIMER =
        "Prototype Demo Only: Fictional, nonfunctional card references are used. " +
        "Real PAN/CVV generation and PIN handling are delegated to an approved banking system.";

    public static ApplicationResponse fromEntity(CreditCardApplication app) {
        List<String> matched = (app.getMatchedRules() == null || app.getMatchedRules().isBlank())
            ? List.of()
            : Arrays.stream(app.getMatchedRules().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        String formattedLimit = app.getCreditLimit() == null
            ? "N/A"
            : NumberFormat.getCurrencyInstance(Locale.US).format(app.getCreditLimit()).replace(".00", "");

        return new ApplicationResponse(
            app.getId(),
            app.getApplicationNumber(),
            app.getCustomerId(),
            app.getCustomerName(),
            app.getCustomerEmail(),
            app.getEmploymentStatus(),
            app.getEmployerName(),
            app.getAnnualSalary(),
            app.getExistingCreditCardCount(),
            app.getIdentityDocumentType(),
            app.getIdentityDocumentNumber(),
            app.getStatus(),
            app.getCreditScore(),
            app.getScoreSource(),
            app.getAppliedRule(),
            matched,
            app.getScoreExplanation(),
            app.getDecisionCode(),
            app.getDecisionLabel(),
            app.getCreditLimit(),
            formattedLimit,
            app.getDecisionReason(),
            app.getDemoCardReference(),
            app.getCardWorkflowStage(),
            app.isDemoPinChanged(),
            DISCLAIMER,
            app.getCardIssuedAt(),
            app.getCardDispatchedAt(),
            app.getCardActivatedAt(),
            app.getPinChangedAt(),
            app.getCreatedAt(),
            app.getUpdatedAt()
        );
    }
}
