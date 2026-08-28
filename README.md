# AI-Powered Phishing URL Detection System

A full-stack Spring Boot application that uses a trained machine learning model (Random Forest, via Tribuo) to classify submitted URLs as **SAFE** or **PHISHING**, based entirely on lexical/structural features extracted from the URL string. Built as a learning/portfolio project demonstrating Java, Spring Boot, REST API design, JPA/MySQL, applied ML, and rigorous experimentation.

---

## Table of Contents

1. [Problem Statement](#problem-statement)
2. [Key Features](#key-features)
3. [Architecture](#architecture)
4. [Technology Stack](#technology-stack)
5. [How the System Works](#how-the-system-works)
6. [ML Pipeline](#ml-pipeline)
7. [The 15 URL Features](#the-15-url-features)
8. [Model Evaluation](#model-evaluation)
9. [Why Random Forest Was Selected](#why-random-forest-was-selected)
10. [Dataset Bias Investigation](#dataset-bias-investigation)
11. [Tranco Augmentation Experiment](#tranco-augmentation-experiment)
12. [Why the Augmented Model Was Rejected](#why-the-augmented-model-was-rejected)
13. [Known Limitations](#known-limitations)
14. [Security Measures](#security-measures)
15. [REST API Endpoints](#rest-api-endpoints)
16. [Database Design](#database-design)
17. [Frontend / Dashboard](#frontend--dashboard)
18. [Project Structure](#project-structure)
19. [Local Setup](#local-setup)
20. [Docker Setup](#docker-setup)
21. [Environment Variables / Secrets](#environment-variables--secrets)
22. [Testing and Verification](#testing-and-verification)
23. [Future Improvements](#future-improvements)
24. [Resume / Project Highlights](#resume--project-highlights)

---

## Problem Statement

Phishing URLs are a common attack vector, and manual inspection doesn't scale. This project builds a lightweight, explainable classifier that scores a URL as SAFE or PHISHING using only the URL string itself — no page content is fetched or executed — based on structural and lexical patterns learned from a labeled dataset.

## Key Features

- **URL Scanner** — submit a URL, get a SAFE/PHISHING prediction with a confidence score
- **Feature Extraction** — 15 structural/lexical features computed per URL
- **Real ML Prediction** — a trained Random Forest model (Tribuo), not rule-based logic
- **Explanation** — human-readable reasons derived from the actual extracted features
- **Prediction History** — every scan persisted to MySQL, retrievable via API
- **Dashboard** — aggregate statistics (total scans, SAFE/PHISHING split, phishing rate), computed server-side
- **Dockerized** — full stack (app + MySQL) runs via `docker compose up`

## Architecture

```mermaid
flowchart TD
    A[Browser] --> B[REST Controller]
    B --> C[Service Layer - PredictionService]
    C --> D[FeatureExtractor]
    C --> E[MLPredictionService - Tribuo Random Forest]
    C --> F[ExplanationService]
    C --> G[PredictionHistoryRepository]
    G --> H[(MySQL)]
```

`PredictionService` orchestrates the full scan workflow:

validate URL format (controller)
→ extract 15 features (FeatureExtractor)
→ run ML inference (MLPredictionService)
→ generate explanation (ExplanationService)
→ persist to history (PredictionHistoryRepository)
→ return ScanResponse


Each service has a single responsibility: `FeatureExtractor` only extracts features, `MLPredictionService` only runs model inference, `ExplanationService` only derives human-readable reasons from features — none of them overlap.

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.0 |
| ML Library | Tribuo 4.3.2 |
| ML Model | Random Forest (CART-based ensemble) |
| Database | MySQL 8.0 |
| ORM | Spring Data JPA / Hibernate |
| Frontend | Plain HTML, CSS, JavaScript (no framework) |
| Build Tool | Maven |
| Containerization | Docker + Docker Compose |

## How the System Works

1. User submits a URL via the scanner page or `POST /api/scan`.
2. `ScanController` validates the request (non-blank, ≤2048 chars, must start with `http://`/`https://`, must parse as a valid URI).
3. `PredictionService` extracts 15 features from the URL string via `FeatureExtractor`.
4. The feature vector is passed to the trained Random Forest model (`MLPredictionService`) for inference — producing a `SAFE`/`PHISHING` label with a confidence score.
5. `ExplanationService` derives human-readable explanation bullets from the same feature values.
6. The scan (URL, prediction, confidence, all 15 features, timestamp) is persisted to MySQL.
7. The full result — prediction, confidence, features, explanation — is returned as JSON.

## ML Pipeline

- **Dataset:** [Kaggle — `sid321axn/malicious-urls-dataset`](https://www.kaggle.com/datasets/sid321axn/malicious-urls-dataset), filtered to `benign`/`phishing` classes only (the source dataset also contains `defacement`/`malware`, which were out of scope for this binary classifier).
- **Cleaning:** malformed/binary rows removed, deduplicated, classes balanced to 20,000 examples each (40,000 total).
- **Feature extraction:** all 15 features (below) computed per URL via a custom `FeatureExtractor`, with no dependency on live network access.
- **Training:** 80/20 train/test split (fixed seed for reproducibility). Three candidate algorithms trained and compared: Logistic Regression, Decision Tree (CART), Random Forest.
- **Model selection:** based on held-out test set metrics — see [Model Evaluation](#model-evaluation).
- **Integration:** the selected model is serialized and loaded from the Spring Boot app's classpath resources at startup, with inference running entirely in-process (Java/Tribuo — no external ML service call).

## The 15 URL Features

| # | Feature | Type | Description |
|---|---|---|---|
| 1 | `urlLength` | int | Total character count of the URL |
| 2 | `domainLength` | int | Character count of the host |
| 3 | `pathLength` | int | Character count of the URL path |
| 4 | `dotCount` | int | Count of `.` characters |
| 5 | `hyphenCount` | int | Count of `-` characters |
| 6 | `digitCount` | int | Count of digit characters |
| 7 | `specialCharCount` | int | Count of non-standard characters |
| 8 | `subdomainCount` | int | Number of subdomain labels beyond domain+TLD |
| 9 | `httpsPresent` | boolean | Whether the URL uses HTTPS |
| 10 | `ipAddressUsed` | boolean | Whether the host is a raw IP address |
| 11 | `atSymbolPresent` | boolean | Whether `@` appears in the URL |
| 12 | `suspiciousKeywordCount` | int | Count of phishing-associated keywords (e.g. "login", "verify") |
| 13 | `urlShortenerUsed` | boolean | Whether a known URL-shortening domain is used |
| 14 | `queryParamCount` | int | Number of query parameters |
| 15 | `suspiciousDomainPattern` | boolean | Heuristic flag for excessive hyphens/digits in the domain |

## Model Evaluation

Three candidate models were trained on identical data (same split, same seed) and evaluated on the same held-out test set (7,932 examples):

| Model | Accuracy | SAFE F1 | PHISHING F1 | Balanced Error Rate |
|---|---|---|---|---|
| Logistic Regression | 75.8% | 0.774 | 0.739 | 0.242 |
| Decision Tree (CART) | 87.3% | 0.875 | 0.872 | 0.127 |
| **Random Forest (selected)** | **88.1%** | **0.881** | **0.881** | **0.119** |

**Random Forest — full metrics:**

| Metric | Value |
|---|---|
| Accuracy | 88.1% |
| SAFE F1 | 0.881 |
| PHISHING F1 | 0.881 |
| Balanced Error Rate | 0.119 |
| False Negatives (missed phishing) | 471 |
| False Positives (safe flagged as phishing) | 472 |

## Why Random Forest Was Selected

Random Forest achieved the highest accuracy, the most balanced per-class F1 scores, the lowest balanced error rate, and — the metric prioritized for this project — the **fewest false negatives** among the three candidates. Missing a real phishing URL (false negative) is more costly than over-flagging a safe one (false positive), so minimizing false negatives was weighted over raw accuracy when comparing models. Logistic Regression underperformed because it is a linear model and cannot capture the non-linear interactions between URL features (e.g. hyphen count combined with digit count combined with HTTPS absence) that distinguish phishing URLs in this dataset.

## Dataset Bias Investigation

During integration testing (submitting real-world URLs like `google.com`), the model was found to consistently misclassify bare root-domain URLs as PHISHING with high confidence. Investigation traced this to a severe class imbalance in a single feature, `pathLength`, in the source dataset:

| Class | Count | Mean pathLength | Median | pathLength = 0 |
|---|---|---|---|---|
| SAFE | 19,810 | 31.30 | 25 | 14 (0.1%) |
| PHISHING | 19,846 | 18.48 | 13 | 4,506 (22.7%) |

**Root cause:** the dataset's SAFE examples were sourced predominantly from content-page crawls (articles, listings, profiles — all deep links), while a large share of PHISHING examples were freshly-registered malicious domains with little to no path structure. `pathLength = 0` is therefore a *dataset collection artifact*, not a genuine phishing signal — but the model learned it as one.

**Verified misclassifications (documented model limitation, not a success):**

| URL | Prediction | Confidence |
|---|---|---|
| `google.com` | PHISHING | 100% |
| `wikipedia.org` | PHISHING | 100% |
| `wikipedia.org/wiki/Machine_learning` | PHISHING | 73% |
| `debitcard.com.au/` | SAFE | 88% |

These are genuine, reproducible errors in the current production model, caused by the training data's bias — not a demonstration of correct behavior.

## Tranco Augmentation Experiment

To address the bias above, a data augmentation experiment was conducted:

- **Source:** [Tranco](https://tranco-list.eu/) top-domains list, **list ID `Q2XX4`**, retrieved 2026-08-11 — permanent citation: `https://tranco-list.eu/list/Q2XX4/1000000`.
- **Method:** top-ranked Tranco domains taken sequentially (not hand-picked), formatted as bare root-domain URLs, deduplicated against existing SAFE examples, and cross-checked against the existing PHISHING class to avoid label conflicts (76 domains — including `github.com`, `nasa.gov`, `mit.edu` — were found in the PHISHING class and correctly excluded, itself a notable data-quality finding in the source dataset).
- **Scale:** 2,000 new SAFE root-domain examples added (~4.8% of the resulting 42,000-row dataset), merged into the same pre-split pipeline (no manual placement into train or test, avoiding leakage).
- **Retraining:** identical hyperparameters and methodology as the original model — only the data changed.

## Why the Augmented Model Was Rejected

The augmented ("v2") model was evaluated against the same methodology and **regressed** on every key metric:

| Metric | Original | v2 (Augmented) | Change |
|---|---|---|---|
| Accuracy | 88.1% | 85.4% | −2.7 pts |
| SAFE Recall | 88.1% | 84.8% | −3.3 pts |
| PHISHING Recall | 88.1% | 86.0% | −1.4 pts (measured as −2.1 pts in evaluator output) |
| False Negatives | 471 | 561 | **+90 (worse)** |
| False Positives | 472 | 657 | +185 (worse) |
| Balanced Error Rate | 11.9% | 14.6% | +2.7 pts (worse) |

Critically, the four root-domain test predictions **did not improve** — `google.com` and `wikipedia.org` still returned PHISHING at 100% confidence even after augmentation. Analysis showed the added data shifted the `pathLength=0` slice from ~99.7% PHISHING to ~69% PHISHING/31% SAFE — a real shift, but insufficient to flip the ensemble's vote, since most trees in the Random Forest converge on similar splits for a strongly discriminative feature.

**Decision: the augmented model was rejected.** It did not fix the problem it was built to solve and measurably increased false negatives — the metric this project prioritizes. **The original Random Forest model remains the production model**, with this investigation documented as a known limitation rather than papered over.

## Known Limitations

- **Root-domain bias (unresolved):** the production model misclassifies bare root-domain URLs (no path) as PHISHING with high confidence, due to the training dataset bias described above.
- **Single dataset snapshot:** trained on one Kaggle dataset from a specific point in time; phishing patterns evolve, and periodic retraining on newer data would be needed for real-world use.
- **String-only analysis:** no live page content, redirect-chain, or DNS analysis — classification is based solely on the URL string.
- **~11.9% overall error rate** on held-out test data.
- **This is a portfolio/learning project, not a security-audited, production-ready system.**

## Security Measures

**Implemented:**

| Measure | Detail |
|---|---|
| Input validation | `@NotBlank`, `@Size(max=2048)`, HTTP/HTTPS scheme check, URI syntax validation |
| Request size limits | `server.tomcat.max-http-form-post-size=1MB` |
| Exception handling | `GlobalExceptionHandler` — specific handlers for validation/URL errors, generic fallback for unexpected exceptions (never leaks stack traces or internal class names) |
| SQL injection protection | Spring Data JPA / Hibernate parameterized queries throughout — no raw SQL or string concatenation anywhere in the codebase |
| Rate limiting | Custom filter, 20 requests/minute/IP on `/api/scan` |
| SSRF prevention | The application never fetches, visits, or executes the submitted URL — it is analyzed as a string only (verified via codebase inspection: no `HttpClient`/`RestTemplate`/`WebClient` usage) |
| Least-privilege database access | Dedicated `phishing_app` MySQL user — `SELECT/INSERT/UPDATE/DELETE` only, no `CREATE/DROP/ALTER` |
| Secrets management | Database password supplied via `DB_PASSWORD` environment variable, never hardcoded |
| Schema protection | `spring.jpa.hibernate.ddl-auto=validate` — the running application cannot alter the database schema |
| CORS | Not configured — frontend and API are same-origin, so no cross-origin requests occur; a separately-hosted frontend would require explicit configuration |

**Honest limitations:**

- The rate limiter is **in-memory and single-instance** — it resets on restart and does not coordinate across multiple app instances.
- **No HTTPS/TLS termination** is configured in this project; a real deployment would need a reverse proxy or load balancer handling TLS.
- Error logging uses `System.err`, not a structured logging framework (e.g. SLF4J with a real log aggregator) — sufficient for this project's scope, not production-grade observability.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/scan` | Submit a URL, receive prediction, confidence, features, and explanation |
| `GET` | `/api/history` | Retrieve paginated scan history (most recent first) |
| `GET` | `/api/dashboard/stats` | Retrieve aggregate statistics (total scans, SAFE/PHISHING counts, phishing percentage) |

**Example — `POST /api/scan`:**

```bash
curl -X POST http://localhost:8080/api/scan \
  -H "Content-Type: application/json" \
  -d '{"url": "https://example.com"}'
```

```json
{
  "url": "https://example.com",
  "prediction": "SAFE",
  "confidence": 91.0,
  "features": { "urlLength": 19, "domainLength": 11, "...": "..." },
  "explanation": ["No strongly suspicious indicators were found in this URL's structure."]
}
```

## Database Design

Single table, `prediction_history`, storing every scan performed:

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGINT` | Primary key, auto-increment |
| `url` | `VARCHAR(2048)` | The scanned URL |
| `prediction` | `ENUM('SAFE','PHISHING')` | Stored via `@Enumerated(EnumType.STRING)` |
| `confidence` | `DOUBLE` | Model confidence (0–100) |
| `scanned_at` | `DATETIME(6)` | Server-generated timestamp (`@PrePersist`) |
| *(15 columns)* | `INT` / `BIT` | One column per extracted feature |

Schema is created via `docker-init/01-schema.sql` for Docker deployments, and was manually created (as `root`) for local development — the application itself never has `CREATE`/`ALTER` privileges (`ddl-auto=validate`).

## Frontend / Dashboard

Plain HTML/CSS/JavaScript, no framework — two pages served as Spring Boot static resources:

- **`index.html`** — URL scanner: input field, loading state, color-coded SAFE/PHISHING verdict, confidence, extracted features grid, explanation list.
- **`dashboard.html`** — aggregate statistics: total scans, SAFE/PHISHING counts, phishing rate — fetched from `GET /api/dashboard/stats`, computed entirely server-side (no client-side aggregation).

## Project Structure

phishing-detector/
├── src/main/java/com/example/phishingdetector/
│ ├── controller/ # ScanController, HistoryController, DashboardController, HealthController
│ ├── service/ # PredictionService, MLPredictionService, ExplanationService, DashboardService
│ ├── feature/ # FeatureExtractor, UrlFeatures
│ ├── ml/ # UrlExampleConverter, PredictionResult, model training/eval tools
│ ├── entity/ # PredictionHistory, PredictionResult (enum)
│ ├── repository/ # PredictionHistoryRepository
│ ├── dto/ # ScanRequest, ScanResponse, PredictionHistoryResponse, DashboardStatsResponse
│ ├── exception/ # GlobalExceptionHandler, InvalidUrlException
│ ├── config/ # MlModelConfig, RateLimitFilter
│ └── tools/ # DatasetCleaner (offline data prep)
├── src/main/resources/
│ ├── models/random_forest.model
│ └── static/ (index.html, dashboard.html, css/, js/)
├── src/test/java/ # FeatureExtractorTest, ExplanationServiceTest, PredictionServiceTest, ScanControllerTest
├── dataset/ # urls_clean.csv, tranco_safe_augmented.csv (offline artifacts)
├── docker-init/01-schema.sql
├── Dockerfile
├── docker-compose.yml
├── MODEL_EVALUATION.md
└── pom.xml


## Local Setup

**Prerequisites:** Java 17, Maven, MySQL 8.0 running locally.

```bash
# 1. Create database and least-privilege user (as MySQL root)
mysql -u root -p
```

```sql
CREATE DATABASE phishing_detector CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'phishing_app'@'localhost' IDENTIFIED BY 'your_password_here';
GRANT SELECT, INSERT, UPDATE, DELETE ON phishing_detector.* TO 'phishing_app'@'localhost';
FLUSH PRIVILEGES;
```

```bash
# 2. Create the schema (application uses ddl-auto=validate, so this is required)
mysql -u root -p phishing_detector < docker-init/01-schema.sql

# 3. Set the database password and run
export DB_PASSWORD='your_password_here'
mvn clean spring-boot:run
```

The app will be available at `http://localhost:8080`.

## Docker Setup

**Prerequisites:** Docker, Docker Compose.

```bash
# 1. Create a .env file (do NOT commit this)
cat > .env << 'EOF'
MYSQL_ROOT_PASSWORD=your_root_password_here
DB_PASSWORD=your_app_password_here
EOF

# 2. Build and start the full stack
docker compose up --build
```

The app will be available at `http://localhost:8080`.

> **Note on first-run time:** in the tested environment, the **first** `docker compose up` on a fresh volume took approximately **20–25 minutes**, almost entirely spent in MySQL's own first-time initialization (this is standard MySQL container behavior, not specific to this app, and is environment-dependent — likely much faster on typical hardware/SSDs). **Subsequent starts are fast** (seconds), since the named `mysql_data` volume persists initialized data. The lengthy initialization only recurs after `docker compose down -v` (which wipes the volume).

```bash
# Stop the stack (keeps data)
docker compose down

# Stop and wipe all data (triggers full reinitialization next time)
docker compose down -v
```

## Environment Variables / Secrets

| Variable | Used By | Purpose |
|---|---|---|
| `DB_PASSWORD` | App (local & Docker) | MySQL password for the `phishing_app` user |
| `MYSQL_ROOT_PASSWORD` | Docker Compose (MySQL container only) | Root password for MySQL container initialization |

`application.properties` references `${DB_PASSWORD}` — no credentials are hardcoded in any committed file. `.env` (used by Docker Compose) is excluded via `.gitignore` and must never be committed.

## Testing and Verification

Automated test suite (JUnit 5 + Mockito + Spring `@WebMvcTest`), covering:

- **`FeatureExtractorTest`** — 14 tests verifying each of the 15 extracted features against known-correct values
- **`ExplanationServiceTest`** — 8 tests, one per explanation rule plus the no-indicators fallback
- **`PredictionServiceTest`** — 3 tests verifying orchestration (extraction → prediction → explanation → history persistence) using mocked dependencies
- **`ScanControllerTest`** — 5 tests covering the success path and all validation/error cases (blank URL, missing scheme, malformed URI, oversized input) via MockMvc
- **`PhishingDetectorApplicationTests`** — full Spring context load, real MySQL connection

All tests pass (`mvn test`). All REST endpoints, the rate limiter, and the full Docker Compose stack were also manually verified end-to-end via `curl` throughout development.

## Future Improvements

The following are **not implemented** and are documented here as legitimate next steps, not existing capabilities:

- A more representative training dataset (e.g., sourcing SAFE and PHISHING examples via a consistent collection methodology, to avoid the `pathLength` collection-artifact bias)
- Reduced model reliance on `pathLength` (e.g. feature reweighting or exclusion, informed by feature-importance analysis)
- Evaluation of additional models/hyperparameter configurations beyond the three tested
- Distributed rate limiting (e.g. Redis-backed) for multi-instance deployments
- Structured logging (e.g. SLF4J + a log aggregation platform) in place of `System.err`
- HTTPS/TLS termination for real deployment (e.g. via a reverse proxy)
- More extensive automated test coverage (e.g. `HistoryController`/`DashboardController` endpoint tests, integration tests against a real database)

## Resume / Project Highlights

See [`MODEL_EVALUATION.md`](./MODEL_EVALUATION.md) for the complete, dated record of all experiments referenced in this README, including the original evaluation, the dataset bias investigation, and the full Tranco augmentation results.

---

*This project was built as a learning/portfolio exercise and is not intended for production security use.*
