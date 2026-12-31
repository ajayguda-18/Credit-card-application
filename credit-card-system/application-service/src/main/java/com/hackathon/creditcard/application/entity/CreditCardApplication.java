package com.hackathon.creditcard.application.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "credit_card_applications")
public class CreditCardApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_number", nullable = false, unique = true, length = 40)
    private String applicationNumber;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "customer_name", nullable = false, length = 120)
    private String customerName;

    @Column(name = "customer_email", nullable = false, length = 160)
    private String customerEmail;

    @Column(name = "employment_status", nullable = false, length = 40)
    private String employmentStatus;

    @Column(name = "employer_name", length = 120)
    private String employerName;

    @Column(name = "annual_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal annualSalary;

    @Column(name = "existing_credit_card_count", nullable = false)
    private Integer existingCreditCardCount;

    @Column(name = "identity_document_type", nullable = false, length = 40)
    private String identityDocumentType;

    @Column(name = "identity_document_number", nullable = false, length = 64)
    private String identityDocumentNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 40)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @Column(name = "credit_score")
    private Integer creditScore;

    @Column(name = "score_source", length = 40)
    private String scoreSource;

    @Column(name = "applied_rule", length = 80)
    private String appliedRule;

    @Column(name = "matched_rules", length = 500)
    private String matchedRules;

    @Column(name = "score_explanation", length = 500)
    private String scoreExplanation;

    @Column(name = "decision_code", length = 40)
    private String decisionCode;

    @Column(name = "decision_label", length = 80)
    private String decisionLabel;

    @Column(name = "credit_limit", precision = 15, scale = 2)
    private BigDecimal creditLimit;

    @Column(name = "decision_reason", length = 500)
    private String decisionReason;

    /** Fictional, nonfunctional card reference for prototype workflow display only. */
    @Column(name = "demo_card_reference", length = 64)
    private String demoCardReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_workflow_stage", nullable = false, length = 40)
    private CardWorkflowStage cardWorkflowStage = CardWorkflowStage.NOT_ELIGIBLE;

    @Column(name = "demo_pin_changed", nullable = false)
    private boolean demoPinChanged = false;

    @Column(name = "card_issued_at")
    private Instant cardIssuedAt;

    @Column(name = "card_dispatched_at")
    private Instant cardDispatchedAt;

    @Column(name = "card_activated_at")
    private Instant cardActivatedAt;

    @Column(name = "pin_changed_at")
    private Instant pinChangedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        if (this.applicationNumber == null || this.applicationNumber.isBlank()) {
            this.applicationNumber = "APP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getApplicationNumber() { return applicationNumber; }
    public void setApplicationNumber(String applicationNumber) { this.applicationNumber = applicationNumber; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String employmentStatus) { this.employmentStatus = employmentStatus; }
    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }
    public BigDecimal getAnnualSalary() { return annualSalary; }
    public void setAnnualSalary(BigDecimal annualSalary) { this.annualSalary = annualSalary; }
    public Integer getExistingCreditCardCount() { return existingCreditCardCount; }
    public void setExistingCreditCardCount(Integer existingCreditCardCount) { this.existingCreditCardCount = existingCreditCardCount; }
    public String getIdentityDocumentType() { return identityDocumentType; }
    public void setIdentityDocumentType(String identityDocumentType) { this.identityDocumentType = identityDocumentType; }
    public String getIdentityDocumentNumber() { return identityDocumentNumber; }
    public void setIdentityDocumentNumber(String identityDocumentNumber) { this.identityDocumentNumber = identityDocumentNumber; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    public Integer getCreditScore() { return creditScore; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }
    public String getScoreSource() { return scoreSource; }
    public void setScoreSource(String scoreSource) { this.scoreSource = scoreSource; }
    public String getAppliedRule() { return appliedRule; }
    public void setAppliedRule(String appliedRule) { this.appliedRule = appliedRule; }
    public String getMatchedRules() { return matchedRules; }
    public void setMatchedRules(String matchedRules) { this.matchedRules = matchedRules; }
    public String getScoreExplanation() { return scoreExplanation; }
    public void setScoreExplanation(String scoreExplanation) { this.scoreExplanation = scoreExplanation; }
    public String getDecisionCode() { return decisionCode; }
    public void setDecisionCode(String decisionCode) { this.decisionCode = decisionCode; }
    public String getDecisionLabel() { return decisionLabel; }
    public void setDecisionLabel(String decisionLabel) { this.decisionLabel = decisionLabel; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
    public String getDemoCardReference() { return demoCardReference; }
    public void setDemoCardReference(String demoCardReference) { this.demoCardReference = demoCardReference; }
    public CardWorkflowStage getCardWorkflowStage() { return cardWorkflowStage; }
    public void setCardWorkflowStage(CardWorkflowStage cardWorkflowStage) { this.cardWorkflowStage = cardWorkflowStage; }
    public boolean isDemoPinChanged() { return demoPinChanged; }
    public void setDemoPinChanged(boolean demoPinChanged) { this.demoPinChanged = demoPinChanged; }
    public Instant getCardIssuedAt() { return cardIssuedAt; }
    public void setCardIssuedAt(Instant cardIssuedAt) { this.cardIssuedAt = cardIssuedAt; }
    public Instant getCardDispatchedAt() { return cardDispatchedAt; }
    public void setCardDispatchedAt(Instant cardDispatchedAt) { this.cardDispatchedAt = cardDispatchedAt; }
    public Instant getCardActivatedAt() { return cardActivatedAt; }
    public void setCardActivatedAt(Instant cardActivatedAt) { this.cardActivatedAt = cardActivatedAt; }
    public Instant getPinChangedAt() { return pinChangedAt; }
    public void setPinChangedAt(Instant pinChangedAt) { this.pinChangedAt = pinChangedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
