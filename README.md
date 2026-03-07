# Axon620 - TMF 620 Product Catalog Management System

A production-ready, B2B-focused Product Catalog Management System for Cable MSOs, built on the **TMF 620 v5.0.0** specification. Supports complex B2B services (Fiber, SD-WAN, Managed WiFi, UCaaS, DDoS Protection, etc.) with hierarchical pricing, bundle validation, lifecycle management, and AI-agent readiness via the Model Context Protocol (MCP).

---

## Technical Architecture

```mermaid
graph TB
    subgraph Presentation["Presentation Layer"]
        direction LR
        UI["Product Studio<br/><i>React + MUI + Redux</i>"]
        MCP_CLIENT["MCP Client<br/><i>AI Agents / LLM Tool Calling</i>"]
    end

    subgraph API["API Layer — Transport Adapters"]
        direction LR
        REST["REST API Controllers<br/><i>Spring Boot</i><br/>ProductCatalogController<br/>CategoryController<br/>ProductOfferingController<br/>ProductSpecificationController<br/>ProductOfferingPriceController<br/>BundleValidationController<br/>PriceSimulationController<br/>LifecycleController"]
        MCP_SERVER["MCP Server<br/><i>JSON-RPC 2.0</i><br/>GetProductDetails<br/>SearchOfferings<br/>ValidateBundle<br/>SimulatePrice<br/>RecommendBundle"]
        EXCEPTION["GlobalExceptionHandler<br/><i>TMF Error Format</i>"]
    end

    subgraph Security["Security Layer"]
        AUTH["OAuth2 / OIDC<br/><i>Keycloak</i><br/>RBAC Roles: NATIONAL_ADMIN,<br/>REGIONAL_ADMIN, PRODUCT_MGR,<br/>PRICING_ANALYST, VIEWER"]
    end

    subgraph Application["Application Layer — Use Case Services"]
        direction LR
        SVC_CATALOG["ProductCatalogService"]
        SVC_CATEGORY["CategoryService"]
        SVC_OFFERING["ProductOfferingService"]
        SVC_SPEC["ProductSpecificationService"]
        SVC_PRICE["ProductOfferingPriceService"]
        SVC_BUNDLE["BundleValidationService"]
        SVC_SIM["PriceSimulationService"]
    end

    subgraph Domain["Domain Layer — Hexagonal Core"]
        direction TB
        subgraph Models["Domain Models (TMF 620)"]
            direction LR
            M_CATALOG["ProductCatalog"]
            M_CATEGORY["Category"]
            M_OFFERING["ProductOffering"]
            M_SPEC["ProductSpecification"]
            M_PRICE["ProductOfferingPrice"]
        end
        subgraph ValueObjects["Value Objects"]
            direction LR
            VO_MONEY["Money"]
            VO_TIME["TimePeriod"]
            VO_LIFECYCLE["LifecycleStatus"]
            VO_QUANTITY["Quantity"]
            VO_DURATION["Duration"]
            VO_ENTITY_ID["EntityId"]
        end
        subgraph DomainServices["Domain Services"]
            direction LR
            DS_LIFECYCLE["LifecycleStateMachine"]
            DS_EVENTS["Domain Events<br/><i>CatalogEvent, ProductOfferingEvent,<br/>ProductSpecificationEvent,<br/>ProductOfferingPriceEvent,<br/>CategoryEvent</i>"]
        end
        subgraph Ports["Ports (Interfaces)"]
            direction LR
            PORT_CATALOG["ProductCatalogRepository"]
            PORT_CATEGORY["CategoryRepository"]
            PORT_OFFERING["ProductOfferingRepository"]
            PORT_SPEC["ProductSpecificationRepository"]
            PORT_PRICE["ProductOfferingPriceRepository"]
            PORT_EVENT["EventPublisher"]
        end
    end

    subgraph Infrastructure["Infrastructure Layer — Adapters"]
        direction TB
        subgraph JPA["JPA Persistence Adapters"]
            direction LR
            JPA_CATALOG["ProductCatalogRepositoryAdapter"]
            JPA_CATEGORY["CategoryRepositoryAdapter"]
            JPA_OFFERING["ProductOfferingRepositoryAdapter"]
            JPA_SPEC["ProductSpecificationRepositoryAdapter"]
            JPA_PRICE["ProductOfferingPriceRepositoryAdapter"]
        end
        subgraph Entities["JPA Entities"]
            direction LR
            E_CATALOG["ProductCatalogEntity"]
            E_CATEGORY["CategoryEntity"]
            E_OFFERING["ProductOfferingEntity"]
            E_SPEC["ProductSpecificationEntity"]
            E_PRICE["ProductOfferingPriceEntity"]
        end
        subgraph JpaRepos["Spring Data Repositories"]
            direction LR
            R_CATALOG["JpaProductCatalogRepository"]
            R_CATEGORY["JpaCategoryRepository"]
            R_OFFERING["JpaProductOfferingRepository"]
            R_SPEC["JpaProductSpecificationRepository"]
            R_PRICE["JpaProductOfferingPriceRepository"]
        end
    end

    subgraph DataStores["Data & Messaging Layer"]
        direction LR
        PG["PostgreSQL + Citus<br/><i>Distributed / Sharded</i><br/>Shard Key: market_segment_id"]
        REDIS["Redis Cluster<br/><i>Cache-Aside Pattern</i><br/>TTL: 1–10 min"]
        KAFKA["Apache Kafka<br/><i>Transactional Outbox</i><br/>Topics: offering.events,<br/>price.events, lifecycle.events"]
    end

    subgraph Observability["Observability Stack"]
        direction LR
        OTEL["OpenTelemetry Collector"]
        JAEGER["Jaeger<br/><i>Traces</i>"]
        PROMETHEUS["Prometheus<br/><i>Metrics</i>"]
        GRAFANA["Grafana<br/><i>Dashboards</i>"]
    end

    UI -->|"HTTPS / WSS"| REST
    MCP_CLIENT -->|"JSON-RPC 2.0"| MCP_SERVER
    REST --> AUTH
    MCP_SERVER --> AUTH
    AUTH --> Application
    REST --> Application
    MCP_SERVER --> Application

    SVC_CATALOG --> PORT_CATALOG
    SVC_CATEGORY --> PORT_CATEGORY
    SVC_OFFERING --> PORT_OFFERING
    SVC_SPEC --> PORT_SPEC
    SVC_PRICE --> PORT_PRICE
    SVC_BUNDLE --> PORT_OFFERING
    SVC_SIM --> PORT_PRICE
    Application --> PORT_EVENT

    JPA_CATALOG -.->|implements| PORT_CATALOG
    JPA_CATEGORY -.->|implements| PORT_CATEGORY
    JPA_OFFERING -.->|implements| PORT_OFFERING
    JPA_SPEC -.->|implements| PORT_SPEC
    JPA_PRICE -.->|implements| PORT_PRICE

    JPA --> JpaRepos
    JPA --> Entities
    JpaRepos --> PG
    Entities --> PG
    PORT_EVENT -.-> KAFKA
    Infrastructure -.-> REDIS

    OTEL --> JAEGER
    OTEL --> PROMETHEUS
    PROMETHEUS --> GRAFANA

    style Presentation fill:#e1f5fe,stroke:#0288d1
    style API fill:#f3e5f5,stroke:#7b1fa2
    style Security fill:#fff3e0,stroke:#ef6c00
    style Application fill:#e8f5e9,stroke:#2e7d32
    style Domain fill:#fff8e1,stroke:#f9a825
    style Infrastructure fill:#fce4ec,stroke:#c62828
    style DataStores fill:#e0f2f1,stroke:#00695c
    style Observability fill:#f5f5f5,stroke:#616161
```

---

## Functional Architecture

```mermaid
graph TB
    subgraph Actors["Actors"]
        direction LR
        ADMIN["National Admin"]
        REGIONAL["Regional Admin"]
        PM["Product Manager"]
        PRICING["Pricing Analyst"]
        VIEWER["Viewer"]
        AI["AI Agent<br/><i>via MCP</i>"]
    end

    subgraph CatalogMgmt["Catalog Management"]
        direction TB
        CREATE_CATALOG["Create / Edit<br/>Product Catalog"]
        BROWSE_CATALOG["Browse Catalog<br/>Hierarchy"]
        MANAGE_CATEGORIES["Manage Categories<br/><i>Hierarchical tree with<br/>self-referential subcategories</i>"]
    end

    subgraph ProductModeling["Product Modeling"]
        direction TB
        MANAGE_SPEC["Manage Product<br/>Specifications<br/><i>CharacteristicSpecs,<br/>TargetProductSchema</i>"]
        MANAGE_OFFERING["Manage Product<br/>Offerings<br/><i>Attach specs, prices,<br/>categories, channels</i>"]
        RELATIONSHIPS["Define Offering<br/>Relationships<br/><i>REQUIRES, EXCLUDES,<br/>RECOMMENDS, COMPATIBLE</i>"]
        BUNDLING["Bundle Product<br/>Offerings<br/><i>BundledProductOffering +<br/>BundledProductOfferingOption</i>"]
    end

    subgraph PricingDomain["Pricing & Simulation"]
        direction TB
        MANAGE_PRICE["Manage Offering<br/>Prices<br/><i>Recurring, One-time,<br/>Usage-based</i>"]
        ALTERATIONS["Price Alterations<br/><i>Discounts, surcharges,<br/>volume tiers</i>"]
        SIMULATE["Price Simulation<br/><i>Calculate total cost<br/>for a configuration</i>"]
        PROMOTIONS["Manage Promotions<br/><i>Time-bound pricing rules</i>"]
    end

    subgraph Lifecycle["Lifecycle Management"]
        direction LR
        LC_MACHINE["Lifecycle State Machine"]
        LC_IN_STUDY["IN_STUDY"]
        LC_IN_DESIGN["IN_DESIGN"]
        LC_IN_TEST["IN_TEST"]
        LC_ACTIVE["ACTIVE"]
        LC_LAUNCHED["LAUNCHED"]
        LC_RETIRED["RETIRED"]
        LC_OBSOLETE["OBSOLETE"]
        LC_REJECTED["REJECTED"]
    end

    subgraph Validation["Bundle Validation"]
        direction TB
        COMPAT["Compatibility<br/>Checking<br/><i>Verify product<br/>combinations</i>"]
        EXCLUSION["Exclusion<br/>Checking<br/><i>Detect conflicting<br/>products</i>"]
        DEPENDENCY["Dependency<br/>Resolution<br/><i>Ensure prerequisites<br/>are met</i>"]
    end

    subgraph AICapabilities["AI / MCP Capabilities"]
        direction TB
        SEARCH["Semantic Search<br/><i>Natural language<br/>product queries</i>"]
        RECOMMEND["Bundle<br/>Recommendations<br/><i>AI-driven solution<br/>selling</i>"]
        COMPARE["Offering<br/>Comparison<br/><i>Side-by-side<br/>decision support</i>"]
        SERVICEABILITY["Serviceability<br/>Check<br/><i>Geographic<br/>availability</i>"]
    end

    subgraph B2BProducts["Cable MSO B2B Product Portfolio"]
        direction LR
        FIBER["Dedicated Fiber<br/>Internet<br/><i>100Mbps – 100Gbps</i>"]
        SDWAN["SD-WAN"]
        WIFI["Managed WiFi"]
        UCAAS["UCaaS"]
        SIP["SIP Trunking"]
        DDOS["DDoS Protection"]
        CLOUD["Cloud Connect"]
        EPL["Ethernet<br/>Private Line"]
    end

    subgraph CrossCutting["Cross-Cutting Concerns"]
        direction LR
        AUDIT["Immutable<br/>Audit Trail"]
        EVENTS["Domain Event<br/>Publishing<br/><i>Kafka via<br/>Outbox Pattern</i>"]
        CACHING["Cache Management<br/><i>Redis Cache-Aside,<br/>write-through invalidation</i>"]
        MULTI_REGION["Multi-Region<br/>Support<br/><i>Geographic scoping,<br/>Citus sharding</i>"]
        MARKET_SEG["Market Segment<br/>Scoping<br/><i>Enterprise, SMB,<br/>Carrier</i>"]
    end

    %% Actor connections
    ADMIN --> CatalogMgmt
    ADMIN --> ProductModeling
    ADMIN --> PricingDomain
    ADMIN --> Lifecycle
    REGIONAL --> CatalogMgmt
    REGIONAL --> ProductModeling
    PM --> ProductModeling
    PM --> MANAGE_SPEC
    PRICING --> PricingDomain
    VIEWER --> BROWSE_CATALOG
    AI --> AICapabilities

    %% Functional flows
    MANAGE_OFFERING --> MANAGE_SPEC
    MANAGE_OFFERING --> MANAGE_PRICE
    MANAGE_OFFERING --> MANAGE_CATEGORIES
    BUNDLING --> Validation
    BUNDLING --> MANAGE_OFFERING

    %% Lifecycle flow
    LC_IN_STUDY --> LC_IN_DESIGN
    LC_IN_DESIGN --> LC_IN_TEST
    LC_IN_TEST --> LC_ACTIVE
    LC_IN_TEST --> LC_REJECTED
    LC_ACTIVE --> LC_LAUNCHED
    LC_LAUNCHED --> LC_RETIRED
    LC_RETIRED --> LC_OBSOLETE

    %% AI flows
    SEARCH --> MANAGE_OFFERING
    RECOMMEND --> BUNDLING
    COMPARE --> MANAGE_OFFERING
    SIMULATE --> MANAGE_PRICE

    %% B2B Products are modeled as offerings
    B2BProducts -.->|"modeled as"| MANAGE_OFFERING

    %% Cross-cutting applies to all
    CatalogMgmt -.-> CrossCutting
    ProductModeling -.-> CrossCutting
    PricingDomain -.-> CrossCutting
    Lifecycle -.-> CrossCutting

    style Actors fill:#e3f2fd,stroke:#1565c0
    style CatalogMgmt fill:#e8f5e9,stroke:#2e7d32
    style ProductModeling fill:#fff3e0,stroke:#ef6c00
    style PricingDomain fill:#fce4ec,stroke:#c62828
    style Lifecycle fill:#f3e5f5,stroke:#7b1fa2
    style Validation fill:#fff8e1,stroke:#f9a825
    style AICapabilities fill:#e0f7fa,stroke:#00838f
    style B2BProducts fill:#efebe9,stroke:#4e342e
    style CrossCutting fill:#f5f5f5,stroke:#616161
```

---

## Project Structure

```
Axon620/
├── backend/
│   ├── catalog-api/            # REST controllers, exception handling, Spring Boot app
│   ├── catalog-application/    # Use-case services, DTOs, orchestration
│   ├── catalog-domain/         # Pure domain models, value objects, ports, events
│   └── catalog-infrastructure/ # JPA entities, repository adapters, Spring Data repos
├── frontend/
│   └── src/
│       ├── components/         # Layout, Sidebar, EntityTable
│       ├── hooks/              # useLifecycle, usePriceCalculation
│       ├── pages/              # Dashboard, Catalogs, Categories, Offerings, Specs
│       ├── services/           # Axios API client, catalog service, MCP service
│       ├── store/              # Redux store + slices (catalog, UI)
│       ├── types/              # TMF 620 TypeScript types
│       └── utils/              # Utility functions
└── docs/
    └── ARCHITECTURE.md         # Detailed architecture document
```

## Quick Start

```bash
# Backend
cd backend && mvn spring-boot:run

# Frontend
cd frontend && npm install && npm run dev
```

## Key Design Decisions

- **Hexagonal Architecture** — Domain layer has zero framework dependencies; all external concerns flow through ports and adapters
- **TMF 620 v5.0.0 Compliance** — Entity model, API paths, and error format follow the TM Forum standard
- **Citus Sharding** — Distributed tables sharded by `market_segment_id` for B2B query locality
- **Transactional Outbox** — Domain events written to an outbox table in the same transaction, then relayed to Kafka
- **Cache-Aside with Redis** — Read-through caching with write-through invalidation on mutations
- **MCP Integration** — AI agents interact with the catalog via JSON-RPC 2.0 tool calling
