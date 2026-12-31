package com.hackathon.creditcard.rating.service;

import com.hackathon.creditcard.rating.dto.CreditRatingRequest;
import com.hackathon.creditcard.rating.dto.CreditRatingResponse;
import com.hackathon.creditcard.rating.entity.CreditRatingRecord;
import com.hackathon.creditcard.rating.entity.ExistingCreditScore;
import com.hackathon.creditcard.rating.repository.CreditRatingRecordRepository;
import com.hackathon.creditcard.rating.repository.ExistingCreditScoreRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreditRatingServiceTest {

    private CreditRatingService createServiceWithExisting(Optional<ExistingCreditScore> existingScore) {
        ExistingCreditScoreRepository existingRepo = (ExistingCreditScoreRepository) Proxy.newProxyInstance(
            ExistingCreditScoreRepository.class.getClassLoader(),
            new Class<?>[] { ExistingCreditScoreRepository.class },
            (proxy, method, args) -> {
                if ("findByIdentityDocumentTypeIgnoreCaseAndIdentityDocumentNumberIgnoreCase".equals(method.getName())) {
                    return existingScore;
                }
                throw new UnsupportedOperationException("Unexpected call: " + method.getName());
            }
        );

        CreditRatingRecordRepository recordRepo = (CreditRatingRecordRepository) Proxy.newProxyInstance(
            CreditRatingRecordRepository.class.getClassLoader(),
            new Class<?>[] { CreditRatingRecordRepository.class },
            (proxy, method, args) -> {
                if ("save".equals(method.getName())) {
                    return (CreditRatingRecord) args[0];
                }
                throw new UnsupportedOperationException("Unexpected call: " + method.getName());
            }
        );

        return new CreditRatingService(existingRepo, recordRepo);
    }

    @Test
    @DisplayName("Existing bureau score takes priority over hackathon fallback rules")
    void existingScoreOverridesFallbackRules() {
        ExistingCreditScore existing = new ExistingCreditScore(
            "PASSPORT", "DEMO-PASS-5001", 500, "DEMO_CREDIT_BUREAU", LocalDate.of(2026, 10, 15), "Prime"
        );
        CreditRatingService service = createServiceWithExisting(Optional.of(existing));

        CreditRatingRequest request = new CreditRatingRequest(
            1L, 1L, "passport", "demo-pass-5001", new BigDecimal("30000.00"), 3
        );
        CreditRatingResponse response = service.calculateRating(request);

        assertEquals(500, response.score());
        assertEquals("EXISTING_SCORE", response.scoreSource());
        assertEquals("EXISTING_BUREAU_SCORE", response.appliedRule());
    }

    @Test
    @DisplayName("Uses hackathon fallback rules when no existing bureau score is available")
    void fallsBackToHackathonRulesWhenNoExistingScore() {
        CreditRatingService service = createServiceWithExisting(Optional.empty());

        CreditRatingRequest request = new CreditRatingRequest(
            2L, 2L, "NATIONAL_ID", "NEW-DOC-1001", new BigDecimal("250000.00"), 2
        );
        CreditRatingResponse response = service.calculateRating(request);

        assertEquals(300, response.score());
        assertEquals("HACKATHON_RULES", response.scoreSource());
        assertEquals("EXISTING_CARDS_GTE_2", response.appliedRule());
    }

    @Test
    @DisplayName("Unexpected existing bureau score is returned unchanged for decision-service MANUAL_REVIEW handling")
    void unexpectedExistingScoreIsPreserved() {
        ExistingCreditScore existing = new ExistingCreditScore(
            "NATIONAL_ID", "DEMO-NID-9999", 720, "DEMO_CREDIT_BUREAU", LocalDate.of(2026, 11, 10), "Unexpected"
        );
        CreditRatingService service = createServiceWithExisting(Optional.of(existing));

        CreditRatingRequest request = new CreditRatingRequest(
            3L, 3L, "NATIONAL_ID", "DEMO-NID-9999", new BigDecimal("140000.00"), 1
        );
        CreditRatingResponse response = service.calculateRating(request);

        assertEquals(720, response.score());
        assertEquals("EXISTING_SCORE", response.scoreSource());
    }
}
