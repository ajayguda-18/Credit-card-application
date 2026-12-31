package com.hackathon.creditcard.decision.service;

import com.hackathon.creditcard.decision.dto.DecisionRequest;
import com.hackathon.creditcard.decision.dto.DecisionResponse;
import com.hackathon.creditcard.decision.entity.DecisionRecord;
import com.hackathon.creditcard.decision.repository.DecisionRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DecisionService {

    private final DecisionRecordRepository decisionRecordRepository;

    public DecisionService(DecisionRecordRepository decisionRecordRepository) {
        this.decisionRecordRepository = decisionRecordRepository;
    }

    @Transactional
    public DecisionResponse decide(DecisionRequest request) {
        DecisionRuleEngine.DecisionOutcome outcome = DecisionRuleEngine.evaluate(request.creditScore());

        DecisionRecord record = new DecisionRecord();
        record.setApplicationId(request.applicationId());
        record.setCustomerId(request.customerId());
        record.setCreditScore(request.creditScore());
        record.setDecisionCode(outcome.decisionCode());
        record.setDecisionLabel(outcome.decisionLabel());
        record.setCreditLimit(outcome.creditLimit());
        record.setReason(outcome.reason());

        DecisionRecord saved = decisionRecordRepository.save(record);

        return new DecisionResponse(
            saved.getId(),
            saved.getApplicationId(),
            saved.getCustomerId(),
            saved.getCreditScore(),
            saved.getDecisionCode(),
            saved.getDecisionLabel(),
            saved.getCreditLimit(),
            outcome.formattedCreditLimit(),
            outcome.cardEligible(),
            saved.getReason(),
            saved.getDecidedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<DecisionRecord> getDecisionsByApplicationId(Long applicationId) {
        return decisionRecordRepository.findByApplicationIdOrderByDecidedAtDesc(applicationId);
    }
}
