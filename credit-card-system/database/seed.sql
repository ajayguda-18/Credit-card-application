-- ============================================================================
-- Credit Card Application System - Fictional Seed Data (Hackathon Demo Only)
-- All names, emails, addresses, and document numbers are 100% fictional.
-- ============================================================================

USE credit_rating_db;

-- Pre-seeded existing bureau credit scores for demonstrating the
-- "retrieve existing score when available" path AND unexpected-score handling.
INSERT INTO existing_credit_scores
    (identity_document_type, identity_document_number, score, bureau_source, recorded_date, notes)
VALUES
    ('PASSPORT', 'DEMO-PASS-5001', 500, 'DEMO_CREDIT_BUREAU', '2026-10-15', 'Existing prime score (maps to Platinum)'),
    ('NATIONAL_ID', 'DEMO-NID-3002', 300, 'DEMO_CREDIT_BUREAU', '2026-09-20', 'Existing good score (maps to Gold)'),
    ('DRIVERS_LICENSE', 'DEMO-DL-1503', 150, 'DEMO_CREDIT_BUREAU', '2026-11-01', 'Existing standard score (maps to Visa)'),
    ('PASSPORT', 'DEMO-PASS-0050', 50, 'DEMO_CREDIT_BUREAU', '2026-08-12', 'Existing thin-file score (requests additional documents)'),
    ('NATIONAL_ID', 'DEMO-NID-9999', 720, 'DEMO_CREDIT_BUREAU', '2026-11-10', 'Unexpected non-tier score (triggers Manual Review)');
