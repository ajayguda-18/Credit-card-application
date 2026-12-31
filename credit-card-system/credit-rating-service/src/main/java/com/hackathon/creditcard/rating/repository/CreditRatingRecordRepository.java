package com.hackathon.creditcard.rating.repository;

import com.hackathon.creditcard.rating.entity.CreditRatingRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditRatingRecordRepository extends JpaRepository<CreditRatingRecord, Long> {

    List<CreditRatingRecord> findByApplicationIdOrderByEvaluatedAtDesc(Long applicationId);
}
