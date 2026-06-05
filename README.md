# Paysystem — Cyber Security Lab

Personal cybersecurity lab based on the **Payment Processing Platform** (paysystem) built during Intern Labs 7.0 at NurTelecom.

## Architecture

| Module | Description | Port |
|--------|-------------|------|
| `paysystem-admin-api` | Admin REST API, JWT auth, user/client/payment management | 8080 |
| `paysystem-aggregator-api` | Client-facing payment API, HTTP Basic auth, IP whitelist | 8081 |
| `paysystem-admin` | Vue.js frontend for admin panel | 5173 |
| `paysystem-core` | Shared entities, repositories, services | — |

**Stack:** Java 17, Spring Boot 3, Spring Security, PostgreSQL, Redis, Docker

## How to run

### Prerequisites
- Docker & Docker Compose
- Java 17+
- Maven 3.8+

### Quick start

```bash
# Clone the repo
git clone https://github.com/YOUR_USERNAME/paysystem-cyber-lab.git
cd paysystem-cyber-lab

# Start infrastructure
docker compose up -d postgres redis

# Run admin API
cd paysystem-api/paysystem-admin-api
mvn spring-boot:run

# Run aggregator API (separate terminal)
cd paysystem-api/paysystem-aggregator-api
mvn spring-boot:run
```

### Environment variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_URL` | PostgreSQL JDBC URL | — |
| `DB_USERNAME` | DB user | — |
| `DB_PASSWORD` | DB password | — |
| `REDIS_HOST` | Redis host | 35.239.153.35 (**hardcoded — VUL-003**) |
| `REDIS_PASSWORD` | Redis password | password (**weak — see VUL-003**) |

## Branches

| Branch | Description |
|--------|-------------|
| `vulnerable` | Original code with intentionally kept/introduced vulnerabilities |
| `fixed` | Patched version, one commit per vulnerability |

## Vulnerabilities overview

| ID | Class | Severity | File |
|----|-------|----------|------|
| VUL-001 | Hardcoded JWT secret | High | `application.properties` |
| VUL-002 | SMTP credentials in plaintext | Critical | `application.properties` |
| VUL-003 | Hardcoded Redis host + weak password | Medium | `application.properties` |
| VUL-004 | IP whitelist bypass via X-Forwarded-For spoofing | High | `IpWhitelistFilter.java` |
| VUL-005 | Rate limit bypass via X-Forwarded-For spoofing | High | `CustomAuthenticationFilter.java` / `RateLimitingFilter.java` |
| VUL-006 | IDOR — any admin user reads any payment | Medium | `PaymentManagementController.java` |

Full details: [PENTEST_REPORT.md](./PENTEST_REPORT.md)

## Ethical notice

All attacks demonstrated exclusively against this local lab environment. No external systems were tested.
