package com.hackathon.creditcard.rating.controller;

import com.hackathon.creditcard.rating.dto.CreditRatingRequest;
import com.hackathon.creditcard.rating.dto.CreditRatingResponse;
import com.hackathon.creditcard.rating.entity.CreditRatingRecord;
import com.hackathon.creditcard.rating.entity.ExistingCreditScore;
import com.hackathon.creditcard.rating.service.CreditRatingService;
import com.hackathon.creditcard.rating.service.ScoringRuleEngine;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/credit-ratings")
public class CreditRatingController {

    private final CreditRatingService creditRatingService;

    public CreditRatingController(CreditRatingService creditRatingService) {
        this.creditRatingService = creditRatingService;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<CreditRatingResponse> evaluate(@Valid @RequestBody CreditRatingRequest request) {
        return ResponseEntity.ok(creditRatingService.calculateRating(request));
    }

    @GetMapping("/existing-scores")
    public ResponseEntity<List<ExistingCreditScore>> getExistingScores() {
        return ResponseEntity.ok(creditRatingService.getSeededExistingScores());
    }

    @GetMapping("/applications/{applicationId}")
    public ResponseEntity<List<CreditRatingRecord>> getByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(creditRatingService.getRatingsByApplicationId(applicationId));
    }

    @GetMapping("/rules")
    public ResponseEntity<Map<String, Object>> getRules() {
        List<Map<String, Object>> rules = ScoringRuleEngine.getFallbackRules().stream()
            .map(rule -> Map.<String, Object>of(
                "priority", rule.priority(),
                "code", rule.code(),
                "score", rule.score(),
                "description", rule.description()
            ))
            .toList();
        return ResponseEntity.ok(Map.of(
            "policy", ScoringRuleEngine.PRIORITY_POLICY,
            "fallbackRules", rules
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "credit-rating-service", "status", "UP"));
    }
}
