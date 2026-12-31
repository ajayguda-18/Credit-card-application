package com.hackathon.creditcard.rating.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(
    name = "existing_credit_scores",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_existing_score_doc", columnNames = {"identity_document_type", "identity_document_number"})
    }
)
public class ExistingCreditScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "identity_document_type", nullable = false, length = 40)
    private String identityDocumentType;

    @Column(name = "identity_document_number", nullable = false, length = 64)
    private String identityDocumentNumber;

    @Column(name = "score", nullable = false)
    private Integer score;

    @Column(name = "bureau_source", nullable = false, length = 80)
    private String bureauSource;

    @Column(name = "recorded_date", nullable = false)
    private LocalDate recordedDate;

    @Column(name = "notes", length = 255)
    private String notes;

    public ExistingCreditScore() {
    }

    public ExistingCreditScore(
        String identityDocumentType,
        String identityDocumentNumber,
        Integer score,
        String bureauSource,
        LocalDate recordedDate,
        String notes
    ) {
        this.identityDocumentType = identityDocumentType;
        this.identityDocumentNumber = identityDocumentNumber;
        this.score = score;
        this.bureauSource = bureauSource;
        this.recordedDate = recordedDate;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public String getIdentityDocumentType() { return identityDocumentType; }
    public void setIdentityDocumentType(String identityDocumentType) { this.identityDocumentType = identityDocumentType; }
    public String getIdentityDocumentNumber() { return identityDocumentNumber; }
    public void setIdentityDocumentNumber(String identityDocumentNumber) { this.identityDocumentNumber = identityDocumentNumber; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getBureauSource() { return bureauSource; }
    public void setBureauSource(String bureauSource) { this.bureauSource = bureauSource; }
    public LocalDate getRecordedDate() { return recordedDate; }
    public void setRecordedDate(LocalDate recordedDate) { this.recordedDate = recordedDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
