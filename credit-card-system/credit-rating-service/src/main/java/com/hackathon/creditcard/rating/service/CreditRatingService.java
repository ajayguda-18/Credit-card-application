package com.hackathon.creditcard.rating.service;

import com.hackathon.creditcard.rating.dto.CreditRatingRequest;
import com.hackathon.creditcard.rating.dto.CreditRatingResponse;
import com.hackathon.creditcard.rating.entity.CreditRatingRecord;
import com.hackathon.creditcard.rating.entity.ExistingCreditScore;
import com.hackathon.creditcard.rating.repository.CreditRatingRecordRepository;
import com.hackathon.creditcard.rating.repository.ExistingCreditScoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CreditRatingService {

    private final ExistingCreditScoreRepository existingCreditScoreRepository;
    private final CreditRatingRecordRepository creditRatingRecordRepository;

    public CreditRatingService(
        ExistingCreditScoreRepository existingCreditScoreRepository,
        CreditRatingRecordRepository creditRatingRecordRepository
    ) {
        this.existingCreditScoreRepository = existingCreditScoreRepository;
        this.creditRatingRecordRepository = creditRatingRecordRepository;
    }

    @Transactional
    public CreditRatingResponse calculateRating(CreditRatingRequest request) {
        String normalizedType = request.identityDocumentType().trim().toUpperCase();
        String normalizedNumber = request.identityDocumentNumber().trim().toUpperCase();

        Optional<ExistingCreditScore> existingScore = existingCreditScoreRepository
            .findByIdentityDocumentTypeIgnoreCaseAndIdentityDocumentNumberIgnoreCase(normalizedType, normalizedNumber);

        int score;
        String scoreSource;
        String appliedRule;
        List<String> matchedRules;
        String explanation;

        if (existingScore.isPresent()) {
            ExistingCreditScore bureau = existingScore.get();
            score = bureau.getScore();
            scoreSource = "EXISTING_SCORE";
            appliedRule = "EXISTING_BUREAU_SCORE";
            matchedRules = List.of("EXISTING_BUREAU_SCORE");
            explanation = String.format(
                "Retrieved existing credit score %d from %s (recorded %s). Fallback hackathon rules were skipped.",
                bureau.getScore(), bureau.getBureauSource(), bureau.getRecordedDate()
            );
        } else {
            ScoringRuleEngine.RuleEvaluation evaluation = ScoringRuleEngine.evaluateFallbackRules(
                request.annualSalary(),
                request.existingCreditCardCount()
            );
            score = evaluation.score();
            scoreSource = "HACKATHON_RULES";
            appliedRule = evaluation.appliedRuleCode();
            matchedRules = evaluation.matchedRuleCodes();
            explanation = evaluation.explanation();
        }

        CreditRatingRecord record = new CreditRatingRecord();
        record.setApplicationId(request.applicationId());
        record.setCustomerId(request.customerId());
        record.setIdentityDocumentType(normalizedType);
        record.setIdentityDocumentNumber(normalizedNumber);
        record.setAnnualSalary(request.annualSalary());
        record.setExistingCreditCardCount(request.existingCreditCardCount());
        record.setScore(score);
        record.setScoreSource(scoreSource);
        record.setAppliedRule(appliedRule);
        record.setMatchedRules(String.join(",", matchedRules));
        record.setExplanation(explanation);

        CreditRatingRecord saved = creditRatingRecordRepository.save(record);

        return new CreditRatingResponse(
            saved.getId(),
            saved.getApplicationId(),
            saved.getCustomerId(),
            saved.getScore(),
            saved.getScoreSource(),
            saved.getAppliedRule(),
            matchedRules,
            saved.getExplanation(),
            ScoringRuleEngine.PRIORITY_POLICY,
            saved.getAnnualSalary(),
            saved.getExistingCreditCardCount(),
            saved.getEvaluatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<ExistingCreditScore> getSeededExistingScores() {
        return existingCreditScoreRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<CreditRatingRecord> getRatingsByApplicationId(Long applicationId) {
        return creditRatingRecordRepository.findByApplicationIdOrderByEvaluatedAtDesc(applicationId);
    }
}
