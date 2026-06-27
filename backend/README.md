# Insurance Claim Processing & Fraud Detection – Backend

## Tech Stack
| Layer | Technology |
|---|---|
| API | Spring Boot 3.5, Java 21 |
| DB | PostgreSQL 16 |
| Cache | Redis 7 |
| ML | Python 3.11, FastAPI, scikit-learn |
| Auth | JWT (jjwt 0.12.6) |
| Docs | Springdoc OpenAPI (Swagger UI) |

---

## Modules Implemented
| Module | Status |
|---|---|
| Authentication & Authorization | ✅ |
| Policy Management | ✅ |
| Claim Management | ✅ |
| Document Management | ✅ |
| Fraud Detection Engine (ML + Rule-based) | ✅ |
| Approval Workflow | ✅ |
| Customer Portal APIs | ✅ |
| Analytics Dashboard | ✅ |
| Redis Caching | ✅ |
| Unit Tests | ✅ |

---

## Quick Start (Docker – Recommended)

```bash
# 1. Clone / unzip the project
cd insurance-backend

# 2. Build and start all services
docker compose up --build

# 3. Swagger UI
open http://localhost:8080/api/swagger-ui.html
```

---

## Manual Setup

### Prerequisites
- Java 21, Maven 3.9+
- PostgreSQL 16 running on localhost:5432
- Redis running on localhost:6379
- Python 3.11+ (for ML service)

### 1. Database
```sql
CREATE DATABASE insurance_db;
```

### 2. Spring Boot
```bash
cd insurance-backend
mvn clean install -DskipTests
mvn spring-boot:run
# API: http://localhost:8080/api
```

### 3. Python ML Service
```bash
cd python-ml
pip install -r requirements.txt
python models/train_model.py        # train once
uvicorn api.main:app --port 8000 --reload
# ML API: http://localhost:8000/docs
```

---

## Default Seed Users

| Email | Password | Role |
|---|---|---|
| admin@insurance.com | Admin123! | ADMIN |
| agent@insurance.com | Agent123! | AGENT |
| adjuster@insurance.com | Adjuster123! | ADJUSTER |
| customer@insurance.com | Customer123! | CUSTOMER |

---

## Key API Endpoints

### Auth
| Method | Path | Description |
|---|---|---|
| POST | /api/auth/login | Login → JWT tokens |
| POST | /api/auth/register | Register new user |
| POST | /api/auth/refresh | Refresh access token |
| GET | /api/auth/me | Get current profile |
| PUT | /api/auth/me | Update profile |
| PUT | /api/auth/me/password | Change password |

### Policies
| Method | Path | Description |
|---|---|---|
| POST | /api/policies | Create policy |
| GET | /api/policies | List all (admin/agent) |
| GET | /api/policies/my | My policies |
| GET | /api/policies/{id} | Get by ID |
| PUT | /api/policies/{id} | Update |
| PATCH | /api/policies/{id}/status | Change status |

### Claims
| Method | Path | Description |
|---|---|---|
| POST | /api/claims | Submit claim |
| GET | /api/claims | List all (admin/adjuster) |
| GET | /api/claims/my | My claims |
| GET | /api/claims/{id} | Get by ID |
| PATCH | /api/claims/{id}/status | Update status |
| PATCH | /api/claims/{id}/assign-adjuster | Assign adjuster |
| PATCH | /api/claims/{id}/approved-amount | Set approved amount |
| POST | /api/claims/{id}/notes | Add note |

### Documents
| Method | Path | Description |
|---|---|---|
| POST | /api/documents/claims/{id}/upload | Upload for claim |
| POST | /api/documents/policies/{id}/upload | Upload for policy |
| GET | /api/documents/claims/{id} | List claim docs |
| GET | /api/documents/{id}/download | Download file |
| PATCH | /api/documents/{id}/verify | Verify/reject doc |

### Fraud Detection
| Method | Path | Description |
|---|---|---|
| POST | /api/fraud/analyze/{claimId} | Trigger analysis |
| GET | /api/fraud/claims/{claimId} | Get fraud result |
| GET | /api/fraud/high-risk | High risk claims |
| GET | /api/fraud/pending-review | Pending manual review |
| POST | /api/fraud/{resultId}/review | Submit manual review |

### Approval Workflow
| Method | Path | Description |
|---|---|---|
| GET | /api/approval/claims/{id} | Get workflow for claim |
| GET | /api/approval/pending | All pending approvals |
| GET | /api/approval/my | My pending approvals |
| POST | /api/approval/{id}/process | APPROVE/REJECT/ESCALATE |
| PATCH | /api/approval/{id}/assign | Assign approver |

### Analytics
| Method | Path | Description |
|---|---|---|
| GET | /api/analytics/dashboard | Admin dashboard stats |
| GET | /api/analytics/dashboard/customer | Customer stats |
| GET | /api/analytics/claims?period=30d | Claims analytics |
| GET | /api/analytics/fraud | Fraud analytics |

### Customer Portal
| Method | Path | Description |
|---|---|---|
| GET | /api/portal/claims | My claims |
| GET | /api/portal/policies | My policies |
| GET | /api/portal/notifications | My notifications |
| GET | /api/portal/notifications/unread-count | Unread count |
| PATCH | /api/portal/notifications/{id}/read | Mark read |
| PATCH | /api/portal/notifications/read-all | Mark all read |

---

## Fraud Detection Logic

The system uses a two-layer approach:

1. **ML Model (Primary)** – GradientBoostingClassifier trained on claim features:
   - Claim-to-coverage ratio
   - Days since policy started
   - Days until policy expires
   - Customer claim history (12 months)
   - Policy type

2. **Rule-based fallback** – Activates when ML service is unavailable.

Risk levels: `LOW (<0.30)` → `MEDIUM (<0.60)` → `HIGH (<0.80)` → `CRITICAL (≥0.80)`

---

## Redis Caching Strategy
| Cache | TTL | Keys |
|---|---|---|
| `policies` | 30 min | policy ID |
| `claims` | 15 min | all entries |
| `users` | 60 min | user ID |
| `dashboard` | 5 min | admin-stats |
| `fraud` | 10 min | claim ID |

---

## Running Tests
```bash
mvn test
```
