package com.hackathon.creditcard.rating.service;

import com.hackathon.creditcard.rating.entity.ExistingCreditScore;
import com.hackathon.creditcard.rating.repository.ExistingCreditScoreRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DemoScoreDataInitializer implements CommandLineRunner {

    private final ExistingCreditScoreRepository repository;
    private final boolean seedDemoScores;

    public DemoScoreDataInitializer(
        ExistingCreditScoreRepository repository,
        @Value("${credit-rating.seed-demo-scores:true}") boolean seedDemoScores
    ) {
        this.repository = repository;
        this.seedDemoScores = seedDemoScores;
    }

    @Override
    public void run(String... args) {
        if (!seedDemoScores) {
            return;
        }
        List<ExistingCreditScore> demoRecords = List.of(
            new ExistingCreditScore("PASSPORT", "DEMO-PASS-5001", 500, "DEMO_CREDIT_BUREAU", LocalDate.of(2026, 10, 15), "Existing prime score (Platinum)"),
            new ExistingCreditScore("NATIONAL_ID", "DEMO-NID-3002", 300, "DEMO_CREDIT_BUREAU", LocalDate.of(2026, 9, 20), "Existing good score (Gold)"),
            new ExistingCreditScore("DRIVERS_LICENSE", "DEMO-DL-1503", 150, "DEMO_CREDIT_BUREAU", LocalDate.of(2026, 11, 1), "Existing standard score (Visa)"),
            new ExistingCreditScore("PASSPORT", "DEMO-PASS-0050", 50, "DEMO_CREDIT_BUREAU", LocalDate.of(2026, 8, 12), "Existing low score (Request additional documents)"),
            new ExistingCreditScore("NATIONAL_ID", "DEMO-NID-9999", 720, "DEMO_CREDIT_BUREAU", LocalDate.of(2026, 11, 10), "Unexpected non-tier score (Manual Review)")
        );

        demoRecords.stream()
            .filter(entry -> repository
                .findByIdentityDocumentTypeIgnoreCaseAndIdentityDocumentNumberIgnoreCase(
                    entry.getIdentityDocumentType(),
                    entry.getIdentityDocumentNumber()
                )
                .isEmpty())
            .forEach(repository::save);
    }
}
