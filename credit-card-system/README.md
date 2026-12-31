# AuraBank CardFlow — Credit Card Application System

A hackathon-ready **Java / Spring Boot / React / MySQL microservices** prototype implementing end-to-end credit card applications, credit scoring with documented rule priority, automated card decisions, demo card & first-time PIN workflow stages, and full audit history.

> **Prototype Disclaimer:** All customer data is fictional. Post-approval card references (e.g., `DEMO-PLAT-4821-REF`) are nonfunctional demo identifiers. No real PAN, CVV, or PIN values are generated, collected, transmitted, or stored—real card issuance and PIN handling are delegated to an approved PCI-DSS banking system/HSM.

---

## Architecture & How Components Connect

```mermaid
flowchart LR
    UI["React SPA (Vite :5173)"] --> GW["API Gateway (:8080)"]
    GW --> APP["Application Service (:8085)"]
    GW --> CUST["Customer Service (:8081)"]
    GW --> RATE["Credit Rating Service (:8082)"]
    GW --> DEC["Decision Service (:8083)"]
    GW --> AUD["Audit Service (:8084)"]

    APP -->|"PUT /api/customers/upsert"| CUST
    APP -->|"POST /api/credit-ratings/evaluate"| RATE
    APP -->|"POST /api/decisions/evaluate"| DEC
    APP -->|"POST /api/audits/events"| AUD

    CUST --> DB1[("customer_db")]
    RATE --> DB2[("credit_rating_db")]
    DEC --> DB3[("decision_db")]
    AUD --> DB4[("audit_db")]
    APP --> DB5[("application_db")]
```

### Request Flow (`POST /api/applications`)

1. The React form posts validated applicant data to the **API Gateway** (`:8080`).
2. The Gateway proxies the request to **Application Service** (`:8085`).
3. **Application Service** orchestrates the lifecycle:
   - Calls **Customer Service** (`:8081`) to validate age/employment and upsert the customer profile.
   - Saves the initial application (`SUBMITTED`) and emits `APPLICATION_SUBMITTED` to **Audit Service** (`:8084`).
   - Calls **Credit Rating Service** (`:8082`) to look up an existing bureau score or evaluate fallback rules; emits `CREDIT_SCORE_CALCULATED`.
   - Calls **Decision Service** (`:8083`) to map the score to a card tier & credit limit (handling unexpected scores consistently with `MANUAL_REVIEW`); emits `DECISION_MADE` or `DOCUMENTS_REQUESTED`.
4. Returns the unified application response to React, which navigates directly to the **Score & Decision** page.

### Optional Kafka Messaging

An `AuditEventPublisher` interface decouples event emission from transport. The default implementation (`HttpAuditEventPublisher`) delivers events reliably over HTTP with non-blocking failure logging so the hackathon demo runs without a broker. An optional Kafka broker profile is included in `docker-compose.yml` (`docker compose --profile kafka up`) with topic configuration in `application-service/src/main/resources/application.yml`.

---

## Business Rules & Assumed Priority

### Credit Rating Priority (when multiple rules match)

| Priority | Rule | Score | Notes |
|---|---|---|---|
| **1 (Highest)** | Existing bureau credit score found | Bureau score | Lookup by `(identityDocumentType, identityDocumentNumber)` |
| **2** | Existing credit cards ≥ 2 | **300** | Evaluated **before** salary rules so high-card-count applicants do not bypass directly to Platinum or drop to low-income review |
| **3** | Annual salary > $200,000 | **500** | Strictly greater than `$200,000` |
| **4** | Annual salary $50,000–$200,000 | **150** | Inclusive on both `$50,000` and `$200,000` |
| **5** | Annual salary < $50,000 | **50** | Strictly below `$50,000` |

> **Example overlap:** An applicant earning `$250,000` with `2` existing credit cards matches both `EXISTING_CARDS_GTE_2` (300) and `SALARY_GT_200K` (500). Priority 2 wins → Score **300** (**Gold**, **$20,000**). The API and UI display **all matched rules** alongside the **winning rule**.

### Decision Matrix

| Score | Decision | Credit Limit | Card Eligible |
|---|---|---|---|
| `500` | Platinum | `$40,000` | Yes |
| `300` | Gold | `$20,000` | Yes |
| `150` | Visa | `$10,000` | Yes |
| `50` | Request additional documents | `N/A` | No |
| *Any other score* | Manual review required | `N/A` | No |

---

## Project Structure

```text
credit-card-system/
├── pom.xml                        # Multi-module parent POM (Java 21, Spring Boot 3.5.9)
├── docker-compose.yml             # MySQL 8.0 + 6 services + optional Kafka profile
├── database/
│   ├── schema.sql                 # MySQL DDL for all 5 service databases
│   └── seed.sql                   # Pre-seeded fictional bureau credit scores
├── API_DOCUMENTATION.md           # Full REST endpoint reference & examples
├── api-gateway/                   # Port 8080 — Reverse proxy, CORS, health aggregator
├── customer-service/              # Port 8081 — controller, service, repository, entity, dto, exception
├── credit-rating-service/         # Port 8082 — Bureau lookup + functional ScoringRuleEngine + JUnit tests
├── decision-service/              # Port 8083 — DecisionRuleEngine + unexpected-score handling + JUnit tests
├── audit-service/                 # Port 8084 — Immutable audit log & summary streams
├── application-service/           # Port 8085 — Orchestrator + CardWorkflowService + JUnit tests
└── frontend/                      # React 19 + Vite SPA (4 pages)
```

---

## Local Setup Instructions

### Prerequisites
- **Java 21** (JDK)
- **Maven 3.9+**
- **Node.js 20+** and **npm**
- **MySQL 8.0** *(or use the built-in `demo` Spring profile with in-memory H2 in MySQL compatibility mode!)*

### 1. Build & Run All Unit Tests

```bash
mvn clean test
mvn clean package -DskipTests
```

### 2A. Option A — Run with MySQL 8.0 (Docker Compose)

```bash
mvn clean package -DskipTests
docker compose up -d
```

MySQL initializes automatically using `database/schema.sql` and `database/seed.sql`.

### 2B. Option B — Quick Demo Mode (No MySQL Installation Needed)

Start each microservice with `--spring.profiles.active=demo` (uses in-memory H2 in MySQL mode and auto-seeds demo bureau scores):

```bash
java -jar customer-service/target/customer-service-1.0.0.jar --spring.profiles.active=demo
java -jar credit-rating-service/target/credit-rating-service-1.0.0.jar --spring.profiles.active=demo
java -jar decision-service/target/decision-service-1.0.0.jar --spring.profiles.active=demo
java -jar audit-service/target/audit-service-1.0.0.jar --spring.profiles.active=demo
java -jar application-service/target/application-service-1.0.0.jar --spring.profiles.active=demo
java -jar api-gateway/target/api-gateway-1.0.0.jar
```

Verify everything is healthy at: `http://localhost:8080/api/gateway/health`

### 3. Start the React Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

---

## End-to-End Hackathon Demo Walkthrough

1. **Apply Now (`/`)** — Click the quick-fill chips to demonstrate every rule:
   - *Platinum (`$250k, 1 card`)* → Score **500**, **Platinum ($40,000)**.
   - *Overlap Rule (`$250k, 2 cards`)* → Both `EXISTING_CARDS_GTE_2` and `SALARY_GT_200K` match; Priority wins → Score **300**, **Gold ($20,000)**.
   - *Visa Boundary (`$50k, 0 cards`)* → Inclusive boundary → Score **150**, **Visa ($10,000)**.
   - *Request Docs (`$38k, 0 cards`)* → Score **50**, **Request additional documents (N/A)**.
   - *Existing Score (`DEMO-PASS-5001`)* → Overrides low `$42k` salary → Score **500**, **Platinum ($40,000)**.
   - *Unexpected Score (`DEMO-NID-9999`)* → Bureau score **720** → **Manual review required (N/A)**.
2. **Score & Decision (`/applications/:id/decision`)** — Highlight the score badge, `matchedRules` vs `appliedRule`, overlap priority policy table, and decision matrix.
3. **Application Status & Audit (`/applications`)** — Click **Audit Trail** to show `APPLICATION_SUBMITTED`, `CREDIT_SCORE_CALCULATED`, and `DECISION_MADE`. Use the **Underwriter Decision Override** panel to log a live `DECISION_CHANGED` event.
4. **Demo Card & PIN Workflow (`/applications/:id/card-workflow`)** — Step through `Issue Demo Card` → `Dispatch` → `Activate` → `Start First-Time PIN Stage` → `Complete PIN Setup (Demo Confirmation)`. Point out the nonfunctional reference ID (`DEMO-<TIER>-XXXX-REF`) and that no real PAN/CVV/PIN is collected or stored.
