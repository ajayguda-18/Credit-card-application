package com.hackathon.creditcard.customer.dto;

import com.hackathon.creditcard.customer.entity.EmploymentStatus;
import com.hackathon.creditcard.customer.entity.IdentityDocumentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CustomerRequest(
    @NotBlank(message = "Customer full name is required")
    @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
    String fullName,

    @NotBlank(message = "Email address is required")
    @Email(message = "Email address must be valid")
    @Size(max = 160, message = "Email address must not exceed 160 characters")
    String email,

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+]?[0-9\\-()\\s]{7,20}$", message = "Phone number format is invalid")
    String phone,

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    LocalDate dateOfBirth,

    @NotBlank(message = "Street address is required")
    @Size(max = 200, message = "Address must not exceed 200 characters")
    String addressLine,

    @NotBlank(message = "City is required")
    @Size(max = 80, message = "City must not exceed 80 characters")
    String city,

    @NotBlank(message = "State or province is required")
    @Size(max = 40, message = "State must not exceed 40 characters")
    String stateCode,

    @NotBlank(message = "Postal code is required")
    @Pattern(regexp = "^[A-Za-z0-9\\-\\s]{3,20}$", message = "Postal code format is invalid")
    String postalCode,

    @NotNull(message = "Employment status is required")
    EmploymentStatus employmentStatus,

    @Size(max = 120, message = "Employer name must not exceed 120 characters")
    String employerName,

    @Size(max = 100, message = "Job title must not exceed 100 characters")
    String jobTitle,

    @NotNull(message = "Years employed is required")
    @Min(value = 0, message = "Years employed cannot be negative")
    @Max(value = 60, message = "Years employed must be 60 or less")
    Integer yearsEmployed,

    @NotNull(message = "Annual salary is required")
    @DecimalMin(value = "0.00", message = "Annual salary cannot be negative")
    BigDecimal annualSalary,

    @NotNull(message = "Existing credit card count is required")
    @Min(value = 0, message = "Existing credit card count cannot be negative")
    @Max(value = 50, message = "Existing credit card count must be 50 or less")
    Integer existingCreditCardCount,

    @NotNull(message = "Identity document type is required")
    IdentityDocumentType identityDocumentType,

    @NotBlank(message = "Identity document number is required")
    @Pattern(regexp = "^[A-Za-z0-9\\-]{4,64}$", message = "Identity document number must be 4-64 alphanumeric characters or hyphens")
    String identityDocumentNumber
) {
}
