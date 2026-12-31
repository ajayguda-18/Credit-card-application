package com.hackathon.creditcard.customer.service;

import com.hackathon.creditcard.customer.dto.CustomerRequest;
import com.hackathon.creditcard.customer.dto.CustomerResponse;
import com.hackathon.creditcard.customer.entity.Customer;
import com.hackathon.creditcard.customer.entity.EmploymentStatus;
import com.hackathon.creditcard.customer.exception.DuplicateCustomerException;
import com.hackathon.creditcard.customer.exception.ResourceNotFoundException;
import com.hackathon.creditcard.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private static final int MINIMUM_APPLICANT_AGE = 18;

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        validateAge(request.dateOfBirth());
        validateEmploymentDetails(request);

        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedDocNumber = request.identityDocumentNumber().trim().toUpperCase();

        customerRepository.findByEmailIgnoreCase(normalizedEmail)
            .ifPresent(existing -> {
                throw new DuplicateCustomerException("A customer with email '" + normalizedEmail + "' already exists");
            });

        customerRepository.findByIdentityDocumentTypeAndIdentityDocumentNumberIgnoreCase(
                request.identityDocumentType(),
                normalizedDocNumber
            )
            .ifPresent(existing -> {
                throw new DuplicateCustomerException(
                    "A customer with " + request.identityDocumentType() + " '" + normalizedDocNumber + "' already exists"
                );
            });

        Customer customer = new Customer();
        applyRequest(customer, request, normalizedEmail, normalizedDocNumber);
        return CustomerResponse.fromEntity(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return CustomerResponse.fromEntity(customer);
    }

    @Transactional(readOnly = true)
    public Optional<CustomerResponse> findByIdentity(String documentNumber) {
        String normalized = documentNumber.trim().toUpperCase();
        return customerRepository.findAll().stream()
            .filter(c -> c.getIdentityDocumentNumber().equalsIgnoreCase(normalized))
            .map(CustomerResponse::fromEntity)
            .findFirst();
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
            .sorted(Comparator.comparing(Customer::getCreatedAt).reversed())
            .map(CustomerResponse::fromEntity)
            .toList();
    }

    @Transactional
    public CustomerResponse updateOrCreateByIdentity(CustomerRequest request) {
        validateAge(request.dateOfBirth());
        validateEmploymentDetails(request);

        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedDocNumber = request.identityDocumentNumber().trim().toUpperCase();

        Customer customer = customerRepository
            .findByIdentityDocumentTypeAndIdentityDocumentNumberIgnoreCase(
                request.identityDocumentType(),
                normalizedDocNumber
            )
            .orElseGet(Customer::new);

        if (customer.getId() == null) {
            customerRepository.findByEmailIgnoreCase(normalizedEmail)
                .ifPresent(existing -> {
                    throw new DuplicateCustomerException("A customer with email '" + normalizedEmail + "' already exists");
                });
        }

        applyRequest(customer, request, normalizedEmail, normalizedDocNumber);
        return CustomerResponse.fromEntity(customerRepository.save(customer));
    }

    private void applyRequest(Customer customer, CustomerRequest request, String email, String docNumber) {
        customer.setFullName(request.fullName().trim());
        customer.setEmail(email);
        customer.setPhone(request.phone().trim());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setAddressLine(request.addressLine().trim());
        customer.setCity(request.city().trim());
        customer.setStateCode(request.stateCode().trim().toUpperCase());
        customer.setPostalCode(request.postalCode().trim().toUpperCase());
        customer.setEmploymentStatus(request.employmentStatus());
        customer.setEmployerName(request.employerName() != null ? request.employerName().trim() : null);
        customer.setJobTitle(request.jobTitle() != null ? request.jobTitle().trim() : null);
        customer.setYearsEmployed(request.yearsEmployed());
        customer.setAnnualSalary(request.annualSalary());
        customer.setExistingCreditCardCount(request.existingCreditCardCount());
        customer.setIdentityDocumentType(request.identityDocumentType());
        customer.setIdentityDocumentNumber(docNumber);
    }

    private void validateAge(LocalDate dateOfBirth) {
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        if (age < MINIMUM_APPLICANT_AGE) {
            throw new IllegalArgumentException("Applicant must be at least " + MINIMUM_APPLICANT_AGE + " years old");
        }
    }

    private void validateEmploymentDetails(CustomerRequest request) {
        boolean requiresEmployer = request.employmentStatus() == EmploymentStatus.EMPLOYED
            || request.employmentStatus() == EmploymentStatus.CONTRACTOR;
        if (requiresEmployer && (request.employerName() == null || request.employerName().isBlank())) {
            throw new IllegalArgumentException(
                "Employer name is required when employment status is " + request.employmentStatus()
            );
        }
    }
}
