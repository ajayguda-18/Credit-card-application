package com.hackathon.creditcard.decision.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * Maps credit scores to hackathon card decisions and credit limits.
 * Any unexpected score not in {500, 300, 150, 50} is handled consistently
 * by returning {@code MANUAL_REVIEW} with no automatic credit limit.
 */
public final class DecisionRuleEngine {

    public record DecisionOutcome(
        String decisionCode,
        String decisionLabel,
        BigDecimal creditLimit,
        String formattedCreditLimit,
        boolean cardEligible,
        String reason
    ) {
    }

    private static final Map<Integer, DecisionOutcome> DECISION_MATRIX = Map.of(
        500, new DecisionOutcome(
            "PLATINUM",
            "Platinum",
            new BigDecimal("40000.00"),
            "$40,000",
            true,
            "Credit score 500 qualifies for automatic Platinum card approval with a $40,000 credit limit."
        ),
        300, new DecisionOutcome(
            "GOLD",
            "Gold",
            new BigDecimal("20000.00"),
            "$20,000",
            true,
            "Credit score 300 qualifies for automatic Gold card approval with a $20,000 credit limit."
        ),
        150, new DecisionOutcome(
            "VISA",
            "Visa",
            new BigDecimal("10000.00"),
            "$10,000",
            true,
            "Credit score 150 qualifies for automatic Visa card approval with a $10,000 credit limit."
        ),
        50, new DecisionOutcome(
            "REQUEST_DOCUMENTS",
            "Request additional documents",
            null,
            "N/A",
            false,
            "Credit score 50 requires additional income and identity verification documents before approval."
        )
    );

    private DecisionRuleEngine() {
    }

    public static DecisionOutcome evaluate(Integer creditScore) {
        if (creditScore == null) {
            throw new IllegalArgumentException("Credit score must not be null");
        }

        return Optional.ofNullable(DECISION_MATRIX.get(creditScore))
            .orElseGet(() -> new DecisionOutcome(
                "MANUAL_REVIEW",
                "Manual review required",
                null,
                "N/A",
                false,
                String.format(
                    "Unexpected credit score %d does not match automated hackathon tiers (500, 300, 150, 50). Routed to manual underwriting review.",
                    creditScore
                )
            ));
    }

    public static Map<Integer, DecisionOutcome> getDecisionMatrix() {
        return DECISION_MATRIX;
    }
}
