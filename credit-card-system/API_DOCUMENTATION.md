# API Documentation — Credit Card Application System

All frontend and client traffic flows through the **API Gateway** at:

```
http://localhost:8080
```

## Standard Error Response Format

Every microservice returns a consistent JSON error payload:

```json
{
  "timestamp": "2026-12-31T10:15:30.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for credit card application",
  "path": "/api/applications",
  "fieldErrors": {
    "email": "Email address must be valid",
    "annualSalary": "Annual salary cannot be negative"
  }
}
```

## Gateway Health

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/gateway/health` | Aggregated health status for all 5 downstream services |

---

## Application Service (`/api/applications` → `:8085`)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/applications` | Submit application (orchestrates Customer → Credit Rating → Decision → Audit) |
| `GET` | `/api/applications?status=APPROVED` | List applications (optional status filter) |
| `GET` | `/api/applications/summary` | Dashboard KPI counts and total credit extended |
| `GET` | `/api/applications/{id}` | Retrieve full application, score explanation, decision, and card stage |
| `GET` | `/api/applications/{id}/audit` | Retrieve chronological audit trail from Audit Service |
| `PATCH` | `/api/applications/{id}/decision` | Update decision outcome and log `DECISION_CHANGED` event |
| `POST` | `/api/applications/{id}/card/issue` | Generate fictional nonfunctional card reference (`DEMO-<TIER>-XXXX-REF`) |
| `POST` | `/api/applications/{id}/card/dispatch` | Transition stage to `DISPATCHED_DEMO` |
| `POST` | `/api/applications/{id}/card/activate` | Transition stage to `ACTIVATED_DEMO` |
| `POST` | `/api/applications/{id}/card/pin-change/initiate` | Transition stage to `PIN_CHANGE_PENDING_DEMO` |
| `POST` | `/api/applications/{id}/card/pin-change/complete` | Complete demo first-time PIN setup (no real PIN collected or stored) |

### Example: Submit Application

```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Arjun Patel",
    "email": "arjun.patel.demo@example.com",
    "phone": "+1 312-555-0198",
    "dateOfBirth": "1988-09-23",
    "addressLine": "185 W Adams St",
    "city": "Chicago",
    "stateCode": "IL",
    "postalCode": "60603",
    "employmentStatus": "EMPLOYED",
    "employerName": "Midwest Analytics Corp",
    "jobTitle": "Principal Architect",
    "yearsEmployed": 8,
    "annualSalary": 250000,
    "existingCreditCardCount": 2,
    "identityDocumentType": "NATIONAL_ID",
    "identityDocumentNumber": "SYN-OVLP-3002"
  }'
```

**Expected outcome**: Both `EXISTING_CARDS_GTE_2` (300) and `SALARY_GT_200K` (500) match. By documented priority order, `EXISTING_CARDS_GTE_2` wins → Score **300**, Decision **Gold**, Credit Limit **$20,000**.

---

## Customer Service (`/api/customers` → `:8081`)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/customers` | Create a new customer profile (rejects duplicate email/document) |
| `PUT` | `/api/customers/upsert` | Create or update customer by `(identityDocumentType, identityDocumentNumber)` |
| `GET` | `/api/customers` | List all customers |
| `GET` | `/api/customers/{id}` | Retrieve a single customer |
| `GET` | `/api/customers/health` | Service health check |

---

## Credit Rating Service (`/api/credit-ratings` → `:8082`)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/credit-ratings/evaluate` | Lookup existing bureau score or evaluate fallback hackathon rules |
| `GET` | `/api/credit-ratings/rules` | Return the priority policy and fallback rules |
| `GET` | `/api/credit-ratings/existing-scores` | List pre-seeded fictional bureau credit scores |
| `GET` | `/api/credit-ratings/applications/{applicationId}` | Get rating evaluation records for an application |

### Pre-Seeded Fictional Bureau Scores

| Document Type | Document Number | Score | Outcome |
|---|---|---|---|
| `PASSPORT` | `DEMO-PASS-5001` | `500` | Platinum (`$40,000`) |
| `NATIONAL_ID` | `DEMO-NID-3002` | `300` | Gold (`$20,000`) |
| `DRIVERS_LICENSE` | `DEMO-DL-1503` | `150` | Visa (`$10,000`) |
| `PASSPORT` | `DEMO-PASS-0050` | `50` | Request additional documents (`N/A`) |
| `NATIONAL_ID` | `DEMO-NID-9999` | `720` | Manual review required (`N/A` — unexpected score) |

---

## Decision Service (`/api/decisions` → `:8083`)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/decisions/evaluate` | Map `creditScore` to decision tier and credit limit |
| `GET` | `/api/decisions/matrix` | Retrieve decision matrix |
| `GET` | `/api/decisions/applications/{applicationId}` | Get decision records for an application |

---

## Audit Service (`/api/audits` → `:8084`)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/audits/events` | Record an immutable audit event |
| `GET` | `/api/audits/events?eventType=DECISION_MADE` | Query audit events (optional filter) |
| `GET` | `/api/audits/applications/{applicationId}` | Chronological timeline for one application |
| `GET` | `/api/audits/summary` | Event counts grouped by `eventType` |
