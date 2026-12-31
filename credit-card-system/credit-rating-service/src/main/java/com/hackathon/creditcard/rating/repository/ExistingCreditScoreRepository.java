package com.hackathon.creditcard.rating.repository;

import com.hackathon.creditcard.rating.entity.ExistingCreditScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExistingCreditScoreRepository extends JpaRepository<ExistingCreditScore, Long> {

    Optional<ExistingCreditScore> findByIdentityDocumentTypeIgnoreCaseAndIdentityDocumentNumberIgnoreCase(
        String identityDocumentType,
        String identityDocumentNumber
    );
}
