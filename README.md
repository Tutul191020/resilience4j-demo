# Resilience4j Circuit Breaker Demo

> **Companion repo** for the Medium article: [Why Your App Keeps Crashing: Meet the Bouncer That Saves Distributed Systems](https://medium.com) *(replace with your post URL)*

A hands-on Spring Boot demo that lets you **see** Circuit Breaker state transitions (CLOSED → OPEN → HALF_OPEN), Retry, Fallback, Rate Limiter, Bulkhead, and Time Limiter in action — not just read about them.

## The Story in One Minute

Imagine a restaurant where the kitchen is overwhelmed. Instead of telling customers, every waiter keeps running back every 30 seconds asking "Is table 12 ready?" Soon every waiter is stuck at the kitchen door and nobody gets served.

That's a **cascading failure** in microservices:

```
Client → Order Service → Payment Service (slow) → Database
```

One sick dependency infects everything. **Resilience4j** gives you the patterns to stop that chain reaction.

## Architecture

```mermaid
flowchart LR
    Client --> OrderService
    OrderService --> RateLimiter
    RateLimiter --> Retry
    Retry --> CircuitBreaker
    CircuitBreaker --> TimeLimiter
    TimeLimiter --> PaymentService
    CircuitBreaker -->|OPEN| Fallback
    PaymentService -->|slow/fail| CircuitBreaker
```

| Service | Port | Role |
|---------|------|------|
| `order-service` | 8080 | Consumer — demonstrates all Resilience4j patterns |
| `payment-service` | 8081 | Downstream dependency with controllable failure modes |

## Circuit Breaker States

```mermaid
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN: failure/slow rate exceeds threshold
    OPEN --> HALF_OPEN: wait-duration expires
    HALF_OPEN --> CLOSED: trial calls succeed
    HALF_OPEN --> OPEN: trial calls fail
```

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+

### Run locally

**Terminal 1 — payment-service:**
```bash
cd payment-service
mvn spring-boot:run
```

**Terminal 2 — order-service:**
```bash
cd order-service
mvn spring-boot:run
```

**Terminal 3 — run the demo:**
```bash
chmod +x scripts/*.sh
./scripts/demo-circuit-breaker.sh
```

### Run with Docker

```bash
mvn clean package -DskipTests
docker compose up --build
```

## Demo Scripts

| Script | What it shows |
|--------|---------------|
| `scripts/demo-circuit-breaker.sh` | Trips breaker to OPEN, shows instant fallback, waits for HALF_OPEN recovery |
| `scripts/demo-retry.sh` | Transient failure recovery + rate limiter rejection |
| `scripts/reset-payment.sh` | Resets payment-service to HEALTHY mode |

## Patterns Demonstrated

| Pattern | Where | Purpose |
|---------|-------|---------|
| **Circuit Breaker** | `OrderService.placeOrder()` | Stop cascading failures — fail fast when dependency is sick |
| **Fallback** | `OrderService.paymentFallback()` | Return degraded response instead of hard error |
| **Retry** | `UserClient.getUser()` | Recover from transient network blips |
| **Retry + Circuit Breaker** | `PaymentClient.charge()` | Optimistic retries, then bodyguard steps in |
| **Cached Fallback** | `RecommendationService` | Return stale/popular items when primary fails |
| **Rate Limiter** | `SearchService.search()` | Protect your system from overload (5 req / 10s) |
| **Bulkhead** | `ImageProcessingService` | Isolate thread pools so one slow task can't consume everything |
| **Time Limiter** | `ReportService.generateReport()` | Refuse to wait forever (3s timeout) |
| **Idempotency Key** | `PaymentController` (payment-service) | Safe retries without double-charging |

## API Endpoints

### order-service (8080)

| Method | Path | Pattern |
|--------|------|---------|
| POST | `/api/orders` | Circuit Breaker + Fallback |
| POST | `/api/charges` | Retry + Circuit Breaker |
| GET | `/api/users/{id}` | Retry |
| GET | `/api/recommendations/{userId}` | Fallback with cache |
| POST | `/api/recommendations/demo/fail?enabled=true` | Toggle failure for demo |
| GET | `/api/search?q=...` | Rate Limiter |
| POST | `/api/images/process` | Bulkhead |
| GET | `/api/reports/{id}` | Time Limiter |
| GET | `/api/resilience/status` | Breaker states + metrics |
| GET | `/actuator/health` | Health including circuit breakers |

### payment-service (8081)

| Method | Path | Purpose |
|--------|------|---------|
| POST | `/api/payments` | Process payment (supports `Idempotency-Key` header) |
| GET | `/api/users/{id}` | User lookup (fails first 2 calls for retry demo) |
| POST | `/admin/mode` | Set mode: `HEALTHY`, `SLOW`, or `FAIL` |
| GET | `/admin/mode` | Current mode |

**Set failure mode:**
```bash
curl -X POST http://localhost:8081/admin/mode \
  -H "Content-Type: application/json" \
  -d '{"mode":"FAIL"}'
```

**Set slow mode (4s delay — triggers slow-call-rate threshold):**
```bash
curl -X POST http://localhost:8081/admin/mode \
  -H "Content-Type: application/json" \
  -d '{"mode":"SLOW","delayMs":4000}'
```

## Step-by-Step: Circuit Breaker Demo

1. **Start both services** and run `./scripts/demo-circuit-breaker.sh`
2. **CLOSED state** — first 3 orders succeed with `"status":"PAID"`
3. **Switch to FAIL mode** — payment-service returns 503
4. **Breaker trips OPEN** — after ~5 failures in the sliding window
5. **Instant fallback** — next order returns `"PAYMENT_SERVICE_UNAVAILABLE"` in milliseconds (no waiting)
6. **Check status:** `curl http://localhost:8080/api/resilience/status | jq`
7. **HALF_OPEN** — after 15s cooldown, trial calls are allowed
8. **Recovery** — reset to HEALTHY, successful order closes the breaker

Watch the order-service logs for state transition messages:
```
CircuitBreaker 'paymentService' transitioned from CLOSED to OPEN
CircuitBreaker 'paymentService' transitioned from OPEN to HALF_OPEN
CircuitBreaker 'paymentService' transitioned from HALF_OPEN to CLOSED
```

## Configuration

Circuit breaker settings are tuned for **fast demo** (not production) in `order-service/src/main/resources/application.yml`:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      paymentService:
        failure-rate-threshold: 50
        slow-call-rate-threshold: 80
        slow-call-duration-threshold: 2s
        minimum-number-of-calls: 5
        sliding-window-size: 10
        wait-duration-in-open-state: 15s
        permitted-number-of-calls-in-half-open-state: 3
```

## Project Structure

```
resilience4j-demo/
├── payment-service/          # Unreliable downstream (the "sick kitchen")
├── order-service/            # Resilience4j patterns (the "smart waiter")
├── scripts/                  # Automated demo scripts
├── docker-compose.yml
└── README.md
```

## Common Mistakes

- Adding `@Retry` to non-idempotent operations without an idempotency key
- Retrying business errors (404, 400) instead of only infrastructure errors
- Setting `failure-rate-threshold` without a sane `minimum-number-of-calls`
- Forgetting that **each retry attempt** counts toward the circuit breaker's window
- Adding `@CircuitBreaker` with no fallback — the user still sees an error, just faster
- Never actually testing the OPEN state in staging

## Tech Stack

- Java 17
- Spring Boot 3.3.4
- Resilience4j 2.4.0
- RestClient with explicit 5s connect/read timeouts

## Publishing to GitHub

```bash
git init
git add .
git commit -m "Initial commit: Resilience4j demo with circuit breaker, retry, and fallback"
git remote add origin git@github.com:<your-username>/resilience4j-demo.git
git push -u origin main
```

Suggested topics: `resilience4j`, `circuit-breaker`, `spring-boot`, `microservices`, `retry`, `fallback`

## License

MIT — see [LICENSE](LICENSE)
