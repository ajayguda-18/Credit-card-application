package com.hackathon.creditcard.application.repository;

import com.hackathon.creditcard.application.entity.ApplicationStatus;
import com.hackathon.creditcard.application.entity.CreditCardApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CreditCardApplicationRepository extends JpaRepository<CreditCardApplication, Long> {

    Optional<CreditCardApplication> findByApplicationNumberIgnoreCase(String applicationNumber);

    List<CreditCardApplication> findByStatusOrderByCreatedAtDesc(ApplicationStatus status);

    List<CreditCardApplication> findAllByOrderByCreatedAtDesc();
}
