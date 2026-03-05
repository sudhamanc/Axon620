-- ============================================================================
-- TMF 620 Product Catalog Management -- Cable MSO Edition
-- Flyway Migration: V1
-- Distributed via Citus by (market_segment_id, geographic_region_id)
-- ============================================================================

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "citus";
CREATE EXTENSION IF NOT EXISTS "btree_gin";

-- ============================================================================
-- ENUM: Lifecycle states per TMF 620
-- ============================================================================
CREATE TYPE lifecycle_status_enum AS ENUM (
    'In Study',
    'In Design',
    'In Test',
    'Active',
    'Launched',
    'Retired',
    'Obsolete',
    'Rejected'
);

CREATE TYPE price_type_enum AS ENUM (
    'recurring',
    'one_time',
    'usage'
);

CREATE TYPE recurring_period_enum AS ENUM (
    'daily',
    'weekly',
    'monthly',
    'quarterly',
    'yearly'
);

CREATE TYPE relationship_type_enum AS ENUM (
    'dependency',
    'exclusivity',
    'substitution',
    'migration',
    'upsell',
    'cross_sell',
    'bundled',
    'optional'
);

CREATE TYPE promo_type_enum AS ENUM (
    'discount_percentage',
    'discount_fixed',
    'free_trial',
    'bogo',
    'bundle_discount',
    'loyalty'
);

CREATE TYPE rule_type_enum AS ENUM (
    'requires',
    'conflicts',
    'recommends'
);

CREATE TYPE region_type_enum AS ENUM (
    'country',
    'state',
    'dma',
    'mso_footprint',
    'headend',
    'node',
    'zip'
);

CREATE TYPE audit_action_enum AS ENUM (
    'INSERT',
    'UPDATE',
    'DELETE',
    'STATUS_CHANGE'
);

CREATE TYPE metadata_type_enum AS ENUM (
    'tag',
    'annotation',
    'ai_embedding',
    'search_keyword',
    'classification'
);

-- ============================================================================
-- REFERENCE / DIMENSION TABLES
-- ============================================================================

-- Geographic Region ----------------------------------------------------------
CREATE TABLE geographic_region (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code                VARCHAR(30)  NOT NULL UNIQUE,
    name                VARCHAR(255) NOT NULL,
    type                region_type_enum NOT NULL,
    parent_region_id    UUID REFERENCES geographic_region(id),
    extended_parameters JSONB        DEFAULT '{}',
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE geographic_region IS 'Geographic regions used for offer availability; supports Cable MSO footprint hierarchy (country > state > DMA > headend > node > zip).';

CREATE INDEX idx_region_type ON geographic_region (type);
CREATE INDEX idx_region_parent ON geographic_region (parent_region_id);

-- Market Segment -------------------------------------------------------------
CREATE TABLE market_segment (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code                VARCHAR(30)  NOT NULL UNIQUE,
    name                VARCHAR(255) NOT NULL,
    description         TEXT,
    extended_parameters JSONB        DEFAULT '{}',
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE market_segment IS 'B2B market segments: Enterprise, SMB, Carrier, Residential, Wholesale, etc.';

CREATE INDEX idx_segment_code ON market_segment (code);

-- ============================================================================
-- CORE TMF 620 ENTITIES
-- ============================================================================

-- Product Catalog ------------------------------------------------------------
CREATE TABLE product_catalog (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    catalog_type            VARCHAR(50)  DEFAULT 'ProductCatalog',
    lifecycle_status        lifecycle_status_enum NOT NULL DEFAULT 'In Design',
    version                 VARCHAR(30)  NOT NULL DEFAULT '1.0',
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    last_update             TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE product_catalog IS 'TMF 620 ProductCatalog -- top-level container for categories and offerings; sharded by (market_segment_id, geographic_region_id).';

CREATE INDEX idx_catalog_status   ON product_catalog (lifecycle_status);
CREATE INDEX idx_catalog_name     ON product_catalog (name);
CREATE INDEX idx_catalog_segment  ON product_catalog (market_segment_id);
CREATE INDEX idx_catalog_region   ON product_catalog (geographic_region_id);
CREATE INDEX idx_catalog_valid    ON product_catalog (valid_for_start, valid_for_end);

-- Category -------------------------------------------------------------------
CREATE TABLE category (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    is_root                 BOOLEAN      NOT NULL DEFAULT FALSE,
    parent_id               UUID,
    lifecycle_status        lifecycle_status_enum NOT NULL DEFAULT 'In Design',
    version                 VARCHAR(30)  NOT NULL DEFAULT '1.0',
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE category IS 'TMF 620 Category -- hierarchical classification of product offerings (e.g., Internet, Video, Voice, Mobile, Business Services).';

-- Self-referential FK added after Citus distribution; index still useful
CREATE INDEX idx_category_parent  ON category (parent_id);
CREATE INDEX idx_category_status  ON category (lifecycle_status);
CREATE INDEX idx_category_name    ON category (name);
CREATE INDEX idx_category_root    ON category (is_root) WHERE is_root = TRUE;
CREATE INDEX idx_category_segment ON category (market_segment_id);
CREATE INDEX idx_category_region  ON category (geographic_region_id);

-- Product Specification ------------------------------------------------------
CREATE TABLE product_specification (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    brand                   VARCHAR(100),
    product_number          VARCHAR(100),
    lifecycle_status        lifecycle_status_enum NOT NULL DEFAULT 'In Design',
    version                 VARCHAR(30)  NOT NULL DEFAULT '1.0',
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    target_product_schema   JSONB,
    is_bundle               BOOLEAN      NOT NULL DEFAULT FALSE,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE product_specification IS 'TMF 620 ProductSpecification -- defines the blueprint (technical characteristics) of a sellable product.';

CREATE INDEX idx_spec_status       ON product_specification (lifecycle_status);
CREATE INDEX idx_spec_name         ON product_specification (name);
CREATE INDEX idx_spec_brand        ON product_specification (brand);
CREATE INDEX idx_spec_product_num  ON product_specification (product_number);
CREATE INDEX idx_spec_segment      ON product_specification (market_segment_id);
CREATE INDEX idx_spec_region       ON product_specification (geographic_region_id);

-- Product Spec Characteristic ------------------------------------------------
CREATE TABLE product_spec_characteristic (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    spec_id                 UUID NOT NULL,
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    value_type              VARCHAR(50)  NOT NULL DEFAULT 'string',
    configurable            BOOLEAN      NOT NULL DEFAULT FALSE,
    is_unique               BOOLEAN      NOT NULL DEFAULT FALSE,
    min_cardinality         INT          NOT NULL DEFAULT 0,
    max_cardinality         INT          NOT NULL DEFAULT 1,
    regex_constraint        VARCHAR(500),
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE product_spec_characteristic IS 'TMF 620 ProductSpecCharacteristic -- attributes that define a specification (e.g., download speed, number of channels).';

CREATE INDEX idx_psc_spec   ON product_spec_characteristic (spec_id);
CREATE INDEX idx_psc_name   ON product_spec_characteristic (name);

-- Product Spec Characteristic Value ------------------------------------------
CREATE TABLE product_spec_char_value (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    char_id                 UUID NOT NULL,
    value_type              VARCHAR(50)  NOT NULL DEFAULT 'string',
    value                   TEXT         NOT NULL,
    unit_of_measure         VARCHAR(50),
    is_default              BOOLEAN      NOT NULL DEFAULT FALSE,
    range_start             NUMERIC,
    range_end               NUMERIC,
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE product_spec_char_value IS 'TMF 620 ProductSpecCharacteristicValue -- allowed / default values for a characteristic.';

CREATE INDEX idx_pscv_char  ON product_spec_char_value (char_id);

-- Product Offering -----------------------------------------------------------
CREATE TABLE product_offering (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    is_bundle               BOOLEAN      NOT NULL DEFAULT FALSE,
    is_sellable             BOOLEAN      NOT NULL DEFAULT TRUE,
    lifecycle_status        lifecycle_status_enum NOT NULL DEFAULT 'In Design',
    version                 VARCHAR(30)  NOT NULL DEFAULT '1.0',
    status_reason           TEXT,
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    catalog_id              UUID,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE product_offering IS 'TMF 620 ProductOffering -- a sellable instance referencing a specification, with pricing and availability constraints.';

CREATE INDEX idx_offering_status   ON product_offering (lifecycle_status);
CREATE INDEX idx_offering_name     ON product_offering (name);
CREATE INDEX idx_offering_catalog  ON product_offering (catalog_id);
CREATE INDEX idx_offering_bundle   ON product_offering (is_bundle) WHERE is_bundle = TRUE;
CREATE INDEX idx_offering_sellable ON product_offering (is_sellable) WHERE is_sellable = TRUE;
CREATE INDEX idx_offering_segment  ON product_offering (market_segment_id);
CREATE INDEX idx_offering_region   ON product_offering (geographic_region_id);
CREATE INDEX idx_offering_valid    ON product_offering (valid_for_start, valid_for_end);

-- Product Offering Price -----------------------------------------------------
CREATE TABLE product_offering_price (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    price_type              price_type_enum NOT NULL DEFAULT 'recurring',
    recurring_period        recurring_period_enum,
    lifecycle_status        lifecycle_status_enum NOT NULL DEFAULT 'In Design',
    version                 VARCHAR(30)  NOT NULL DEFAULT '1.0',
    unit_of_measure         VARCHAR(50),
    price_amount            NUMERIC(12,4),
    currency                VARCHAR(3)   NOT NULL DEFAULT 'USD',
    percentage              NUMERIC(7,4),
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    tax_included            BOOLEAN      NOT NULL DEFAULT FALSE,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE product_offering_price IS 'TMF 620 ProductOfferingPrice -- pricing for an offering: recurring, one-time, or usage-based.';

CREATE INDEX idx_pop_status  ON product_offering_price (lifecycle_status);
CREATE INDEX idx_pop_type    ON product_offering_price (price_type);
CREATE INDEX idx_pop_name    ON product_offering_price (name);
CREATE INDEX idx_pop_valid   ON product_offering_price (valid_for_start, valid_for_end);
CREATE INDEX idx_pop_segment ON product_offering_price (market_segment_id);
CREATE INDEX idx_pop_region  ON product_offering_price (geographic_region_id);

-- Product Offering Price Alteration ------------------------------------------
CREATE TABLE product_offering_price_alteration (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pop_id                  UUID NOT NULL,
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    price_type              price_type_enum NOT NULL DEFAULT 'recurring',
    price_amount            NUMERIC(12,4),
    percentage              NUMERIC(7,4),
    application_duration    INT,
    recurring_period        recurring_period_enum,
    priority                INT          NOT NULL DEFAULT 0,
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE product_offering_price_alteration IS 'TMF 620 ProdOfferPriceAlteration -- temporary price modifications (introductory discounts, loyalty adjustments).';

CREATE INDEX idx_popa_pop      ON product_offering_price_alteration (pop_id);
CREATE INDEX idx_popa_priority ON product_offering_price_alteration (priority);
CREATE INDEX idx_popa_valid    ON product_offering_price_alteration (valid_for_start, valid_for_end);

-- ============================================================================
-- RELATIONSHIP / MAPPING TABLES
-- ============================================================================

-- Catalog <-> Category mapping -----------------------------------------------
CREATE TABLE catalog_category_mapping (
    catalog_id              UUID NOT NULL,
    category_id             UUID NOT NULL,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (catalog_id, category_id)
);
COMMENT ON TABLE catalog_category_mapping IS 'Many-to-many mapping between product catalogs and categories.';

CREATE INDEX idx_ccm_catalog  ON catalog_category_mapping (catalog_id);
CREATE INDEX idx_ccm_category ON catalog_category_mapping (category_id);

-- Category <-> Offering mapping ----------------------------------------------
CREATE TABLE category_offering_mapping (
    category_id             UUID NOT NULL,
    offering_id             UUID NOT NULL,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (category_id, offering_id)
);
COMMENT ON TABLE category_offering_mapping IS 'Many-to-many mapping between categories and product offerings.';

CREATE INDEX idx_com_category ON category_offering_mapping (category_id);
CREATE INDEX idx_com_offering ON category_offering_mapping (offering_id);

-- Offering <-> Specification mapping -----------------------------------------
CREATE TABLE offering_specification_mapping (
    offering_id             UUID NOT NULL,
    spec_id                 UUID NOT NULL,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (offering_id, spec_id)
);
COMMENT ON TABLE offering_specification_mapping IS 'Many-to-many mapping between product offerings and product specifications.';

CREATE INDEX idx_osm_offering ON offering_specification_mapping (offering_id);
CREATE INDEX idx_osm_spec     ON offering_specification_mapping (spec_id);

-- Offering <-> Price mapping -------------------------------------------------
CREATE TABLE offering_price_mapping (
    offering_id             UUID NOT NULL,
    price_id                UUID NOT NULL,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (offering_id, price_id)
);
COMMENT ON TABLE offering_price_mapping IS 'Many-to-many mapping between product offerings and product offering prices.';

CREATE INDEX idx_opm_offering ON offering_price_mapping (offering_id);
CREATE INDEX idx_opm_price    ON offering_price_mapping (price_id);

-- Offering <-> Region mapping ------------------------------------------------
CREATE TABLE offering_region (
    offering_id             UUID NOT NULL,
    region_id               UUID NOT NULL REFERENCES geographic_region(id),
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (offering_id, region_id)
);
COMMENT ON TABLE offering_region IS 'Product offering geographic availability; maps offerings to regions within the MSO footprint.';

CREATE INDEX idx_or_offering ON offering_region (offering_id);
CREATE INDEX idx_or_region   ON offering_region (region_id);

-- Offering <-> Market Segment mapping ----------------------------------------
CREATE TABLE offering_market_segment (
    offering_id             UUID NOT NULL,
    segment_id              UUID NOT NULL REFERENCES market_segment(id),
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (offering_id, segment_id)
);
COMMENT ON TABLE offering_market_segment IS 'Product offering market segment targeting; controls B2B/B2C visibility.';

CREATE INDEX idx_oms_offering ON offering_market_segment (offering_id);
CREATE INDEX idx_oms_segment  ON offering_market_segment (segment_id);

-- Product Offering Relationships ---------------------------------------------
CREATE TABLE product_offering_relationship (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    source_offering_id      UUID NOT NULL,
    target_offering_id      UUID NOT NULL,
    relationship_type       relationship_type_enum NOT NULL,
    role                    VARCHAR(100),
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE product_offering_relationship IS 'TMF 620 ProductOfferingRelationship -- dependency, substitution, upsell, cross-sell between offerings.';

CREATE INDEX idx_por_source ON product_offering_relationship (source_offering_id);
CREATE INDEX idx_por_target ON product_offering_relationship (target_offering_id);
CREATE INDEX idx_por_type   ON product_offering_relationship (relationship_type);
CREATE INDEX idx_por_valid  ON product_offering_relationship (valid_for_start, valid_for_end);

-- Bundled Product Offering ---------------------------------------------------
CREATE TABLE bundled_product_offering (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    parent_offering_id      UUID NOT NULL,
    child_offering_id       UUID NOT NULL,
    default_count           INT          NOT NULL DEFAULT 1,
    lower_limit             INT          NOT NULL DEFAULT 0,
    upper_limit             INT          NOT NULL DEFAULT 1,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (parent_offering_id, child_offering_id)
);
COMMENT ON TABLE bundled_product_offering IS 'Defines which child offerings make up a bundle, with cardinality constraints (e.g., Internet + Video + Voice triple-play).';

CREATE INDEX idx_bpo_parent ON bundled_product_offering (parent_offering_id);
CREATE INDEX idx_bpo_child  ON bundled_product_offering (child_offering_id);

-- ============================================================================
-- PROMOTIONS
-- ============================================================================

CREATE TABLE promotion (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    promo_type              promo_type_enum NOT NULL,
    promo_code              VARCHAR(50),
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    lifecycle_status        lifecycle_status_enum NOT NULL DEFAULT 'In Design',
    version                 VARCHAR(30)  NOT NULL DEFAULT '1.0',
    max_redemptions         INT,
    current_redemptions     INT          NOT NULL DEFAULT 0,
    stackable               BOOLEAN      NOT NULL DEFAULT FALSE,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE promotion IS 'Promotional campaigns that apply price alterations to product offerings for a limited time.';

CREATE INDEX idx_promo_status ON promotion (lifecycle_status);
CREATE INDEX idx_promo_code   ON promotion (promo_code);
CREATE INDEX idx_promo_valid  ON promotion (valid_for_start, valid_for_end);
CREATE INDEX idx_promo_type   ON promotion (promo_type);

-- Promotion <-> Offering mapping ---------------------------------------------
CREATE TABLE promotion_offering (
    promo_id                UUID NOT NULL,
    offering_id             UUID NOT NULL,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (promo_id, offering_id)
);
COMMENT ON TABLE promotion_offering IS 'Maps promotions to the offerings they apply to.';

CREATE INDEX idx_po_promo    ON promotion_offering (promo_id);
CREATE INDEX idx_po_offering ON promotion_offering (offering_id);

-- Promotion <-> Price Alteration mapping -------------------------------------
CREATE TABLE promotion_price_alteration (
    promo_id                UUID NOT NULL,
    alteration_id           UUID NOT NULL,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (promo_id, alteration_id)
);
COMMENT ON TABLE promotion_price_alteration IS 'Maps promotions to the price alterations they trigger.';

CREATE INDEX idx_ppa_promo      ON promotion_price_alteration (promo_id);
CREATE INDEX idx_ppa_alteration ON promotion_price_alteration (alteration_id);

-- ============================================================================
-- COMPATIBILITY & EXCLUSIVITY RULES
-- ============================================================================

CREATE TABLE compatibility_rule (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    rule_type               rule_type_enum NOT NULL,
    source_offering_id      UUID NOT NULL,
    target_offering_id      UUID NOT NULL,
    condition_expression    JSONB,
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE compatibility_rule IS 'Compatibility rules between product offerings (requires, conflicts, recommends).';

CREATE INDEX idx_cr_source ON compatibility_rule (source_offering_id);
CREATE INDEX idx_cr_target ON compatibility_rule (target_offering_id);
CREATE INDEX idx_cr_type   ON compatibility_rule (rule_type);

CREATE TABLE exclusivity_rule (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    source_offering_id      UUID NOT NULL,
    target_offering_id      UUID NOT NULL,
    reason                  TEXT,
    valid_for_start         TIMESTAMPTZ,
    valid_for_end           TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    extended_parameters     JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE exclusivity_rule IS 'Mutual exclusion rules -- two offerings that cannot be purchased together.';

CREATE INDEX idx_er_source ON exclusivity_rule (source_offering_id);
CREATE INDEX idx_er_target ON exclusivity_rule (target_offering_id);

-- ============================================================================
-- SEMANTIC METADATA (for AI / search enrichment)
-- ============================================================================

CREATE TABLE semantic_metadata (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    entity_type             VARCHAR(100) NOT NULL,
    entity_id               UUID         NOT NULL,
    key                     VARCHAR(255) NOT NULL,
    value                   TEXT         NOT NULL,
    metadata_type           metadata_type_enum NOT NULL DEFAULT 'tag',
    ai_context              JSONB,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now()
);
COMMENT ON TABLE semantic_metadata IS 'Extensible key-value metadata attached to any entity; supports AI context, tagging, and search enrichment.';

CREATE INDEX idx_sm_entity     ON semantic_metadata (entity_type, entity_id);
CREATE INDEX idx_sm_key        ON semantic_metadata (key);
CREATE INDEX idx_sm_type       ON semantic_metadata (metadata_type);
CREATE INDEX idx_sm_ai_context ON semantic_metadata USING GIN (ai_context);

-- ============================================================================
-- AUDIT LOG
-- ============================================================================

CREATE TABLE audit_log (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    entity_type             VARCHAR(100) NOT NULL,
    entity_id               UUID         NOT NULL,
    action                  audit_action_enum NOT NULL,
    old_value               JSONB,
    new_value               JSONB,
    changed_by              VARCHAR(255) NOT NULL DEFAULT 'system',
    changed_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    correlation_id          UUID,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id)
);
COMMENT ON TABLE audit_log IS 'Immutable audit trail for all catalog entity changes; partitioned/sharded for high-volume write throughput.';

CREATE INDEX idx_audit_entity    ON audit_log (entity_type, entity_id);
CREATE INDEX idx_audit_action    ON audit_log (action);
CREATE INDEX idx_audit_time      ON audit_log (changed_at);
CREATE INDEX idx_audit_user      ON audit_log (changed_by);
CREATE INDEX idx_audit_corr      ON audit_log (correlation_id);

-- ============================================================================
-- TRANSACTIONAL OUTBOX (for Kafka event publishing)
-- ============================================================================

CREATE TABLE outbox_event (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    aggregate_type          VARCHAR(100) NOT NULL,
    aggregate_id            UUID         NOT NULL,
    event_type              VARCHAR(100) NOT NULL,
    payload                 JSONB        NOT NULL,
    metadata                JSONB        DEFAULT '{}',
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published               BOOLEAN      NOT NULL DEFAULT FALSE,
    published_at            TIMESTAMPTZ,
    market_segment_id       UUID NOT NULL REFERENCES market_segment(id),
    geographic_region_id    UUID NOT NULL REFERENCES geographic_region(id)
);
COMMENT ON TABLE outbox_event IS 'Transactional outbox pattern -- events written atomically with domain changes, polled by a Kafka connector.';

CREATE INDEX idx_outbox_unpublished ON outbox_event (published, created_at) WHERE published = FALSE;
CREATE INDEX idx_outbox_aggregate   ON outbox_event (aggregate_type, aggregate_id);
CREATE INDEX idx_outbox_event_type  ON outbox_event (event_type);

-- ============================================================================
-- CITUS DISTRIBUTION
-- ============================================================================
-- All key tables are distributed by market_segment_id to enable co-located
-- joins across entities within the same market segment.  Reference tables
-- (geographic_region, market_segment) are replicated to every node.
-- ============================================================================

-- Reference tables (replicated to all nodes)
SELECT create_reference_table('geographic_region');
SELECT create_reference_table('market_segment');

-- Core entity tables distributed by market_segment_id
SELECT create_distributed_table('product_catalog',                   'market_segment_id');
SELECT create_distributed_table('category',                          'market_segment_id');
SELECT create_distributed_table('product_specification',             'market_segment_id');
SELECT create_distributed_table('product_spec_characteristic',       'market_segment_id');
SELECT create_distributed_table('product_spec_char_value',           'market_segment_id');
SELECT create_distributed_table('product_offering',                  'market_segment_id');
SELECT create_distributed_table('product_offering_price',            'market_segment_id');
SELECT create_distributed_table('product_offering_price_alteration', 'market_segment_id');

-- Relationship / mapping tables distributed by market_segment_id
SELECT create_distributed_table('catalog_category_mapping',          'market_segment_id');
SELECT create_distributed_table('category_offering_mapping',         'market_segment_id');
SELECT create_distributed_table('offering_specification_mapping',    'market_segment_id');
SELECT create_distributed_table('offering_price_mapping',            'market_segment_id');
SELECT create_distributed_table('offering_region',                   'market_segment_id');
SELECT create_distributed_table('offering_market_segment',           'market_segment_id');
SELECT create_distributed_table('product_offering_relationship',     'market_segment_id');
SELECT create_distributed_table('bundled_product_offering',          'market_segment_id');

-- Promotion tables
SELECT create_distributed_table('promotion',                         'market_segment_id');
SELECT create_distributed_table('promotion_offering',                'market_segment_id');
SELECT create_distributed_table('promotion_price_alteration',        'market_segment_id');

-- Rule tables
SELECT create_distributed_table('compatibility_rule',                'market_segment_id');
SELECT create_distributed_table('exclusivity_rule',                  'market_segment_id');

-- Metadata, audit, outbox
SELECT create_distributed_table('semantic_metadata',                 'market_segment_id');
SELECT create_distributed_table('audit_log',                         'market_segment_id');
SELECT create_distributed_table('outbox_event',                      'market_segment_id');

-- ============================================================================
-- COMPOSITE INDEXES FOR <100ms RETRIEVAL ON COMMON QUERY PATTERNS
-- ============================================================================
-- These cover the most frequent API access patterns for a TMF 620 catalog.

-- "Get all active offerings in a catalog for a segment"
CREATE INDEX idx_offering_catalog_status_seg
    ON product_offering (catalog_id, lifecycle_status, market_segment_id);

-- "Get all active prices for an offering"
CREATE INDEX idx_opm_offering_seg
    ON offering_price_mapping (offering_id, market_segment_id);

-- "Get bundle children"
CREATE INDEX idx_bpo_parent_seg
    ON bundled_product_offering (parent_offering_id, market_segment_id);

-- "Get characteristics for a spec"
CREATE INDEX idx_psc_spec_seg
    ON product_spec_characteristic (spec_id, market_segment_id);

-- "Get values for a characteristic"
CREATE INDEX idx_pscv_char_seg
    ON product_spec_char_value (char_id, market_segment_id);

-- "Get active promotions"
CREATE INDEX idx_promo_active
    ON promotion (lifecycle_status, valid_for_start, valid_for_end)
    WHERE lifecycle_status IN ('Active', 'Launched');

-- "Get unpublished outbox events (connector poll)"
CREATE INDEX idx_outbox_poll
    ON outbox_event (market_segment_id, published, created_at)
    WHERE published = FALSE;

-- GIN index on extended_parameters for JSONB queries on offerings
CREATE INDEX idx_offering_ext_params ON product_offering USING GIN (extended_parameters);
CREATE INDEX idx_spec_ext_params     ON product_specification USING GIN (extended_parameters);

-- ============================================================================
-- UPDATED_AT TRIGGER FUNCTION
-- ============================================================================
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply updated_at trigger to all mutable tables
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN
        SELECT unnest(ARRAY[
            'product_catalog',
            'category',
            'product_specification',
            'product_spec_characteristic',
            'product_spec_char_value',
            'product_offering',
            'product_offering_price',
            'product_offering_price_alteration',
            'product_offering_relationship',
            'bundled_product_offering',
            'promotion',
            'compatibility_rule',
            'exclusivity_rule',
            'semantic_metadata',
            'geographic_region',
            'market_segment'
        ])
    LOOP
        EXECUTE format(
            'CREATE TRIGGER trg_%s_updated_at
             BEFORE UPDATE ON %I
             FOR EACH ROW EXECUTE FUNCTION set_updated_at()',
            tbl, tbl
        );
    END LOOP;
END;
$$;

-- ============================================================================
-- SEED DATA: Default market segments for Cable MSO B2B
-- ============================================================================
INSERT INTO market_segment (id, code, name, description) VALUES
    (uuid_generate_v4(), 'ENTERPRISE', 'Enterprise',   'Large enterprise and government accounts'),
    (uuid_generate_v4(), 'SMB',        'SMB',           'Small and medium business accounts'),
    (uuid_generate_v4(), 'CARRIER',    'Carrier',       'Wholesale carrier and MVNO partners'),
    (uuid_generate_v4(), 'RESIDENTIAL','Residential',   'Consumer / residential subscribers'),
    (uuid_generate_v4(), 'WHOLESALE',  'Wholesale',     'Wholesale and white-label partners');

-- ============================================================================
-- END OF MIGRATION V1
-- ============================================================================
