package com.hackathon.creditcard.rating.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * Declarative hackathon credit scoring rule engine using Java functional predicates and Streams.
 *
 * <p><b>Assumed Rule Priority Order (when multiple rules match):</b></p>
 * <ol>
 *   <li>Existing bureau credit score (checked before fallback rules in {@link CreditRatingService})</li>
 *   <li>Existing credit cards &ge; 2 &rarr; Score 300 (highest fallback priority, matching spec order)</li>
 *   <li>Annual salary &gt; $200,000 &rarr; Score 500</li>
 *   <li>Annual salary $50,000&ndash;$200,000 (inclusive) &rarr; Score 150</li>
 *   <li>Annual salary &lt; $50,000 &rarr; Score 50</li>
 * </ol>
 */
public final class ScoringRuleEngine {

    public static final BigDecimal SALARY_LOW_THRESHOLD = new BigDecimal("50000.00");
    public static final BigDecimal SALARY_HIGH_THRESHOLD = new BigDecimal("200000.00");
    public static final int EXISTING_CARDS_RULE_THRESHOLD = 2;

    public static final String PRIORITY_POLICY =
        "Priority: (1) Existing bureau score -> (2) Existing credit cards >= 2 (300) " +
        "-> (3) Annual salary > $200,000 (500) -> (4) Annual salary $50,000-$200,000 inclusive (150) " +
        "-> (5) Annual salary < $50,000 (50).";

    public record ScoringRule(
        int priority,
        String code,
        int score,
        String description,
        BiPredicate<BigDecimal, Integer> predicate
    ) {
    }

    public record RuleEvaluation(
        int score,
        String appliedRuleCode,
        List<String> matchedRuleCodes,
        String explanation
    ) {
    }

    private static final List<ScoringRule> FALLBACK_RULES = List.of(
        new ScoringRule(
            1,
            "EXISTING_CARDS_GTE_2",
            300,
            "Applicant holds 2 or more existing credit cards",
            (salary, existingCards) -> existingCards >= EXISTING_CARDS_RULE_THRESHOLD
        ),
        new ScoringRule(
            2,
            "SALARY_GT_200K",
            500,
            "Annual salary is strictly greater than $200,000",
            (salary, existingCards) -> salary.compareTo(SALARY_HIGH_THRESHOLD) > 0
        ),
        new ScoringRule(
            3,
            "SALARY_50K_TO_200K",
            150,
            "Annual salary is between $50,000 and $200,000 inclusive",
            (salary, existingCards) -> salary.compareTo(SALARY_LOW_THRESHOLD) >= 0
                && salary.compareTo(SALARY_HIGH_THRESHOLD) <= 0
        ),
        new ScoringRule(
            4,
            "SALARY_LT_50K",
            50,
            "Annual salary is below $50,000",
            (salary, existingCards) -> salary.compareTo(SALARY_LOW_THRESHOLD) < 0
        )
    );

    private ScoringRuleEngine() {
    }

    public static RuleEvaluation evaluateFallbackRules(BigDecimal annualSalary, int existingCreditCardCount) {
        if (annualSalary == null || annualSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Annual salary must be non-negative");
        }
        if (existingCreditCardCount < 0) {
            throw new IllegalArgumentException("Existing credit card count must be non-negative");
        }

        List<ScoringRule> matched = FALLBACK_RULES.stream()
            .filter(rule -> rule.predicate().test(annualSalary, existingCreditCardCount))
            .sorted(Comparator.comparingInt(ScoringRule::priority))
            .toList();

        ScoringRule winner = matched.stream()
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No scoring rule matched input parameters"));

        List<String> matchedCodes = matched.stream()
            .map(ScoringRule::code)
            .toList();

        String explanation = matched.size() > 1
            ? String.format(
                "Applied rule %s (priority %d, score %d) because multiple rules matched: %s.",
                winner.code(), winner.priority(), winner.score(), String.join(", ", matchedCodes)
            )
            : String.format(
                "Applied rule %s (score %d): %s.",
                winner.code(), winner.score(), winner.description()
            );

        return new RuleEvaluation(winner.score(), winner.code(), matchedCodes, explanation);
    }

    public static List<ScoringRule> getFallbackRules() {
        return FALLBACK_RULES;
    }
}
