package com.hackathon.creditcard.application.service;

import com.hackathon.creditcard.application.dto.ApplicationResponse;
import com.hackathon.creditcard.application.dto.DownstreamDtos.AuditEventPayload;
import com.hackathon.creditcard.application.dto.DownstreamDtos.AuditEventView;
import com.hackathon.creditcard.application.dto.DownstreamDtos.CreditRatingEvalRequest;
import com.hackathon.creditcard.application.dto.DownstreamDtos.CreditRatingEvalResponse;
import com.hackathon.creditcard.application.dto.DownstreamDtos.CustomerUpsertResponse;
import com.hackathon.creditcard.application.dto.DownstreamDtos.DecisionEvalRequest;
import com.hackathon.creditcard.application.dto.DownstreamDtos.DecisionEvalResponse;
import com.hackathon.creditcard.application.dto.SubmitApplicationRequest;
import com.hackathon.creditcard.application.dto.UpdateDecisionRequest;
import com.hackathon.creditcard.application.entity.ApplicationStatus;
import com.hackathon.creditcard.application.entity.CardWorkflowStage;
import com.hackathon.creditcard.application.entity.CreditCardApplication;
import com.hackathon.creditcard.application.exception.ResourceNotFoundException;
import com.hackathon.creditcard.application.repository.CreditCardApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final CreditCardApplicationRepository applicationRepository;
    private final DownstreamServiceClient downstreamClient;
    private final AuditEventPublisher auditEventPublisher;
    private final CardWorkflowService cardWorkflowService;

    public ApplicationService(
        CreditCardApplicationRepository applicationRepository,
        DownstreamServiceClient downstreamClient,
        AuditEventPublisher auditEventPublisher,
        CardWorkflowService cardWorkflowService
    ) {
        this.applicationRepository = applicationRepository;
        this.downstreamClient = downstreamClient;
        this.auditEventPublisher = auditEventPublisher;
        this.cardWorkflowService = cardWorkflowService;
    }

    @Transactional
    public ApplicationResponse submitApplication(SubmitApplicationRequest request) {
        // 1. Validate and persist customer profile in customer-service
        CustomerUpsertResponse customer = downstreamClient.upsertCustomer(request);

        // 2. Create application record in SUBMITTED state
        CreditCardApplication app = new CreditCardApplication();
        app.setCustomerId(customer.id());
        app.setCustomerName(customer.fullName());
        app.setCustomerEmail(customer.email());
        app.setEmploymentStatus(customer.employmentStatus());
        app.setEmployerName(customer.employerName());
        app.setAnnualSalary(customer.annualSalary());
        app.setExistingCreditCardCount(customer.existingCreditCardCount());
        app.setIdentityDocumentType(customer.identityDocumentType());
        app.setIdentityDocumentNumber(customer.identityDocumentNumber());
        app.setStatus(ApplicationStatus.SUBMITTED);
        app.setCardWorkflowStage(CardWorkflowStage.NOT_ELIGIBLE);
        app = applicationRepository.save(app);

        auditEventPublisher.publish(new AuditEventPayload(
            app.getId(),
            app.getApplicationNumber(),
            app.getCustomerId(),
            "APPLICATION_SUBMITTED",
            "application-service",
            "Application submitted for " + app.getCustomerName(),
            String.format("{\"annualSalary\":%s,\"existingCreditCardCount\":%d}",
                app.getAnnualSalary(), app.getExistingCreditCardCount()),
            app.getCustomerEmail()
        ));

        // 3. Evaluate credit score via credit-rating-service
        CreditRatingEvalResponse rating = downstreamClient.evaluateCreditRating(new CreditRatingEvalRequest(
            app.getId(),
            app.getCustomerId(),
            app.getIdentityDocumentType(),
            app.getIdentityDocumentNumber(),
            app.getAnnualSalary(),
            app.getExistingCreditCardCount()
        ));

        app.setCreditScore(rating.score());
        app.setScoreSource(rating.scoreSource());
        app.setAppliedRule(rating.appliedRule());
        app.setMatchedRules(String.join(",", rating.matchedRules()));
        app.setScoreExplanation(rating.explanation());

        auditEventPublisher.publish(new AuditEventPayload(
            app.getId(),
            app.getApplicationNumber(),
            app.getCustomerId(),
            "CREDIT_SCORE_CALCULATED",
            "credit-rating-service",
            String.format("Score %d calculated via %s (%s)", rating.score(), rating.scoreSource(), rating.appliedRule()),
            String.format("{\"score\":%d,\"source\":\"%s\",\"appliedRule\":\"%s\"}",
                rating.score(), rating.scoreSource(), rating.appliedRule()),
            "SYSTEM"
        ));

        // 4. Determine decision and credit limit via decision-service
        DecisionEvalResponse decision = downstreamClient.evaluateDecision(new DecisionEvalRequest(
            app.getId(),
            app.getCustomerId(),
            rating.score()
        ));

        app.setDecisionCode(decision.decisionCode());
        app.setDecisionLabel(decision.decisionLabel());
        app.setCreditLimit(decision.creditLimit());
        app.setDecisionReason(decision.reason());

        ApplicationStatus mappedStatus = mapDecisionToStatus(decision.decisionCode());
        app.setStatus(mappedStatus);
        app.setCardWorkflowStage(decision.cardEligible() ? CardWorkflowStage.NOT_ISSUED : CardWorkflowStage.NOT_ELIGIBLE);
        app = applicationRepository.save(app);

        String eventType = "REQUEST_DOCUMENTS".equals(decision.decisionCode())
            ? "DOCUMENTS_REQUESTED"
            : "DECISION_MADE";

        auditEventPublisher.publish(new AuditEventPayload(
            app.getId(),
            app.getApplicationNumber(),
            app.getCustomerId(),
            eventType,
            "decision-service",
            String.format("Decision: %s (Limit: %s) for score %d",
                decision.decisionLabel(), decision.formattedCreditLimit(), decision.creditScore()),
            String.format("{\"decisionCode\":\"%s\",\"creditLimit\":\"%s\"}",
                decision.decisionCode(), decision.formattedCreditLimit()),
            "SYSTEM"
        ));

        return ApplicationResponse.fromEntity(app);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAllApplications(String statusFilter) {
        List<CreditCardApplication> apps;
        if (statusFilter != null && !statusFilter.isBlank()) {
            ApplicationStatus status = ApplicationStatus.valueOf(statusFilter.trim().toUpperCase());
            apps = applicationRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            apps = applicationRepository.findAllByOrderByCreatedAtDesc();
        }
        return apps.stream()
            .map(ApplicationResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(Long id) {
        return ApplicationResponse.fromEntity(findEntity(id));
    }

    @Transactional(readOnly = true)
    public List<AuditEventView> getApplicationAuditHistory(Long id) {
        findEntity(id);
        return downstreamClient.getAuditEvents(id);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardSummary() {
        List<CreditCardApplication> all = applicationRepository.findAll();
        Map<String, Long> byStatus = all.stream()
            .collect(Collectors.groupingBy(app -> app.getStatus().name(), Collectors.counting()));
        Map<String, Long> byDecision = all.stream()
            .filter(app -> app.getDecisionCode() != null)
            .collect(Collectors.groupingBy(CreditCardApplication::getDecisionCode, Collectors.counting()));
        BigDecimal totalCreditExtended = all.stream()
            .map(CreditCardApplication::getCreditLimit)
            .filter(limit -> limit != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
            "totalApplications", all.size(),
            "byStatus", byStatus,
            "byDecision", byDecision,
            "totalCreditExtended", totalCreditExtended
        );
    }

    @Transactional
    public ApplicationResponse updateDecision(Long id, UpdateDecisionRequest request) {
        CreditCardApplication app = findEntity(id);
        String previousDecision = app.getDecisionLabel();
        String code = request.decisionCode().trim().toUpperCase();

        app.setDecisionCode(code);
        app.setDecisionLabel(labelForCode(code));
        app.setCreditLimit(defaultLimitForCode(code, request.creditLimit()));
        app.setDecisionReason(request.reason().trim());

        ApplicationStatus nextStatus = mapDecisionToStatus(code);
        app.setStatus(nextStatus);
        if (nextStatus == ApplicationStatus.APPROVED && app.getCardWorkflowStage() == CardWorkflowStage.NOT_ELIGIBLE) {
            app.setCardWorkflowStage(CardWorkflowStage.NOT_ISSUED);
        } else if (nextStatus != ApplicationStatus.APPROVED && app.getCardWorkflowStage() == CardWorkflowStage.NOT_ISSUED) {
            app.setCardWorkflowStage(CardWorkflowStage.NOT_ELIGIBLE);
        }

        app = applicationRepository.save(app);

        String actor = (request.reviewer() != null && !request.reviewer().isBlank())
            ? request.reviewer().trim()
            : "UNDERWRITER";

        auditEventPublisher.publish(new AuditEventPayload(
            app.getId(),
            app.getApplicationNumber(),
            app.getCustomerId(),
            "DECISION_CHANGED",
            "application-service",
            String.format("Decision changed from %s to %s (%s)", previousDecision, app.getDecisionLabel(), request.reason().trim()),
            String.format("{\"previous\":\"%s\",\"next\":\"%s\"}", previousDecision, app.getDecisionCode()),
            actor
        ));

        return ApplicationResponse.fromEntity(app);
    }

    @Transactional
    public ApplicationResponse issueDemoCard(Long id) {
        CreditCardApplication app = findEntity(id);
        String ref = cardWorkflowService.issueDemoCard(app);
        app = applicationRepository.save(app);
        publishCardEvent(app, "CARD_ISSUED_DEMO", "Demo card reference issued: " + ref + " (nonfunctional prototype ID)");
        return ApplicationResponse.fromEntity(app);
    }

    @Transactional
    public ApplicationResponse dispatchDemoCard(Long id) {
        CreditCardApplication app = findEntity(id);
        cardWorkflowService.dispatchDemoCard(app);
        app = applicationRepository.save(app);
        publishCardEvent(app, "CARD_DISPATCHED_DEMO", "Demo card " + app.getDemoCardReference() + " marked as dispatched");
        return ApplicationResponse.fromEntity(app);
    }

    @Transactional
    public ApplicationResponse activateDemoCard(Long id) {
        CreditCardApplication app = findEntity(id);
        cardWorkflowService.activateDemoCard(app);
        app = applicationRepository.save(app);
        publishCardEvent(app, "CARD_ACTIVATED_DEMO", "Demo card " + app.getDemoCardReference() + " activated for workflow demo");
        return ApplicationResponse.fromEntity(app);
    }

    @Transactional
    public ApplicationResponse initiatePinChangeDemo(Long id) {
        CreditCardApplication app = findEntity(id);
        cardWorkflowService.initiatePinChangeDemo(app);
        app = applicationRepository.save(app);
        publishCardEvent(app, "PIN_CHANGE_INITIATED_DEMO",
            "First-time PIN change stage started (delegated to approved banking system; no PIN collected here)");
        return ApplicationResponse.fromEntity(app);
    }

    @Transactional
    public ApplicationResponse completePinChangeDemo(Long id) {
        CreditCardApplication app = findEntity(id);
        cardWorkflowService.completePinChangeDemo(app);
        app = applicationRepository.save(app);
        publishCardEvent(app, "PIN_CHANGED_DEMO",
            "First-time PIN change demo stage completed (no real PIN value transmitted or stored)");
        return ApplicationResponse.fromEntity(app);
    }

    private void publishCardEvent(CreditCardApplication app, String eventType, String summary) {
        auditEventPublisher.publish(new AuditEventPayload(
            app.getId(),
            app.getApplicationNumber(),
            app.getCustomerId(),
            eventType,
            "application-service",
            summary,
            String.format("{\"demoCardReference\":\"%s\",\"stage\":\"%s\"}",
                app.getDemoCardReference(), app.getCardWorkflowStage()),
            "DEMO_WORKFLOW"
        ));
    }

    private CreditCardApplication findEntity(Long id) {
        return applicationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    private ApplicationStatus mapDecisionToStatus(String decisionCode) {
        return switch (decisionCode) {
            case "PLATINUM", "GOLD", "VISA" -> ApplicationStatus.APPROVED;
            case "REQUEST_DOCUMENTS" -> ApplicationStatus.DOCUMENTS_REQUIRED;
            case "DECLINED" -> ApplicationStatus.DECLINED;
            default -> ApplicationStatus.MANUAL_REVIEW;
        };
    }

    private String labelForCode(String code) {
        return switch (code) {
            case "PLATINUM" -> "Platinum";
            case "GOLD" -> "Gold";
            case "VISA" -> "Visa";
            case "REQUEST_DOCUMENTS" -> "Request additional documents";
            case "DECLINED" -> "Declined";
            default -> "Manual review required";
        };
    }

    private BigDecimal defaultLimitForCode(String code, BigDecimal requestedLimit) {
        if (requestedLimit != null) {
            return requestedLimit;
        }
        return switch (code) {
            case "PLATINUM" -> new BigDecimal("40000.00");
            case "GOLD" -> new BigDecimal("20000.00");
            case "VISA" -> new BigDecimal("10000.00");
            default -> null;
        };
    }
}
