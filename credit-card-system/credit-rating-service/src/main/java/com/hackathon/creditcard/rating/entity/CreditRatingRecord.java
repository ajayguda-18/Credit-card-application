package com.hackathon.creditcard.rating.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "credit_rating_records")
public class CreditRatingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id")
    private Long applicationId;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "identity_document_type", nullable = false, length = 40)
    private String identityDocumentType;

    @Column(name = "identity_document_number", nullable = false, length = 64)
    private String identityDocumentNumber;

    @Column(name = "annual_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal annualSalary;

    @Column(name = "existing_credit_card_count", nullable = false)
    private Integer existingCreditCardCount;

    @Column(name = "score", nullable = false)
    private Integer score;

    @Column(name = "score_source", nullable = false, length = 40)
    private String scoreSource;

    @Column(name = "applied_rule", nullable = false, length = 80)
    private String appliedRule;

    @Column(name = "matched_rules", nullable = false, length = 500)
    private String matchedRules;

    @Column(name = "explanation", nullable = false, length = 500)
    private String explanation;

    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private Instant evaluatedAt;

    @PrePersist
    void onCreate() {
        this.evaluatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getIdentityDocumentType() { return identityDocumentType; }
    public void setIdentityDocumentType(String identityDocumentType) { this.identityDocumentType = identityDocumentType; }
    public String getIdentityDocumentNumber() { return identityDocumentNumber; }
    public void setIdentityDocumentNumber(String identityDocumentNumber) { this.identityDocumentNumber = identityDocumentNumber; }
    public BigDecimal getAnnualSalary() { return annualSalary; }
    public void setAnnualSalary(BigDecimal annualSalary) { this.annualSalary = annualSalary; }
    public Integer getExistingCreditCardCount() { return existingCreditCardCount; }
    public void setExistingCreditCardCount(Integer existingCreditCardCount) { this.existingCreditCardCount = existingCreditCardCount; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getScoreSource() { return scoreSource; }
    public void setScoreSource(String scoreSource) { this.scoreSource = scoreSource; }
    public String getAppliedRule() { return appliedRule; }
    public void setAppliedRule(String appliedRule) { this.appliedRule = appliedRule; }
    public String getMatchedRules() { return matchedRules; }
    public void setMatchedRules(String matchedRules) { this.matchedRules = matchedRules; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public Instant getEvaluatedAt() { return evaluatedAt; }
}
