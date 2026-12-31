package com.hackathon.creditcard.decision.controller;

import com.hackathon.creditcard.decision.dto.DecisionRequest;
import com.hackathon.creditcard.decision.dto.DecisionResponse;
import com.hackathon.creditcard.decision.entity.DecisionRecord;
import com.hackathon.creditcard.decision.service.DecisionRuleEngine;
import com.hackathon.creditcard.decision.service.DecisionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/decisions")
public class DecisionController {

    private final DecisionService decisionService;

    public DecisionController(DecisionService decisionService) {
        this.decisionService = decisionService;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<DecisionResponse> evaluate(@Valid @RequestBody DecisionRequest request) {
        return ResponseEntity.ok(decisionService.decide(request));
    }

    @GetMapping("/applications/{applicationId}")
    public ResponseEntity<List<DecisionRecord>> getByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(decisionService.getDecisionsByApplicationId(applicationId));
    }

    @GetMapping("/matrix")
    public ResponseEntity<List<Map<String, Object>>> getMatrix() {
        List<Map<String, Object>> matrix = DecisionRuleEngine.getDecisionMatrix().entrySet().stream()
            .sorted(Map.Entry.comparingByKey(Comparator.reverseOrder()))
            .map(entry -> Map.<String, Object>of(
                "score", entry.getKey(),
                "decisionCode", entry.getValue().decisionCode(),
                "decisionLabel", entry.getValue().decisionLabel(),
                "creditLimit", entry.getValue().formattedCreditLimit(),
                "cardEligible", entry.getValue().cardEligible()
            ))
            .toList();
        return ResponseEntity.ok(matrix);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "decision-service", "status", "UP"));
    }
}
