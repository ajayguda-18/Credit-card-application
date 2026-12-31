package com.hackathon.creditcard.rating.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoringRuleEngineTest {

    @ParameterizedTest(name = "salary={0}, cards={1} => score={2}, rule={3}")
    @CsvSource({
        "0.00, 0, 50, SALARY_LT_50K",
        "49999.99, 0, 50, SALARY_LT_50K",
        "49999.99, 1, 50, SALARY_LT_50K",
        "50000.00, 0, 150, SALARY_50K_TO_200K",
        "50000.00, 1, 150, SALARY_50K_TO_200K",
        "125000.00, 1, 150, SALARY_50K_TO_200K",
        "200000.00, 0, 150, SALARY_50K_TO_200K",
        "200000.00, 1, 150, SALARY_50K_TO_200K",
        "200000.01, 0, 500, SALARY_GT_200K",
        "200000.01, 1, 500, SALARY_GT_200K",
        "350000.00, 0, 500, SALARY_GT_200K"
    })
    @DisplayName("Evaluates salary boundary values accurately when existing cards < 2")
    void evaluatesSalaryBoundaries(String salary, int cards, int expectedScore, String expectedRule) {
        ScoringRuleEngine.RuleEvaluation result = ScoringRuleEngine.evaluateFallbackRules(new BigDecimal(salary), cards);
        assertEquals(expectedScore, result.score());
        assertEquals(expectedRule, result.appliedRuleCode());
        assertEquals(List.of(expectedRule), result.matchedRuleCodes());
    }

    @Test
    @DisplayName("Overlapping rule: 2 existing cards + salary > $200k prioritizes EXISTING_CARDS_GTE_2 (300)")
    void overlappingHighSalaryAndTwoCardsUsesCardRule() {
        ScoringRuleEngine.RuleEvaluation result = ScoringRuleEngine.evaluateFallbackRules(new BigDecimal("250000.00"), 2);
        assertEquals(300, result.score());
        assertEquals("EXISTING_CARDS_GTE_2", result.appliedRuleCode());
        assertEquals(List.of("EXISTING_CARDS_GTE_2", "SALARY_GT_200K"), result.matchedRuleCodes());
        assertTrue(result.explanation().contains("multiple rules matched"));
    }

    @Test
    @DisplayName("Overlapping rule: 3 existing cards + salary $50k-$200k prioritizes EXISTING_CARDS_GTE_2 (300)")
    void overlappingMidSalaryAndThreeCardsUsesCardRule() {
        ScoringRuleEngine.RuleEvaluation result = ScoringRuleEngine.evaluateFallbackRules(new BigDecimal("100000.00"), 3);
        assertEquals(300, result.score());
        assertEquals("EXISTING_CARDS_GTE_2", result.appliedRuleCode());
        assertEquals(List.of("EXISTING_CARDS_GTE_2", "SALARY_50K_TO_200K"), result.matchedRuleCodes());
    }

    @Test
    @DisplayName("Overlapping rule: 2 existing cards + salary < $50k prioritizes EXISTING_CARDS_GTE_2 (300)")
    void overlappingLowSalaryAndTwoCardsUsesCardRule() {
        ScoringRuleEngine.RuleEvaluation result = ScoringRuleEngine.evaluateFallbackRules(new BigDecimal("25000.00"), 2);
        assertEquals(300, result.score());
        assertEquals("EXISTING_CARDS_GTE_2", result.appliedRuleCode());
        assertEquals(List.of("EXISTING_CARDS_GTE_2", "SALARY_LT_50K"), result.matchedRuleCodes());
    }

    @Test
    @DisplayName("Rejects negative salary and negative card counts")
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
            () -> ScoringRuleEngine.evaluateFallbackRules(new BigDecimal("-1.00"), 0));
        assertThrows(IllegalArgumentException.class,
            () -> ScoringRuleEngine.evaluateFallbackRules(null, 0));
        assertThrows(IllegalArgumentException.class,
            () -> ScoringRuleEngine.evaluateFallbackRules(new BigDecimal("50000.00"), -1));
    }
}
