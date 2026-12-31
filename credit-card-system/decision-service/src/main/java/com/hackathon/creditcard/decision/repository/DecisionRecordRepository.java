package com.hackathon.creditcard.decision.repository;

import com.hackathon.creditcard.decision.entity.DecisionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DecisionRecordRepository extends JpaRepository<DecisionRecord, Long> {

    List<DecisionRecord> findByApplicationIdOrderByDecidedAtDesc(Long applicationId);
}
