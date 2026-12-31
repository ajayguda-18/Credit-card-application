package com.hackathon.creditcard.customer.repository;

import com.hackathon.creditcard.customer.entity.Customer;
import com.hackathon.creditcard.customer.entity.IdentityDocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmailIgnoreCase(String email);

    Optional<Customer> findByIdentityDocumentTypeAndIdentityDocumentNumberIgnoreCase(
        IdentityDocumentType identityDocumentType,
        String identityDocumentNumber
    );
}
