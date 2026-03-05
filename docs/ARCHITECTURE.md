# Axon620 - TMF 620 Product Catalog Management System
## System Architecture Document

### 1. System Overview

Axon620 is a production-ready, B2B-focused Product Catalog Management System for Cable MSOs,
built on the TMF 620 v5.0.0 specification. It supports complex B2B services (Fiber, SD-WAN,
Managed WiFi, UCaaS, DDoS Protection, etc.) with hierarchical pricing, bundle validation,
lifecycle management, and AI-agent readiness via the Model Context Protocol (MCP).

### 2. Architecture Diagram

```
+------------------------------------------------------------------+
|                     PRESENTATION LAYER                            |
|                                                                   |
|  +---------------------------+  +------------------------------+  |
|  |   Product Studio (React)  |  |    MCP Client (AI Agents)    |  |
|  |                           |  |                              |  |
|  | - Product Modeling        |  | - LLM Tool Calling           |  |
|  | - Relationship Canvas     |  | - Semantic Search            |  |
|  | - Rule Builder            |  | - Bundle Validation          |  |
|  | - Price Simulator         |  | - Price Simulation           |  |
|  | - Lifecycle Dashboard     |  | - Recommendations            |  |
|  | - Semantic Metadata       |  |                              |  |
|  +-------------|-------------+  +-------------|----------------+  |
|                |                              |                   |
+----------------|------------------------------|-------------------+
                 |                              |
                 | HTTPS/WSS                    | JSON-RPC 2.0
                 |                              | (WebSocket/HTTP)
+----------------|------------------------------|-------------------+
|                     API GATEWAY / TRANSPORT LAYER                 |
|                                                                   |
|  +---------------------------+  +------------------------------+  |
|  |  REST API (TMF 620 v5)   |  |      MCP Server              |  |
|  |                           |  |                              |  |
|  | /productCatalog           |  | tools/list                   |  |
|  | /category                 |  | tools/call                   |  |
|  | /productOffering          |  |   - GetProductDetails        |  |
|  | /productSpecification     |  |   - SearchOfferings          |  |
|  | /productOfferingPrice     |  |   - ValidateBundle           |  |
|  | /validate-bundle          |  |   - SimulatePrice            |  |
|  | /simulate-price           |  |   - CheckServiceability     |  |
|  | /promotion                |  |   - RecommendBundle          |  |
|  | /compatibility-rule       |  |   - CompareOfferings         |  |
|  +-------------|-------------+  +-------------|----------------+  |
|                |                              |                   |
|  +-------------------------------------------|-----------------+  |
|  |           OAuth2/OIDC + RBAC (Keycloak)                     |  |
|  |  Roles: NATIONAL_ADMIN | REGIONAL_ADMIN | PRODUCT_MGR       |  |
|  +-------------------------------------------------------------+  |
+----------------|--------------------------------------------------+
                 |
+----------------|--------------------------------------------------+
|                APPLICATION LAYER (Use Cases)                      |
|                                                                   |
|  +-------------------+ +--------------------+ +-----------------+ |
|  | CatalogService    | | OfferingService    | | PriceService    | |
|  | CategoryService   | | SpecService        | | PromotionSvc    | |
|  +-------------------+ +--------------------+ +-----------------+ |
|                                                                   |
|  +-------------------+ +--------------------+ +-----------------+ |
|  | BundleValidation  | | PriceSimulation    | | SemanticEnrich  | |
|  | Service           | | Service            | | Service         | |
|  +-------------------+ +--------------------+ +-----------------+ |
+----------------|--------------------------------------------------+
                 |
+----------------|--------------------------------------------------+
|                DOMAIN LAYER (Hexagonal Core)                      |
|                                                                   |
|  +-------------------------------------------------------------+ |
|  |                    Domain Models (TMF 620)                   | |
|  |                                                              | |
|  | ProductCatalog  Category  ProductOffering  ProductSpec       | |
|  | ProductOfferingPrice  PriceAlteration  BundledOffering       | |
|  | CharacteristicSpec  ProductOfferingRelationship              | |
|  | LifecycleStatus  TimePeriod  Money                           | |
|  +-------------------------------------------------------------+ |
|                                                                   |
|  +-------------------+ +--------------------+ +-----------------+ |
|  | INPUT PORTS       | | DOMAIN SERVICES    | | OUTPUT PORTS    | |
|  | (Use Case Ifaces) | |                    | | (Repository     | |
|  |                   | | LifecycleState     | |  Interfaces)    | |
|  | CatalogMgmt      | | Machine            | |                 | |
|  | OfferingMgmt     | | BundleValidator    | | CatalogRepo     | |
|  | SpecMgmt         | | PriceCalculator    | | OfferingRepo    | |
|  | PriceMgmt        | | CompatibilityEngine| | SpecRepo        | |
|  | BundleValidation | |                    | | PriceRepo       | |
|  | PriceSimulation  | |                    | | EventPublisher  | |
|  +-------------------+ +--------------------+ | CachePort       | |
|                                               +-----------------+ |
+----------------|--------------------------------------------------+
                 |
+----------------|--------------------------------------------------+
|                INFRASTRUCTURE LAYER (Adapters)                    |
|                                                                   |
|  +-----------------+ +-----------------+ +----------------------+ |
|  | JPA Adapters    | | Redis Adapter   | | Kafka Adapter        | |
|  | (PostgreSQL/    | | (Cache-Aside)   | | (Transactional       | |
|  |  Citus)         | |                 | |  Outbox Pattern)     | |
|  |                 | | TTL: 5min       | |                      | |
|  | Sharded by:     | | Invalidation    | | Topics:              | |
|  | - MarketSegment | | on write        | | - offering.events    | |
|  | - GeoRegion     | |                 | | - price.events       | |
|  |                 | |                 | | - lifecycle.events   | |
|  +-----------------+ +-----------------+ +----------------------+ |
|                                                                   |
|  +-----------------+ +-----------------+ +----------------------+ |
|  | Security        | | Observability   | | Outbox Poller        | |
|  | OAuth2/OIDC     | | OpenTelemetry   | | (Scheduled task      | |
|  | Fine-grained    | | Distributed     | |  polls outbox table  | |
|  | RBAC            | | Tracing         | |  and publishes to    | |
|  |                 | | Metrics         | |  Kafka)              | |
|  +-----------------+ +-----------------+ +----------------------+ |
+-------------------------------------------------------------------+

+-------------------------------------------------------------------+
|                     DATA LAYER                                     |
|                                                                    |
|  +-----------------------------+  +-----------------------------+  |
|  |  PostgreSQL + Citus         |  |  Redis Cluster              |  |
|  |  (Distributed/Sharded)      |  |  (Cache)                    |  |
|  |                             |  |                             |  |
|  |  Coordinator + 2 Workers    |  |  - Offering cache           |  |
|  |                             |  |  - Price cache              |  |
|  |  Shard Keys:                |  |  - Category tree cache      |  |
|  |  - market_segment_id        |  |  - Search results cache     |  |
|  |  - geographic_region_id     |  |                             |  |
|  |                             |  |                             |  |
|  |  Reference Tables:          |  |                             |  |
|  |  - geographic_region        |  |                             |  |
|  |  - market_segment           |  |                             |  |
|  |  - audit_log                |  |                             |  |
|  +-----------------------------+  +-----------------------------+  |
|                                                                    |
|  +-----------------------------+                                   |
|  |  Apache Kafka               |                                   |
|  |  (Event Streaming)          |                                   |
|  |                             |                                   |
|  |  Topics:                    |                                   |
|  |  - catalog.product-catalog  |                                   |
|  |  - catalog.category         |                                   |
|  |  - catalog.product-offering |                                   |
|  |  - catalog.product-spec     |                                   |
|  |  - catalog.price            |                                   |
|  |  - catalog.promotion        |                                   |
|  |  - catalog.lifecycle        |                                   |
|  |  - catalog.audit            |                                   |
|  +-----------------------------+                                   |
+--------------------------------------------------------------------+

+--------------------------------------------------------------------+
|                   OBSERVABILITY STACK                               |
|                                                                    |
|  OpenTelemetry Collector --> Jaeger (Traces)                       |
|                          --> Prometheus (Metrics)                   |
|                          --> Grafana (Dashboards)                   |
+--------------------------------------------------------------------+
```

### 3. Hexagonal Architecture (Ports & Adapters)

The system follows strict hexagonal architecture principles:

**Domain Layer** (Pure business logic, no framework dependencies):
- TMF 620 domain models (ProductOffering, ProductSpec, etc.)
- Lifecycle state machine with transition validation
- Bundle validation engine (compatibility, exclusivity, dependencies)
- Price calculation engine (alterations, volume tiers, taxes)
- Input ports (use case interfaces)
- Output ports (repository interfaces)

**Application Layer** (Orchestrates use cases):
- Service implementations of input ports
- Transaction management
- Event publishing orchestration
- Cross-cutting concerns (logging, metrics)

**Infrastructure Layer** (External adapters):
- JPA/PostgreSQL adapters (implement output ports)
- Redis cache adapter (Cache-Aside pattern)
- Kafka event publisher (Transactional Outbox)
- Security adapter (OAuth2/OIDC via Keycloak)
- OpenTelemetry integration

**API Layer** (Transport adapters):
- REST controllers (TMF 620 compliant)
- MCP Server (AI agent tools)
- WebSocket handlers
- Error handling & TMF error format

### 4. TMF 620 Entity Model

```
ProductCatalog (1) ----> (*) Category
                              |
                              +----> (*) SubCategory (self-referential)
                              |
                              +----> (*) ProductOffering
                                          |
                                          +----> (1) ProductSpecification
                                          |          |
                                          |          +----> (*) CharacteristicSpec
                                          |                      |
                                          |                      +----> (*) CharValueSpec
                                          |
                                          +----> (*) ProductOfferingPrice
                                          |          |
                                          |          +----> (*) PriceAlteration
                                          |          +----> (*) ProductOfferingTerm
                                          |          +----> (*) TaxItem
                                          |
                                          +----> (*) BundledProductOffering
                                          |          +----> BundledProductOfferingOption
                                          |
                                          +----> (*) ProductOfferingRelationship
                                          |          (REQUIRES, EXCLUDES, RECOMMENDS,
                                          |           COMPATIBLE, BUNDLE)
                                          |
                                          +----> (*) GeographicRegion
                                          +----> (*) MarketSegment
                                          +----> (*) Channel
                                          +----> (*) RelatedParty
```

### 5. Lifecycle State Machine

```
   +----------+     +----------+     +---------+
   | IN_STUDY |---->| IN_DESIGN|---->| IN_TEST |
   +----------+     +----------+     +---------+
                                        |    |
                                        v    v
                                   +--------+ +----------+
                                   | ACTIVE | | REJECTED |
                                   +--------+ +----------+
                                       |
                                       v
                                  +----------+
                                  | LAUNCHED |
                                  +----------+
                                       |
                                       v
                                  +---------+
                                  | RETIRED |
                                  +---------+
                                       |
                                       v
                                  +----------+
                                  | OBSOLETE |
                                  +----------+
```

### 6. Data Sharding Strategy (Citus)

**Distribution Keys:**
- `product_offering` distributed by `market_segment_id` (most queries filter by segment)
- `product_offering_price` distributed by `market_segment_id` (co-located with offerings)
- `product_specification` distributed by `market_segment_id`

**Reference Tables** (replicated to all nodes):
- `geographic_region`
- `market_segment`
- `product_catalog`
- `category`

**Rationale:**
- B2B queries almost always scope to a market segment (Enterprise, SMB, Carrier)
- Co-location of offerings and prices enables efficient JOINs within a shard
- Reference tables are small and frequently joined, so replication avoids cross-shard queries

### 7. Caching Strategy (Redis Cache-Aside)

**Cache Keys:**
- `catalog:{id}` - Individual catalog (TTL: 10min)
- `category:tree:{catalogId}` - Category hierarchy (TTL: 5min)
- `offering:{id}` - Product offering (TTL: 5min)
- `offering:list:{hash}` - Search results (TTL: 2min)
- `spec:{id}` - Product specification (TTL: 10min)
- `price:{id}` - Offering price (TTL: 5min)
- `price:sim:{hash}` - Price simulation results (TTL: 1min)

**Invalidation:**
- Write-through invalidation on any entity mutation
- Event-driven invalidation via Kafka consumers
- Bulk invalidation on lifecycle transitions

### 8. Event-Driven Architecture (Transactional Outbox)

```
1. Service writes domain entity + outbox event in same DB transaction
2. OutboxPoller scheduled task reads unpublished events
3. Poller publishes to Kafka topic
4. Poller marks event as published
5. Downstream consumers process events (cache invalidation, notifications, etc.)
```

### 9. MCP (Model Context Protocol) Integration

The MCP server exposes the catalog as tools for LLM agents:

| Tool | Description | Use Case |
|------|-------------|----------|
| GetProductDetails | Full offering details | Agent lookups |
| SearchOfferings | Semantic search | Natural language queries |
| ValidateBundle | Bundle compatibility check | Solution design |
| SimulatePrice | Price calculation | Quoting |
| CheckServiceability | Geographic availability | Qualification |
| RecommendBundle | AI recommendation | Solution selling |
| CompareOfferings | Side-by-side comparison | Decision support |
| GetCategoryTree | Browse hierarchy | Navigation |
| GetCompatibleProducts | Find compatible products | Cross-sell |
| SearchByCharacteristic | Filter by specs | Technical queries |

**Semantic Enrichment:**
Each TMF 620 entity is enriched with AI-readable metadata:
- `useCases`: Business scenarios the product serves
- `suitableFor`: Customer profiles and industries
- `prerequisites`: Required infrastructure or services
- `alternatives`: Competing or substitute products
- `keywords`: Searchable terms for semantic matching

### 10. Security Model

**Authentication:** OAuth2/OIDC via Keycloak
**Authorization:** Fine-grained RBAC

| Role | Scope | Permissions |
|------|-------|-------------|
| NATIONAL_ADMIN | All regions | Full CRUD, lifecycle transitions, rule management |
| REGIONAL_ADMIN | Assigned regions | CRUD within region, limited lifecycle |
| PRODUCT_MANAGER | Assigned segments | Create/edit offerings, manage specs |
| PRICING_ANALYST | Assigned segments | Manage prices, run simulations |
| VIEWER | As assigned | Read-only access |

### 11. Cable MSO B2B Product Examples

The system is designed to model these typical Cable MSO B2B services:

- **Dedicated Fiber Internet** (100Mbps - 100Gbps)
- **SD-WAN** (Software-Defined WAN)
- **Managed WiFi** (Enterprise-grade wireless)
- **UCaaS** (Unified Communications as a Service)
- **SIP Trunking** (Voice over IP)
- **DDoS Protection** (Network security)
- **Cloud Connect** (Direct cloud on-ramps)
- **Ethernet Private Line** (Point-to-point)
- **Wavelength Services** (DWDM)
- **Managed Security** (Firewall, IDS/IPS)
- **Colocation** (Data center hosting)
- **Business TV** (Hospitality/Enterprise)

### 12. Non-Functional Requirements

| NFR | Target | Implementation |
|-----|--------|----------------|
| Latency | <100ms p99 retrieval | Citus sharding + Redis cache |
| Throughput | 10K requests/sec | Connection pooling, async processing |
| Availability | 99.9% | Multi-node Citus, Redis sentinel |
| Audit | Immutable trail | Append-only audit_log table |
| Security | OAuth2 + RBAC | Keycloak + Spring Security |
| Observability | Full stack | OpenTelemetry + Jaeger + Prometheus |
| Versioning | TMF 620 compliant | Version column + id:(version=x) syntax |
