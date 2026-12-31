package com.hackathon.creditcard.application.controller;

import com.hackathon.creditcard.application.dto.ApplicationResponse;
import com.hackathon.creditcard.application.dto.DownstreamDtos.AuditEventView;
import com.hackathon.creditcard.application.dto.SubmitApplicationRequest;
import com.hackathon.creditcard.application.dto.UpdateDecisionRequest;
import com.hackathon.creditcard.application.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> submitApplication(@Valid @RequestBody SubmitApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.submitApplication(request));
    }

    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getAllApplications(
        @RequestParam(name = "status", required = false) String status
    ) {
        return ResponseEntity.ok(applicationService.getAllApplications(status));
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(applicationService.getDashboardSummary());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<List<AuditEventView>> getApplicationAudit(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationAuditHistory(id));
    }

    @PatchMapping("/{id}/decision")
    public ResponseEntity<ApplicationResponse> updateDecision(
        @PathVariable Long id,
        @Valid @RequestBody UpdateDecisionRequest request
    ) {
        return ResponseEntity.ok(applicationService.updateDecision(id, request));
    }

    @PostMapping("/{id}/card/issue")
    public ResponseEntity<ApplicationResponse> issueDemoCard(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.issueDemoCard(id));
    }

    @PostMapping("/{id}/card/dispatch")
    public ResponseEntity<ApplicationResponse> dispatchDemoCard(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.dispatchDemoCard(id));
    }

    @PostMapping("/{id}/card/activate")
    public ResponseEntity<ApplicationResponse> activateDemoCard(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.activateDemoCard(id));
    }

    @PostMapping("/{id}/card/pin-change/initiate")
    public ResponseEntity<ApplicationResponse> initiatePinChangeDemo(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.initiatePinChangeDemo(id));
    }

    @PostMapping("/{id}/card/pin-change/complete")
    public ResponseEntity<ApplicationResponse> completePinChangeDemo(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.completePinChangeDemo(id));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "application-service", "status", "UP"));
    }
}
