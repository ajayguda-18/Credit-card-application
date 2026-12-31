package com.hackathon.creditcard.customer.dto;

import com.hackathon.creditcard.customer.entity.Customer;
import com.hackathon.creditcard.customer.entity.EmploymentStatus;
import com.hackathon.creditcard.customer.entity.IdentityDocumentType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record CustomerResponse(
    Long id,
    String fullName,
    String email,
    String phone,
    LocalDate dateOfBirth,
    String addressLine,
    String city,
    String stateCode,
    String postalCode,
    EmploymentStatus employmentStatus,
    String employerName,
    String jobTitle,
    Integer yearsEmployed,
    BigDecimal annualSalary,
    Integer existingCreditCardCount,
    IdentityDocumentType identityDocumentType,
    String identityDocumentNumber,
    Instant createdAt,
    Instant updatedAt
) {
    public static CustomerResponse fromEntity(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getFullName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getDateOfBirth(),
            customer.getAddressLine(),
            customer.getCity(),
            customer.getStateCode(),
            customer.getPostalCode(),
            customer.getEmploymentStatus(),
            customer.getEmployerName(),
            customer.getJobTitle(),
            customer.getYearsEmployed(),
            customer.getAnnualSalary(),
            customer.getExistingCreditCardCount(),
            customer.getIdentityDocumentType(),
            customer.getIdentityDocumentNumber(),
            customer.getCreatedAt(),
            customer.getUpdatedAt()
        );
    }
}
