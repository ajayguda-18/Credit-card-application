package com.hackathon.creditcard.decision.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecisionRuleEngineTest {

    @Test
    @DisplayName("Score 500 maps to Platinum with $40,000 credit limit")
    void score500Platinum() {
        DecisionRuleEngine.DecisionOutcome outcome = DecisionRuleEngine.evaluate(500);
        assertEquals("PLATINUM", outcome.decisionCode());
        assertEquals("Platinum", outcome.decisionLabel());
        assertEquals(new BigDecimal("40000.00"), outcome.creditLimit());
        assertEquals("$40,000", outcome.formattedCreditLimit());
        assertTrue(outcome.cardEligible());
    }

    @Test
    @DisplayName("Score 300 maps to Gold with $20,000 credit limit")
    void score300Gold() {
        DecisionRuleEngine.DecisionOutcome outcome = DecisionRuleEngine.evaluate(300);
        assertEquals("GOLD", outcome.decisionCode());
        assertEquals("Gold", outcome.decisionLabel());
        assertEquals(new BigDecimal("20000.00"), outcome.creditLimit());
        assertEquals("$20,000", outcome.formattedCreditLimit());
        assertTrue(outcome.cardEligible());
    }

    @Test
    @DisplayName("Score 150 maps to Visa with $10,000 credit limit")
    void score150Visa() {
        DecisionRuleEngine.DecisionOutcome outcome = DecisionRuleEngine.evaluate(150);
        assertEquals("VISA", outcome.decisionCode());
        assertEquals("Visa", outcome.decisionLabel());
        assertEquals(new BigDecimal("10000.00"), outcome.creditLimit());
        assertEquals("$10,000", outcome.formattedCreditLimit());
        assertTrue(outcome.cardEligible());
    }

    @Test
    @DisplayName("Score 50 requests additional documents with N/A credit limit")
    void score50RequestDocuments() {
        DecisionRuleEngine.DecisionOutcome outcome = DecisionRuleEngine.evaluate(50);
        assertEquals("REQUEST_DOCUMENTS", outcome.decisionCode());
        assertEquals("Request additional documents", outcome.decisionLabel());
        assertNull(outcome.creditLimit());
        assertEquals("N/A", outcome.formattedCreditLimit());
        assertFalse(outcome.cardEligible());
    }

    @ParameterizedTest(name = "Unexpected score {0} routes consistently to MANUAL_REVIEW")
    @ValueSource(ints = {-10, 0, 49, 51, 100, 149, 151, 250, 299, 301, 499, 501, 720, 900})
    @DisplayName("Unexpected scores consistently produce MANUAL_REVIEW with N/A credit limit")
    void unexpectedScoresHandledConsistently(int score) {
        DecisionRuleEngine.DecisionOutcome outcome = DecisionRuleEngine.evaluate(score);
        assertEquals("MANUAL_REVIEW", outcome.decisionCode());
        assertEquals("Manual review required", outcome.decisionLabel());
        assertNull(outcome.creditLimit());
        assertEquals("N/A", outcome.formattedCreditLimit());
        assertFalse(outcome.cardEligible());
        assertTrue(outcome.reason().contains(String.valueOf(score)));
    }

    @Test
    @DisplayName("Null score throws IllegalArgumentException")
    void nullScoreThrows() {
        assertThrows(IllegalArgumentException.class, () -> DecisionRuleEngine.evaluate(null));
    }
}
