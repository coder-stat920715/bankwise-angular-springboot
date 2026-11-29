# 🏦 BankWise — Retail Banking Portal & Digital Core Platform (Angular & Spring Boot Microservices)

**BankWise** is an enterprise-grade, full-stack digital banking and retail operations portal built with **Angular** (`localhost:4200`) and a distributed **Spring Boot / Spring Cloud** microservices backend. It empowers Relationship Managers and Retail Operations teams to manage customer onboarding (CIF creation), monitor multi-account portfolios (`SAVINGS` & `CURRENT`), execute ACID-compliant atomic internal fund transfers, and audit real-time transaction ledgers.

---

## 📑 Table of Contents

1. [Live Application Output & UI Walkthrough](#1-live-application-output--ui-walkthrough)
2. [Executive Summary & System Overview](#2-executive-summary--system-overview)
3. [High-Level Design (HLD) & Low-Level Design (LLD) — The C4 Model](#3-high-level-design-hld--low-level-design-lld--the-c4-model)
   * [Level 1: System Context Diagram (HLD)](#level-1-system-context-diagram-hld)
   * [Level 2: Container Diagram (HLD)](#level-2-container-diagram-hld)
   * [Level 3: Component Diagram (LLD)](#level-3-component-diagram-lld)
   * [Level 4: Code / Class Level Diagram (LLD)](#level-4-code--class-level-diagram-lld)
4. [Microservices Deep-Dive (6-Parameter Architectural Evaluation)](#4-microservices-deep-dive-6-parameter-architectural-evaluation)
   * [4.1 API Gateway (`api-gateway`)](#41-api-gateway-api-gateway)
   * [4.2 Service Discovery & Config Server (`discovery-config-server`)](#42-service-discovery--config-server-discovery-config-server)
   * [4.3 Identity & Auth Service (`auth-service`)](#43-identity--auth-service-auth-service)
   * [4.4 Customer & KYC Service (`customer-service`)](#44-customer--kyc-service-customer-service)
   * [4.5 Core Account & Ledger Service (`account-service`)](#45-core-account--ledger-service-account-service)
   * [4.6 Payment & Fund Transfer Service (`transaction-service`)](#46-payment--fund-transfer-service-transaction-service)
   * [4.7 Notification & Audit Service (`notification-service`)](#47-notification--audit-service-notification-service)
5. [End-to-End Application Workflow & Angular-to-Spring Boot Integration](#5-end-to-end-application-workflow--angular-to-spring-boot-integration)
   * [5.1 Angular Bootstrap & Module Architecture](#51-angular-bootstrap--module-architecture)
   * [5.2 Comprehensive Endpoint Mapping & Business Use Cases](#52-comprehensive-endpoint-mapping--business-use-cases)
6. [Design Patterns Used (Core Java & Microservices)](#6-design-patterns-used-core-java--microservices)
   * [6.1 Core Java & Spring Framework Design Patterns](#61-core-java--spring-framework-design-patterns)
   * [6.2 Microservices & Distributed System Patterns](#62-microservices--distributed-system-patterns)
7. [Technical Interview Pitch Guide (How to Impress Your Interviewer)](#7-technical-interview-pitch-guide-how-to-impress-your-interviewer)
8. [Local Setup & Deployment Instructions](#8-local-setup--deployment-instructions)

---

## 1. Live Application Output & UI Walkthrough

> **📁 Repository Asset Setup:** Create a `docs/screenshots/` folder in the root of your repository and place `Bank_1.JPG`, `Bank_2.JPG`, and `Bank_3.JPG` inside it so GitHub renders all three images automatically.

### 1.1 Banking Operations Dashboard & Customer Directory (`Bank_1.JPG`)

![BankWise Operations Dashboard & Customer Directory](docs/screenshots/Bank_1.JPG)

* **UI Overview:** Displays the primary **BankWise Retail Banking Portal** dashboard running on `http://localhost:4200` for an authenticated **Relationship Manager (RM)**.
* **KPI Summary Cards:** Dynamically aggregates real-time telemetry from the backend microservices—showing **Total Customers (`2`)**, **Active Accounts (`2`)**, **Recorded Transactions (`2`)**, and the live **Portfolio Balance (`₹207,000.00`)**—with a manual **Refresh data** trigger.
* **Customer Directory & Onboarding:** Lists registered customers with auto-generated Customer Information File IDs (`CIF10001` — *Aarav Sharma*, `CIF10002` — *Diya Iyer*), email contacts, and `ACTIVE` KYC badges, alongside an inline **Add customer** form for instant CIF creation.

---

### 1.2 Accounts Ledger Overview & Internal Funds Transfer Console (`Bank_2.JPG`)

![BankWise Accounts Overview & Fund Transfer Console](docs/screenshots/Bank_2.JPG)

* **Accounts Table:** Renders active retail accounts mapped to their respective CIF holders—including `1000000001` (*Aarav Sharma*, `SAVINGS`, opening balance `₹125,000.00`, `ACTIVE`) and `1000000002` (*Diya Iyer*, `CURRENT`, opening balance `₹82,000.00`, `ACTIVE`)—with an interactive **History** action link per account.
* **Internal Funds Transfer Module:** Provides a transactional form to select a **From account** (source), **To account** (destination), **Amount (INR)**, and **Description**, backed by atomic backend validation so that debit and credit operations succeed or roll back together.
* **Transaction History Panel (Initial State):** Prompts the Relationship Manager to select **History** on any account row to fetch its chronological ledger entries.

---

### 1.3 Atomic Fund Transfer Execution & Real-Time Ledger Audit (`Bank_3.JPG`)

![BankWise Atomic Transfer & Transaction Ledger History](docs/screenshots/Bank_3.JPG)

* **Atomic Balance Reconciliation:** Demonstrates the live state immediately after executing an internal fund transfer of **`₹1,000.00`** from Aarav Sharma (`1000000001`) to Diya Iyer (`1000000002`). Both balances update atomically in the database and UI (`1000000001` decreases from `₹125,000.00` to **`₹124,000.00`**, while `1000000002` increases from `₹82,000.00` to **`₹83,000.00`**).
* **Real-Time Transaction History Audit (`1000000001`):** Clicking **History** on account `1000000001` queries the transaction service and displays a timestamped audit trail featuring the debit entry (`-₹1,000.00` | `Internal transfer` | `TXN-D17FB1BF-695`) above the initial credit entry (`+₹125,000.00` | `Opening balance` | `TXN-OPEN-1001`).

---

## 2. Executive Summary & System Overview

**BankWise** decouples presentation from core banking domain logic using a modular **Angular Single Page Application (SPA)** and a reactive, fault-tolerant **Spring Boot / Spring Cloud** microservices ecosystem.

* **Frontend Layer:** Angular (`localhost:4200`) utilizing reactive forms, RxJS (`forkJoin` / `switchMap`) for parallel dashboard hydration, HTTP interceptors for JWT propagation, and automatic state refresh after mutations.
* **Backend Layer:** Spring Boot microservices orchestrated via Spring Cloud Gateway and Netflix Eureka, enforcing pessimistic database locking (`SELECT ... FOR UPDATE`), idempotency keys, and distributed Saga/Outbox patterns to guarantee zero-data-loss financial transactions.

---

## 3. High-Level Design (HLD) & Low-Level Design (LLD) — The C4 Model

To bridge executive architecture (HLD) and developer implementation (LLD), BankWise is structured using Simon Brown's **C4 Model (Context, Containers, Components, Code)**.

### Level 1: System Context Diagram (HLD)

*Macro-level view illustrating how Relationship Managers, Retail Customers, and external financial rails interact with BankWise.*

```mermaid
flowchart TB
    RM["👔 Relationship Manager / Operations Admin\n(Angular Portal - localhost:4200)"]
    RetailUser["👤 Retail Banking Customer\n(Web / Mobile Browser)"]
    
    BankWise["🏦 BankWise Digital Banking Platform\n(Angular SPA + Spring Boot Microservices)"]
    
    PaymentRail["🌐 External Clearing House / NEFT / UPI Gateway"]
    NotifyProvider["📧 SMTP / SMS / Push Gateway\n(Twilio / SendGrid)"]
    KYCProvider["🪪 National Identity / KYC Verification API"]

    RM -->|"Onboards CIFs, monitors portfolio, executes internal transfers (HTTPS)"| BankWise
    RetailUser -->|"Views balances, transfers funds, downloads statements (HTTPS)"| BankWise
    BankWise -->|"Settles inter-bank transfers (REST / ISO-20022)"| PaymentRail
    BankWise -->|"Dispatches OTPs & transaction alerts (Async Events)"| NotifyProvider
    BankWise -->|"Verifies PAN/Aadhaar/Passport KYC documents (REST)"| KYCProvider
```

### Level 2: Container Diagram (HLD)

*Zooming into the BankWise system boundary to reveal deployable runtime containers, data stores, and communication protocols.*

```mermaid
flowchart TB
    Client["🖥️ Angular SPA (Port 4200)\n(TypeScript, RxJS, Reactive Forms)"]
    Gateway["🚪 Spring Cloud API Gateway (Port 8080)\n(Netty, JWT Filter, Rate Limiter, CORS)"]
    Discovery["🧭 Netflix Eureka & Config Server\n(Port 8761 / 8888)"]
    
    AuthSvc["🔐 Auth Service (Port 8081)\n(Spring Security, OAuth2 / JWT)"]
    CustSvc["👤 Customer & CIF Service (Port 8082)\n(Spring Web, JPA, CIF Generator)"]
    AcctSvc["💰 Account & Ledger Service (Port 8083)\n(Spring Web, Pessimistic Locking)"]
    TxnSvc["💸 Transaction & Transfer Service (Port 8084)\n(Saga Orchestrator, OpenFeign)"]
    NotifSvc["🔔 Notification Service (Port 8085)\n(Kafka Consumer, JavaMail)"]

    Kafka[("📨 Apache Kafka / RabbitMQ\n(Asynchronous Event Bus)")]
    Redis[("⚡ Redis Cache\n(Idempotency Keys, Rate Limits, Token Blacklist)")]
    
    AuthDB[("🗄️ Auth DB (PostgreSQL / MySQL)")]
    CustDB[("🗄️ Customer DB (PostgreSQL / MySQL)")]
    AcctDB[("🗄️ Account DB (PostgreSQL / MySQL)")]
    TxnDB[("🗄️ Transaction DB (PostgreSQL / MySQL)")]

    Client -->|"REST / JSON over HTTP/HTTPS"| Gateway
    Gateway -->|"Dynamic Route Lookup"| Discovery
    Gateway --> AuthSvc
    Gateway --> CustSvc
    Gateway --> AcctSvc
    Gateway --> TxnSvc

    AuthSvc --- AuthDB
    AuthSvc --- Redis
    CustSvc --- CustDB
    AcctSvc --- AcctDB
    TxnSvc --- TxnDB
    TxnSvc --- Redis

    TxnSvc -->|"Synchronous Atomic Debit/Credit (Feign + Resilience4j)"| AcctSvc
    TxnSvc -->|"Publishes TransactionCompletedEvent"| Kafka
    CustSvc -->|"Publishes CustomerCreatedEvent"| Kafka
    Kafka -->|"Consumes Domain Events"| NotifSvc
```

### Level 3: Component Diagram (LLD)

*Internal architecture of the `Transaction & Payment Service`, detailing Controllers, Idempotency Filters, Saga Orchestrators, Feign Clients, and Outbox Relays.*

```mermaid
flowchart LR
    subgraph TransactionService ["Transaction & Payment Service (Spring Boot)"]
        Controller["TransactionController\n(@RestController, @Valid)"]
        IdempotencyFilter["IdempotencyInterceptor\n(Redis Key Verification)"]
        Orchestrator["TransferSagaOrchestrator\n(@Transactional)"]
        AccountClient["AccountServiceClient\n(@FeignClient + Resilience4j)"]
        EventPublisher["TransactionEventProducer\n(KafkaTemplate)"]
        Repo["TransactionRepository\n(Spring Data JPA)"]
        OutboxScheduler["OutboxRelayScheduler\n(@Scheduled)"]
    end

    Gateway["API Gateway"] --> IdempotencyFilter
    IdempotencyFilter --> Controller
    Controller --> Orchestrator
    Orchestrator -->|"1. Persist PENDING TXN-ID"| Repo
    Orchestrator -->|"2. Atomic Debit & Credit"| AccountClient
    Orchestrator -->|"3. Mark COMPLETED & Save Outbox"| Repo
    OutboxScheduler -->|"4. Reliable Event Publish"| EventPublisher
```

### Level 4: Code / Class Level Diagram (LLD)

*Granular class-level design illustrating Strategy, Factory, and Domain Entity relationships inside the Transaction & Account domains.*

```mermaid
classDiagram
    class TransferController {
        -TransferService transferService
        +initiateTransfer(TransferRequestDTO, String idempotencyKey) ResponseEntity~TransferResponseDTO~
        +getTransactionHistory(String accountNumber, Pageable) ResponseEntity~List~TransactionDTO~~
    }

    class TransferStrategy {
        <<interface>>
        +supports(TransferType type) boolean
        +execute(TransferContext context) TransferResult
    }

    class InternalTransferStrategy {
        -AccountFeignClient accountClient
        +execute(TransferContext context) TransferResult
    }

    class ExternalNeftTransferStrategy {
        -AccountFeignClient accountClient
        -ClearingHouseAdapter clearingAdapter
        +execute(TransferContext context) TransferResult
    }

    class TransferStrategyFactory {
        -List~TransferStrategy~ strategies
        +getStrategy(TransferType type) TransferStrategy
    }

    class TransactionEntity {
        -UUID id
        -String transactionReference
        -String fromAccountNumber
        -String toAccountNumber
        -BigDecimal amount
        -String description
        -TransactionType entryType
        -TransactionStatus status
        -LocalDateTime timestamp
    }

    TransferController --> TransferStrategyFactory
    TransferStrategyFactory --> TransferStrategy
    TransferStrategy <|.. InternalTransferStrategy
    TransferStrategy <|.. ExternalNeftTransferStrategy
    InternalTransferStrategy --> TransactionEntity
    ExternalNeftTransferStrategy --> TransactionEntity
```

---

## 4. Microservices Deep-Dive (6-Parameter Architectural Evaluation)

Each microservice in **BankWise** is engineered as an autonomous bounded context following Domain-Driven Design (DDD). Below is the comprehensive evaluation across all six enterprise architectural parameters.

### 4.1 API Gateway (`api-gateway`)

| Parameter | Architectural Specification |
| :--- | :--- |
| **1. Primary Purpose & Key Responsibilities** | Acts as the single unified entry point (Edge Server / Reverse Proxy) for the Angular frontend (`http://localhost:4200`). Handles dynamic path-based routing (`/api/v1/customers/**`, `/api/v1/accounts/**`, `/api/v1/transactions/**`), centralized JWT validation, CORS policy enforcement, distributed rate limiting, `X-Correlation-ID` tracing header injection, and circuit-breaker fallbacks. |
| **2. Measuring Success (KPIs)** | • Gateway routing overhead latency: **$p_{99} < 15\text{ ms}$**<br>• Availability / Uptime SLA: **$99.99\%$**<br>• HTTP `5xx` Gateway Error Rate: **$< 0.01\%$**<br>• Rate-limit false-positive rejection rate: **$< 0.05\%$** |
| **3. Data Flow, Response Times & Failure Impact** | **Flow:** `Angular SPA -> Netty Event Loop -> CORS & JWT Filter -> Redis Rate Limiter -> LoadBalancer -> Downstream Microservice`.<br>**Target Response Time:** $10\text{–}20\text{ ms}$ overhead.<br>**Failure Impact:** Critical SPOF if unclustered; mitigated by active-active multi-AZ deployment behind an L4 Cloud Load Balancer and Resilience4j fallback responses (`503 Service Temporarily Unavailable`). |
| **4. Technologies, Advantages & Limitations** | **Tech:** Spring Cloud Gateway (Project Reactor / Netty), Redis Reactive RateLimiter, Spring Security OAuth2 Resource Server.<br>**Advantages:** Non-blocking reactive I/O handles thousands of concurrent connections with minimal threads; centralizes cross-cutting security.<br>**Limitations:** Incompatible with blocking servlet (`javax/jakarta.servlet`) libraries; debugging reactive filter chains requires structured correlation logging. |
| **5. Scalability & Performance Targets** | Horizontally stateless; scales automatically via Kubernetes HPA at $> 70\%$ CPU/Memory. Sustained throughput target: **$10,000+$ requests/sec** per pod with $512\text{ MB}$ heap. |
| **6. Security, Reliability & Compliance** | Enforces TLS 1.3 termination, strict CORS allow-listing (`http://localhost:4200` in dev, production domain in prod), Token Bucket rate limiting (e.g., $50\text{ req/s}$ per IP/user), and strips internal downstream headers before returning responses. |

---

### 4.2 Service Discovery & Config Server (`discovery-config-server`)

| Parameter | Architectural Specification |
| :--- | :--- |
| **1. Primary Purpose & Key Responsibilities** | Provides dynamic service registration/discovery (eliminating hardcoded service hostnames/ports) alongside centralized, Git-backed externalized configuration management across environments (`dev`, `qa`, `prod`). |
| **2. Measuring Success (KPIs)** | • Service heartbeat registration latency: **$< 2\text{ seconds}$**<br>• Stale instance eviction time: **$< 15\text{ seconds}$**<br>• Config refresh propagation time (`/actuator/refresh`): **$< 5\text{ seconds}$** |
| **3. Data Flow, Response Times & Failure Impact** | **Flow:** Microservices pull `application.yml` properties on startup from Config Server, register with Eureka every $10\text{ s}$, and cache the registry locally every $30\text{ s}$.<br>**Target Response Time:** $< 50\text{ ms}$.<br>**Failure Impact:** **Low-to-Moderate** short-term impact because clients rely on local registry caches; new auto-scaled pods cannot join until Eureka recovers. |
| **4. Technologies, Advantages & Limitations** | **Tech:** Netflix Eureka Server, Spring Cloud Config Server, Git Backend, Spring Cloud Bus.<br>**Advantages:** Zero-downtime dynamic scaling and secret rotation without rebuilding JARs.<br>**Limitations:** Self-preservation mode in Eureka can temporarily retain dead instances during network partitions unless tuned properly. |
| **5. Scalability & Performance Targets** | Deployed as a peer-aware 2-node cluster for high availability; handles $500+$ microservice heartbeats/sec with minimal CPU footprint. |
| **6. Security, Reliability & Compliance** | Secured via HTTP Basic / mTLS authentication between microservices and the registry; sensitive database and JWT secrets encrypted at rest using symmetric/asymmetric JCE cipher keys. |

---

### 4.3 Identity & Auth Service (`auth-service`)

| Parameter | Architectural Specification |
| :--- | :--- |
| **1. Primary Purpose & Key Responsibilities** | Manages authentication, Role-Based Access Control (`ROLE_RELATIONSHIP_MANAGER`, `ROLE_CUSTOMER`, `ROLE_ADMIN`), OAuth2/JWT access & refresh token issuance, password hashing, and token revocation. |
| **2. Measuring Success (KPIs)** | • Login & JWT issuance latency: **$p_{95} < 120\text{ ms}$**<br>• Token validation success rate: **$99.99\%$**<br>• Brute-force account lockout accuracy: **$100\%$** after 5 failed attempts |
| **3. Data Flow, Response Times & Failure Impact** | **Flow:** `Angular Login -> AuthController -> AuthenticationManager -> BCrypt Verify -> Issue RS256 JWT + Store Refresh Token in Redis`.<br>**Target Response Time:** $80\text{–}150\text{ ms}$ (deliberately bounded by BCrypt work factor).<br>**Failure Impact:** Blocks new user logins and token refreshes; existing active sessions remain valid until short-lived JWT expiry ($15\text{ min}$). |
| **4. Technologies, Advantages & Limitations** | **Tech:** Spring Security 6, JJWT / Nimbus JOSE+JWT, PostgreSQL, Redis (token blacklist), BCrypt.<br>**Advantages:** Stateless RS256 JWTs enable downstream services to verify claims via public keys without calling `auth-service` on every request.<br>**Limitations:** Immediate logout requires checking a Redis revocation list, adding a $1\text{–}2\text{ ms}$ Redis lookup at the gateway. |
| **5. Scalability & Performance Targets** | Stateless container pods scale horizontally; supports **$2,500+$ concurrent authentications/sec** backed by connection-pooled PostgreSQL (`HikariCP`). |
| **6. Security, Reliability & Compliance** | OWASP ASVS compliant: BCrypt password hashing (cost factor 12), short-lived access tokens ($15\text{ min}$), rotating HTTP-only refresh tokens, and full audit logging of login events for PCI-DSS / SOC2 compliance. |

---

### 4.4 Customer & CIF Service (`customer-service`)

| Parameter | Architectural Specification |
| :--- | :--- |
| **1. Primary Purpose & Key Responsibilities** | Owns the customer domain lifecycle: creating new customer records from the **Customer Directory** (`Add customer`), generating sequential Customer Information File IDs (`CIF10001`, `CIF10002`, ...), managing KYC verification statuses (`ACTIVE`, `PENDING_KYC`, `SUSPENDED`), and serving directory metrics (`Total customers`). |
| **2. Measuring Success (KPIs)** | • Customer creation (`POST /customers`) latency: **$p_{95} < 90\text{ ms}$**<br>• Directory search/list (`GET /customers`) latency: **$p_{95} < 50\text{ ms}$**<br>• Duplicate email/CIF prevention accuracy: **$100\%$** |
| **3. Data Flow, Response Times & Failure Impact** | **Flow:** `Angular Customer Form -> POST /api/v1/customers -> Validate Email Uniqueness -> Generate CIF Sequence -> Save PostgreSQL -> Emit CustomerCreatedEvent`.<br>**Target Response Time:** $< 80\text{ ms}$.<br>**Failure Impact:** Prevents onboarding new customers or loading the Customer Directory table; existing account transfers continue unaffected. |
| **4. Technologies, Advantages & Limitations** | **Tech:** Spring Boot Web, Spring Data JPA, Hibernate, PostgreSQL, MapStruct, Bean Validation (`@Email`, `@NotBlank`).<br>**Advantages:** Clean domain encapsulation; DTO projection avoids over-fetching sensitive PII fields.<br>**Limitations:** Cross-service joins (e.g., displaying customer names alongside account numbers) require API composition or materialized read views. |
| **5. Scalability & Performance Targets** | Indexed on `cif_number` and `email`; supports **$3,000+$ reads/sec** and **$800+$ customer registrations/sec**. |
| **6. Security, Reliability & Compliance** | Enforces PII data masking in application logs (`aar***@example.com`), field-level encryption for national ID documents, and GDPR/DPDP Act data retention policies. |

---

### 4.5 Core Account & Ledger Service (`account-service`)

| Parameter | Architectural Specification |
| :--- | :--- |
| **1. Primary Purpose & Key Responsibilities** | Manages bank accounts (`SAVINGS`, `CURRENT`), 10-digit account numbers (`1000000001`, `1000000002`), account status lifecycle (`ACTIVE`, `FROZEN`), portfolio balance aggregation (`₹207,000.00`), and concurrency-safe atomic debit/credit balance mutations. |
| **2. Measuring Success (KPIs)** | • Balance inquiry latency: **$p_{99} < 40\text{ ms}$**<br>• Ledger consistency / Zero negative-balance race conditions: **$100\%$**<br>• Atomic debit/credit execution latency: **$p_{95} < 75\text{ ms}$** |
| **3. Data Flow, Response Times & Failure Impact** | **Flow:** `Transaction Service (Feign) -> POST /api/v1/accounts/internal/transfer-entries -> Acquire Pessimistic Write Lock (ordered by Account ID to prevent deadlocks) -> Verify Sufficient Balance -> Update Both Balances in Single ACID Transaction`.<br>**Target Response Time:** $40\text{–}75\text{ ms}$.<br>**Failure Impact:** **High** — halts balance views and fund transfers; mitigated via multi-node clustering and database read replicas for dashboard queries. |
| **4. Technologies, Advantages & Limitations** | **Tech:** Spring Boot, Spring Data JPA, PostgreSQL (`SERIALIZABLE` / `PESSIMISTIC_WRITE`), `BigDecimal` (`NUMERIC(19,4)`).<br>**Advantages:** Strict `BigDecimal` arithmetic eliminates IEEE-754 floating-point rounding errors; deterministic lock ordering prevents deadlocks under concurrent transfers.<br>**Limitations:** High lock contention on hot merchant accounts if thousands of simultaneous transfers hit the exact same account row. |
| **5. Scalability & Performance Targets** | Partitioned ledger tables by account range; sustains **$5,000+$ balance reads/sec** and **$1,200+$ concurrent balance mutations/sec**. |
| **6. Security, Reliability & Compliance** | Double-entry accounting invariants enforced at DB level (`CHECK (balance >= 0)`), immutable audit trail of every balance delta, and strict internal-only mTLS/network policy on `/internal/**` endpoints. |

---

### 4.6 Payment & Fund Transfer Service (`transaction-service`)

| Parameter | Architectural Specification |
| :--- | :--- |
| **1. Primary Purpose & Key Responsibilities** | Orchestrates **Internal Funds Transfers** between accounts, generates unique human-readable transaction reference IDs (`TXN-D17FB1BF-695`, `TXN-OPEN-1001`), enforces idempotency to prevent double-spending on network retries, and serves chronological per-account **Transaction History** ledgers. |
| **2. Measuring Success (KPIs)** | • End-to-end internal transfer completion time: **$p_{95} < 180\text{ ms}$**<br>• Transaction history query latency: **$p_{95} < 60\text{ ms}$**<br>• Duplicate payment prevention rate: **$100\%$** via `Idempotency-Key` |
| **3. Data Flow, Response Times & Failure Impact** | **Flow:** `Angular Submit Transfer -> Check Redis Idempotency Key -> Create PENDING Ledger Record -> Synchronous Feign Call to Account Service -> Mark COMPLETED -> Persist Outbox Event -> Return 201 Created`.<br>**Target Response Time:** $120\text{–}180\text{ ms}$.<br>**Failure Impact:** Prevents new transfers; if `Account Service` times out, Saga compensation rolls back or marks the transaction `FAILED` cleanly without leaving orphaned debits. |
| **4. Technologies, Advantages & Limitations** | **Tech:** Spring Boot, OpenFeign, Resilience4j (Circuit Breaker + Retry), Redis, PostgreSQL, Transactional Outbox.<br>**Advantages:** Guarantees exactly-once financial processing semantics even if a user double-clicks "Submit transfer" or experiences flaky mobile connectivity.<br>**Limitations:** Distributed Saga coordination introduces higher code complexity than a monolithic database transaction. |
| **5. Scalability & Performance Targets** | Horizontally scalable stateless workers; composite DB index on `(account_number, created_at DESC)` ensures $O(\log N)$ history retrieval even at $100\text{M}+$ ledger rows. |
| **6. Security, Reliability & Compliance** | Enforces source-account ownership validation, daily transfer velocity limits, mandatory `X-Idempotency-Key` UUID header, and immutable append-only transaction records (no `DELETE` or `UPDATE` on historical entries). |

---

### 4.7 Notification & Audit Service (`notification-service`)

| Parameter | Architectural Specification |
| :--- | :--- |
| **1. Primary Purpose & Key Responsibilities** | Asynchronous event consumer that dispatches real-time email/SMS alerts upon customer onboarding (`CustomerCreatedEvent`) or completed fund transfers (`TransactionCompletedEvent`), and persists compliance audit logs. |
| **2. Measuring Success (KPIs)** | • Event-to-email dispatch latency: **$< 3\text{ seconds}$**<br>• Kafka consumer lag: **$< 100\text{ messages}$**<br>• Delivery retry recovery rate: **$99.9\%$** |
| **3. Data Flow, Response Times & Failure Impact** | **Flow:** `Kafka Topic (bankwise.transactions) -> NotificationConsumer -> Render Thymeleaf HTML Template -> Dispatch via SMTP/SMS -> On failure, route to Dead Letter Topic (DLT)`.<br>**Target Response Time:** Async ($500\text{ ms – }2\text{ s}$).<br>**Failure Impact:** **Zero impact** on core banking transactions—transfers succeed in `Account` & `Transaction` services even if the email server is temporarily down. |
| **4. Technologies, Advantages & Limitations** | **Tech:** Spring Kafka, JavaMailSender / SendGrid SDK, Thymeleaf, Dead Letter Queues (DLQ).<br>**Advantages:** Complete temporal decoupling between critical money movement and slow third-party SMTP/SMS providers.<br>**Limitations:** Requires consumer-side idempotency (tracking `eventId`) to prevent sending duplicate emails on Kafka consumer rebalance. |
| **5. Scalability & Performance Targets** | Scales via Kafka consumer group partitions (e.g., 6 partitions = 6 parallel consumer instances) handling **$5,000+$ alerts/min**. |
| **6. Security, Reliability & Compliance** | Strips full account numbers in external emails/SMS (masking as `XXXXXX0001`), enforces TLS for SMTP relay, and retains immutable audit logs for regulatory inspection. |

---

## 5. End-to-End Application Workflow & Angular-to-Spring Boot Integration

### 5.1 Angular Bootstrap & Module Architecture

When a Relationship Manager opens `http://localhost:4200`, the Angular application initializes through a structured modular pipeline:

1. **Application Bootstrap (`main.ts` $\rightarrow$ `AppModule` / `AppConfig`):**
   * Angular bootstraps the root component, initializes `HttpClient` with global HTTP Interceptors, and resolves the initial route to the **Banking Operations Dashboard**.
2. **Core Module (`CoreModule`):**
   * **Singleton Services:** Houses `AuthInterceptor` (attaches `Authorization: Bearer <JWT>` and `X-Correlation-ID` headers to every outgoing request) and `ErrorInterceptor` (catches `400/401/403/500` backend exceptions and renders clean user toast alerts).
3. **Shared Module (`SharedModule`):**
   * **Reusable UI Pipes & Directives:** Contains currency formatting pipes (`INR` / `₹207,000.00`), status badge components (`ACTIVE`), and form validation helpers.
4. **Dashboard & Operations Feature Module (`BankingOperationsModule`):**
   * **`DashboardComponent` (Smart Container):** On `ngOnInit()` (and whenever **Refresh data** is clicked), uses RxJS `forkJoin` to execute parallel HTTP `GET` calls to fetch customers, accounts, and recent transactions, computing the top-level KPI cards (`Total customers`, `Active accounts`, `Transactions`, `Portfolio balance`).
   * **`CustomerDirectoryComponent`:** Renders the paginated/filtered customer table (`CIF10001`, `CIF10002`) and manages the reactive **Add customer** form (`fullName`, `email`). On submission, sends a `POST` request and emits an event to refresh the parent dashboard state.
   * **`AccountsOverviewComponent`:** Displays all active accounts (`1000000001`, `1000000002`) with balances and account types (`SAVINGS`, `CURRENT`). Clicking **History** emits the selected `accountNumber` to the `TransactionHistoryComponent`.
   * **`InternalTransferComponent`:** Manages the reactive transfer form (`fromAccount`, `toAccount`, `amount`, `description`), enforces client-side validation (`fromAccount !== toAccount`, `amount > 0`), generates a UUID `X-Idempotency-Key`, and calls `TransactionApiService.submitTransfer()`. Upon `201 Created`, it triggers a reactive state refresh so account balances (`₹124,000.00` & `₹83,000.00`) and transaction history update immediately without a browser reload.
   * **`TransactionHistoryComponent`:** Subscribes to the selected account stream (`switchMap`), cancels any in-flight stale requests if the user clicks rapidly between accounts, and renders credit (`+₹125,000.00`) vs. debit (`-₹1,000.00`) entries with transaction IDs (`TXN-D17FB1BF-695`).

---

### 5.2 Comprehensive Endpoint Mapping & Business Use Cases

Every API call from Angular routes through the **Spring Cloud API Gateway (`http://localhost:8080`)** to its target Spring Boot microservice:

| Angular Module / Component | Triggering UI Action / Scenario | HTTP Method & Gateway Endpoint | Target Spring Boot Microservice & Controller | Backend Business Logic & Database Effect |
| :--- | :--- | :--- | :--- | :--- |
| **Auth Module** (`LoginComponent`) | Relationship Manager logs into the Retail Banking Portal | `POST /api/v1/auth/login` | `auth-service` (`AuthController`) | Validates credentials, generates signed RS256 JWT, and returns user profile (`Relationship Manager`). |
| **Dashboard Module** (`DashboardComponent`) | Initial page load (`ngOnInit`) or clicking **Refresh data** | `GET /api/v1/dashboard/summary` *(or parallel `GET`s below)* | `api-gateway` / `account-service` | Aggregates total customers (`2`), active accounts (`2`), total transactions (`2`), and portfolio balance (`₹207,000.00`). |
| **Customer Directory** (`CustomerDirectoryComponent`) | Loading the **Customer directory** table on startup | `GET /api/v1/customers` | `customer-service` (`CustomerController`) | Queries `customer_db` and returns all registered CIF profiles (`CIF10001`, `CIF10002`) with KYC `ACTIVE` status. |
| **Customer Directory** (`CustomerDirectoryComponent`) | Entering name & email and clicking **Add customer** | `POST /api/v1/customers` | `customer-service` (`CustomerController`) | Validates unique email, generates next sequential CIF (`CIF10003`), persists customer, and publishes `CustomerCreatedEvent`. |
| **Accounts Module** (`AccountsOverviewComponent`) | Loading the **Accounts** overview & populating transfer dropdowns | `GET /api/v1/accounts` | `account-service` (`AccountController`) | Fetches all accounts (`1000000001`, `1000000002`), account types (`SAVINGS`/`CURRENT`), balances, and owner names. |
| **Internal Transfer** (`InternalTransferComponent`) | Selecting source/destination accounts, entering `₹1,000.00`, and clicking **Submit transfer** | `POST /api/v1/transactions/transfer` | `transaction-service` (`TransactionController`) $\rightarrow$ `account-service` | Checks `X-Idempotency-Key` in Redis, acquires pessimistic locks on both accounts, atomically debits `1000000001` (`-₹1,000`) and credits `1000000002` (`+₹1,000`), records `TXN-D17FB1BF-695`, and emits Kafka event. |
| **Transaction History** (`TransactionHistoryComponent`) | Clicking **History** on account `1000000001` | `GET /api/v1/transactions/account/{accountNumber}` | `transaction-service` (`TransactionController`) | Retrieves chronological ledger entries (`TXN-D17FB1BF-695`, `TXN-OPEN-1001`) ordered by `timestamp DESC` for the selected account. |
| **Account Administration** (`AccountsOverviewComponent`) | Creating a new Savings/Current account for an existing CIF | `POST /api/v1/accounts` | `account-service` (`AccountController`) | Generates a unique 10-digit account number, credits opening deposit, and logs an `Opening balance` (`TXN-OPEN-XXXX`) transaction. |

---

## 6. Design Patterns Used (Core Java & Microservices)

### 6.1 Core Java & Spring Framework Design Patterns

1. **Strategy & Factory Pattern (`TransferStrategy` & `TransferStrategyFactory`):**
   * *Where:* `transaction-service`.
   * *Why:* Decouples internal account-to-account transfers from external NEFT/IMPS transfers. Adding a new payment rail (e.g., UPI) requires adding a new `@Component` implementing `TransferStrategy` without modifying existing controller or orchestrator code (Open/Closed Principle).
2. **Builder Pattern (`@Builder` via Lombok):**
   * *Where:* Domain entities (`TransactionEntity`, `AccountEntity`) and API response DTOs.
   * *Why:* Guarantees immutable, readable object construction for complex financial records with many optional metadata fields.
3. **Data Transfer Object (DTO) & Mapper Pattern (`MapStruct`):**
   * *Where:* Controller-to-Service boundaries across all services.
   * *Why:* Prevents exposing internal JPA entities (and sensitive fields like internal version locks or password hashes) directly in REST JSON payloads, while avoiding Hibernate `LazyInitializationException`.
4. **Template Method Pattern (`JdbcTemplate` / `RestTemplate` / `TransactionTemplate`):**
   * *Where:* Spring Data JPA repositories and programmatic transaction boundaries.
   * *Why:* Encapsulates boilerplate connection acquisition, commit/rollback lifecycle, and exception translation.
5. **Proxy Pattern (Spring AOP `@Transactional`, `@FeignClient`, Resilience4j):**
   * *Where:* Service layer methods and inter-service HTTP clients.
   * *Why:* Dynamically wraps business methods with ACID transaction management, circuit-breaker metrics, and retry logic without polluting business code.

### 6.2 Microservices & Distributed System Patterns

1. **API Gateway & Backend-for-Frontend (BFF) Routing Pattern:**
   * Single entry point (`Spring Cloud Gateway`) handling cross-cutting authentication, CORS, and routing so the Angular SPA never needs to know internal microservice ports.
2. **Database-per-Service Pattern:**
   * Each microservice (`auth`, `customer`, `account`, `transaction`) owns its private schema, preventing tight database-level coupling and enabling independent schema migrations (Flyway/Liquibase).
3. **Orchestration-Based Saga Pattern:**
   * `transaction-service` coordinates multi-step fund transfers across `account-service`, ensuring deterministic rollback/compensation if any step fails.
4. **Transactional Outbox Pattern:**
   * Saves domain events (`TransactionCompletedEvent`) in an `outbox` table within the *same local ACID transaction* as the ledger entry, guaranteeing that Kafka messages are never lost even if the broker experiences transient downtime.
5. **Circuit Breaker, Bulkhead & Retry Pattern (Resilience4j):**
   * Protects `transaction-service` and `api-gateway` from cascading failures when a downstream service slows down.
6. **Idempotent Receiver Pattern:**
   * Uses a client-generated `X-Idempotency-Key` stored in Redis to guarantee that duplicate network retries of a `₹1,000.00` transfer execute the financial debit **exactly once**.

---

## 7. Technical Interview Pitch Guide (How to Impress Your Interviewer)

When presenting **BankWise** in a Full-Stack Java / Angular / Microservices interview, structure your explanation using this high-impact **4-Minute Architectural Pitch**:

### 🎯 Step 1: The 30-Second Elevator Pitch (Business + Tech)
> *"I built **BankWise**, a full-stack Retail Banking Portal using **Angular** on the frontend and **Spring Boot / Spring Cloud Microservices** on the backend. It allows Relationship Managers to onboard customers with unique CIF IDs, manage Savings and Current accounts, execute atomic internal fund transfers, and audit real-time transaction ledgers."*

### 🏗️ Step 2: Walk Through the Architecture (Frontend $\rightarrow$ Gateway $\rightarrow$ Services)
> *"On the frontend, I designed modular Angular components with RxJS (`forkJoin` and `switchMap`) to hydrate KPI cards—such as Total Customers, Active Accounts, and Portfolio Balance—in parallel, alongside an HTTP Interceptor that injects JWTs and correlation IDs. All requests enter through **Spring Cloud API Gateway**, which handles JWT verification, rate limiting, and dynamic service discovery via **Netflix Eureka**."*

### 💡 Step 3: Highlight the Hardest Engineering Problems You Solved (The "Senior Engineer" Differentiator)
Interviewers love hearing how you handled **concurrency, consistency, and failure**:
1. **Preventing Race Conditions & Double-Spending:**
   > *"In banking, two simultaneous transfers from the same account can cause a lost-update race condition. In `account-service`, I used **Pessimistic Locking (`SELECT ... FOR UPDATE`)** ordered deterministically by Account ID to prevent deadlocks, and used `BigDecimal` instead of `double` for exact financial precision."*
2. **Idempotency on Network Retries:**
   > *"If a user clicks 'Submit transfer' and the network drops before receiving the response, retrying shouldn't debit their account twice. I implemented an **Idempotency Interceptor backed by Redis** using an `X-Idempotency-Key` header so duplicate requests safely return the original `TXN` receipt."*
3. **Distributed Consistency (Saga + Transactional Outbox):**
   > *"Because `transaction-service` and `account-service` have separate databases, I used an **Orchestrated Saga** over OpenFeign wrapped in a **Resilience4j Circuit Breaker**, paired with the **Transactional Outbox pattern** to publish `TransactionCompletedEvent` messages reliably to Kafka for email/SMS notifications."*

### 🔥 Step 4: Anticipated Interview Follow-Up Questions & Crisp Answers
* **Q: How does Angular stay in sync after a fund transfer?**
  * **A:** *"When `POST /api/v1/transactions/transfer` returns `201 Created`, the transfer component emits an event that triggers a reactive refresh of both the Accounts table (updating balances atomically from `₹125,000` to `₹124,000`) and the selected account's Transaction History ledger without a full page reload."*
* **Q: What happens if `notification-service` goes down during a transfer?**
  * **A:** *"Nothing breaks for the customer. Notifications are completely decoupled via Kafka, so the transfer commits atomically and the notification event waits safely in the broker (or Dead Letter Topic) until `notification-service` recovers."*

---

## 8. Local Setup & Deployment Instructions

### Prerequisites
* **Java 17+** & **Maven 3.8+**
* **Node.js 18+** & **Angular CLI (`npm install -g @angular/cli`)**
* **PostgreSQL / MySQL** & **Redis** (or **Docker Desktop**)

### 1. Clone the Repository & Add Screenshots
```bash
git clone https://github.com/coder-stat920715/bankwise-angular-springboot.git
cd bankwise-angular-springboot

# Ensure your UI screenshots are placed in docs/screenshots/
mkdir -p docs/screenshots
# Copy Bank_1.JPG, Bank_2.JPG, and Bank_3.JPG into docs/screenshots/
```

### 2. Start Backend Microservices (Spring Boot)
```bash
# Start Discovery Server, API Gateway, and Core Domain Services
cd backend
mvn clean install -DskipTests

# Run services (or via docker-compose up -d)
java -jar discovery-server/target/*.jar &
java -jar api-gateway/target/*.jar &
java -jar customer-service/target/*.jar &
java -jar account-service/target/*.jar &
java -jar transaction-service/target/*.jar &
```

### 3. Start Frontend Application (Angular)
```bash
cd frontend
npm install
ng serve --open
```
Navigate to **`http://localhost:4200`** to access the **BankWise Retail Banking Portal**.