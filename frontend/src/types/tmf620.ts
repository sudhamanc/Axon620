// =============================================================================
// TMF 620 Product Catalog Management - TypeScript Interfaces
// =============================================================================

/** Lifecycle status for catalog entities */
export enum LifecycleStatus {
  InStudy = 'In study',
  InDesign = 'In design',
  InTest = 'In test',
  Active = 'Active',
  Launched = 'Launched',
  Retired = 'Retired',
  Obsolete = 'Obsolete',
}

/** Valid lifecycle transitions */
export const LIFECYCLE_TRANSITIONS: Record<LifecycleStatus, LifecycleStatus[]> = {
  [LifecycleStatus.InStudy]: [LifecycleStatus.InDesign, LifecycleStatus.Retired],
  [LifecycleStatus.InDesign]: [LifecycleStatus.InTest, LifecycleStatus.InStudy, LifecycleStatus.Retired],
  [LifecycleStatus.InTest]: [LifecycleStatus.Active, LifecycleStatus.InDesign, LifecycleStatus.Retired],
  [LifecycleStatus.Active]: [LifecycleStatus.Launched, LifecycleStatus.Retired],
  [LifecycleStatus.Launched]: [LifecycleStatus.Active, LifecycleStatus.Retired],
  [LifecycleStatus.Retired]: [LifecycleStatus.Obsolete],
  [LifecycleStatus.Obsolete]: [],
};

/** Color mapping for lifecycle states */
export const LIFECYCLE_COLORS: Record<LifecycleStatus, string> = {
  [LifecycleStatus.InStudy]: '#9C27B0',
  [LifecycleStatus.InDesign]: '#FF9800',
  [LifecycleStatus.InTest]: '#2196F3',
  [LifecycleStatus.Active]: '#4CAF50',
  [LifecycleStatus.Launched]: '#00BCD4',
  [LifecycleStatus.Retired]: '#F44336',
  [LifecycleStatus.Obsolete]: '#9E9E9E',
};

/** Time period (validFor) */
export interface TimePeriod {
  startDateTime?: string;
  endDateTime?: string;
}

/** Monetary amount */
export interface Money {
  unit: string;
  value: number;
}

/** Quantity */
export interface Quantity {
  amount: number;
  units: string;
}

/** Duration */
export interface Duration {
  amount: number;
  units: string;
}

/** Related party reference */
export interface RelatedParty {
  id: string;
  href?: string;
  name?: string;
  role: string;
  '@baseType'?: string;
  '@type'?: string;
  '@referredType'?: string;
}

/** Attachment reference */
export interface AttachmentRefOrValue {
  id?: string;
  href?: string;
  attachmentType?: string;
  content?: string;
  description?: string;
  mimeType?: string;
  name?: string;
  url?: string;
  size?: Quantity;
  validFor?: TimePeriod;
}

/** Place reference */
export interface PlaceRef {
  id: string;
  href?: string;
  name?: string;
  '@referredType'?: string;
}

/** Channel reference */
export interface ChannelRef {
  id: string;
  href?: string;
  name?: string;
  '@referredType'?: string;
}

/** Agreement reference */
export interface AgreementRef {
  id: string;
  href?: string;
  name?: string;
  '@referredType'?: string;
}

/** Service Level Agreement reference */
export interface SLARef {
  id: string;
  href?: string;
  name?: string;
  '@referredType'?: string;
}

/** Category reference */
export interface CategoryRef {
  id: string;
  href?: string;
  name?: string;
  version?: string;
  '@referredType'?: string;
}

/** Resource specification reference */
export interface ResourceSpecificationRef {
  id: string;
  href?: string;
  name?: string;
  version?: string;
  '@referredType'?: string;
}

/** Service specification reference */
export interface ServiceSpecificationRef {
  id: string;
  href?: string;
  name?: string;
  version?: string;
  '@referredType'?: string;
}

/** Target product schema */
export interface TargetProductSchema {
  '@baseType'?: string;
  '@type': string;
  '@schemaLocation': string;
}

/** Constraint reference */
export interface ConstraintRef {
  id: string;
  href?: string;
  name?: string;
  version?: string;
  '@referredType'?: string;
}

// -----------------------------------------------------------------------------
// Characteristic Specifications
// -----------------------------------------------------------------------------

export interface CharacteristicValueSpecification {
  isDefault?: boolean;
  rangeInterval?: string;
  regex?: string;
  unitOfMeasure?: string;
  valueFrom?: number;
  valueTo?: number;
  valueType?: string;
  validFor?: TimePeriod;
  value: string | number | boolean;
}

export interface CharacteristicSpecification {
  id?: string;
  name: string;
  description?: string;
  configurable?: boolean;
  extensible?: boolean;
  isUnique?: boolean;
  maxCardinality?: number;
  minCardinality?: number;
  regex?: string;
  valueType?: string;
  validFor?: TimePeriod;
  characteristicValueSpecification?: CharacteristicValueSpecification[];
  '@type'?: string;
  '@schemaLocation'?: string;
  '@valueSchemaLocation'?: string;
}

export interface CharacteristicSpecRelationship {
  characteristicSpecificationId: string;
  name?: string;
  parentSpecificationHref?: string;
  parentSpecificationId?: string;
  relationshipType: string;
  validFor?: TimePeriod;
}

// -----------------------------------------------------------------------------
// Product Specification
// -----------------------------------------------------------------------------

export interface ProductSpecificationRelationship {
  id: string;
  href?: string;
  name?: string;
  relationshipType: string;
  validFor?: TimePeriod;
  role?: string;
}

export interface ProductSpecification {
  id: string;
  href?: string;
  name: string;
  description?: string;
  brand?: string;
  isBundle?: boolean;
  lastUpdate?: string;
  lifecycleStatus?: LifecycleStatus;
  productNumber?: string;
  version?: string;
  validFor?: TimePeriod;
  attachment?: AttachmentRefOrValue[];
  bundledProductSpecification?: ProductSpecification[];
  productSpecCharacteristic?: CharacteristicSpecification[];
  productSpecificationRelationship?: ProductSpecificationRelationship[];
  relatedParty?: RelatedParty[];
  resourceSpecification?: ResourceSpecificationRef[];
  serviceSpecification?: ServiceSpecificationRef[];
  targetProductSchema?: TargetProductSchema;
  '@baseType'?: string;
  '@type'?: string;
  '@schemaLocation'?: string;
}

// -----------------------------------------------------------------------------
// Product Offering Price
// -----------------------------------------------------------------------------

export type PriceType = 'recurring' | 'oneTime' | 'usage';

export interface TaxItem {
  taxCategory?: string;
  taxRate?: number;
  taxAmount?: Money;
}

export interface ProductOfferingPriceRelationship {
  id: string;
  href?: string;
  name?: string;
  relationshipType: string;
  role?: string;
  '@referredType'?: string;
}

export interface ProductOfferingPriceAlteration {
  id?: string;
  name: string;
  description?: string;
  applicationDuration?: number;
  priority?: number;
  priceType: PriceType;
  recurringChargePeriodLength?: number;
  recurringChargePeriodType?: string;
  unitOfMeasure?: Quantity;
  validFor?: TimePeriod;
  price?: Money;
  percentage?: number;
  priceCondition?: string;
  '@type'?: string;
}

export interface ProductOfferingPrice {
  id: string;
  href?: string;
  name: string;
  description?: string;
  isBundle?: boolean;
  lastUpdate?: string;
  lifecycleStatus?: LifecycleStatus;
  percentage?: number;
  priceType?: PriceType;
  recurringChargePeriodLength?: number;
  recurringChargePeriodType?: string;
  version?: string;
  validFor?: TimePeriod;
  price?: Money;
  unitOfMeasure?: Quantity;
  constraint?: ConstraintRef[];
  place?: PlaceRef[];
  popRelationship?: ProductOfferingPriceRelationship[];
  prodSpecCharValueUse?: CharacteristicSpecification[];
  productOfferingTerm?: ProductOfferingTerm[];
  tax?: TaxItem[];
  productOfferingPriceAlteration?: ProductOfferingPriceAlteration[];
  '@baseType'?: string;
  '@type'?: string;
  '@schemaLocation'?: string;
}

// -----------------------------------------------------------------------------
// Product Offering
// -----------------------------------------------------------------------------

export interface ProductOfferingTerm {
  name?: string;
  description?: string;
  duration?: Duration;
  validFor?: TimePeriod;
  '@type'?: string;
}

export interface ProductOfferingRelationship {
  id: string;
  href?: string;
  name?: string;
  relationshipType: 'requires' | 'excludes' | 'recommends' | 'compatible' | string;
  role?: string;
  validFor?: TimePeriod;
}

export interface BundledProductOffering {
  id: string;
  href?: string;
  name?: string;
  lifecycleStatus?: LifecycleStatus;
  bundledProductOfferingOption?: BundledProductOfferingOption;
}

export interface BundledProductOfferingOption {
  numberRelOfferDefault?: number;
  numberRelOfferLowerLimit?: number;
  numberRelOfferUpperLimit?: number;
}

export interface ProductOfferingPriceRef {
  id: string;
  href?: string;
  name?: string;
  '@referredType'?: string;
}

export interface ProductSpecificationRef {
  id: string;
  href?: string;
  name?: string;
  version?: string;
  '@referredType'?: string;
}

export interface ProductOffering {
  id: string;
  href?: string;
  name: string;
  description?: string;
  isBundle?: boolean;
  isSellable?: boolean;
  lastUpdate?: string;
  lifecycleStatus?: LifecycleStatus;
  statusReason?: string;
  version?: string;
  validFor?: TimePeriod;
  agreement?: AgreementRef[];
  attachment?: AttachmentRefOrValue[];
  bundledProductOffering?: BundledProductOffering[];
  category?: CategoryRef[];
  channel?: ChannelRef[];
  marketSegment?: MarketSegmentRef[];
  place?: PlaceRef[];
  prodSpecCharValueUse?: CharacteristicSpecification[];
  productOfferingPrice?: ProductOfferingPriceRef[];
  productOfferingRelationship?: ProductOfferingRelationship[];
  productOfferingTerm?: ProductOfferingTerm[];
  productSpecification?: ProductSpecificationRef;
  relatedParty?: RelatedParty[];
  resourceCandidate?: ResourceSpecificationRef;
  serviceCandidate?: ServiceSpecificationRef;
  serviceLevelAgreement?: SLARef;
  '@baseType'?: string;
  '@type'?: string;
  '@schemaLocation'?: string;
}

export interface MarketSegmentRef {
  id: string;
  href?: string;
  name?: string;
  '@referredType'?: string;
}

// -----------------------------------------------------------------------------
// Category
// -----------------------------------------------------------------------------

export interface Category {
  id: string;
  href?: string;
  name: string;
  description?: string;
  isRoot?: boolean;
  lastUpdate?: string;
  lifecycleStatus?: LifecycleStatus;
  parentId?: string;
  version?: string;
  validFor?: TimePeriod;
  productOffering?: ProductOfferingRef[];
  subCategory?: CategoryRef[];
  '@baseType'?: string;
  '@type'?: string;
  '@schemaLocation'?: string;
}

export interface ProductOfferingRef {
  id: string;
  href?: string;
  name?: string;
  '@referredType'?: string;
}

// -----------------------------------------------------------------------------
// Product Catalog
// -----------------------------------------------------------------------------

export interface ProductCatalog {
  id: string;
  href?: string;
  name: string;
  description?: string;
  catalogType?: string;
  lastUpdate?: string;
  lifecycleStatus?: LifecycleStatus;
  version?: string;
  validFor?: TimePeriod;
  category?: CategoryRef[];
  relatedParty?: RelatedParty[];
  '@baseType'?: string;
  '@type'?: string;
  '@schemaLocation'?: string;
}

// -----------------------------------------------------------------------------
// Promotion (Extension)
// -----------------------------------------------------------------------------

export interface Promotion {
  id: string;
  name: string;
  description?: string;
  lifecycleStatus?: LifecycleStatus;
  validFor?: TimePeriod;
  lastUpdate?: string;
  promoType?: 'discount' | 'bundle' | 'loyalty' | 'trial';
  pattern?: string;
  applicableOfferings?: ProductOfferingRef[];
  priceAlterations?: ProductOfferingPriceAlteration[];
}

// -----------------------------------------------------------------------------
// Rule Engine (Extension)
// -----------------------------------------------------------------------------

export type RuleType = 'compatibility' | 'eligibility' | 'exclusivity' | 'dependency' | 'constraint';
export type RuleOperator = 'AND' | 'OR' | 'NOT';

export interface RuleCondition {
  field: string;
  operator: string;
  value: string | number | boolean;
  logicalOperator?: RuleOperator;
}

export interface RuleAction {
  type: 'allow' | 'deny' | 'recommend' | 'require' | 'exclude';
  targetId?: string;
  targetName?: string;
  message?: string;
}

export interface CatalogRule {
  id: string;
  name: string;
  description?: string;
  ruleType: RuleType;
  lifecycleStatus?: LifecycleStatus;
  priority?: number;
  validFor?: TimePeriod;
  conditions: RuleCondition[];
  actions: RuleAction[];
  unlessConditions?: RuleCondition[];
}

// -----------------------------------------------------------------------------
// Simulation
// -----------------------------------------------------------------------------

export interface SimulationLineItem {
  offeringId: string;
  offeringName: string;
  quantity: number;
  basePrice: Money;
  alterations: {
    name: string;
    amount: Money;
    type: 'discount' | 'surcharge' | 'tax';
  }[];
  effectivePrice: Money;
}

export interface SimulationResult {
  lineItems: SimulationLineItem[];
  subtotal: Money;
  totalDiscount: Money;
  totalTax: Money;
  grandTotal: Money;
  warnings: string[];
  appliedRules: string[];
}

// -----------------------------------------------------------------------------
// Version / Audit
// -----------------------------------------------------------------------------

export interface VersionRecord {
  id: string;
  entityType: string;
  entityId: string;
  version: string;
  changedBy: string;
  changedAt: string;
  changeType: 'create' | 'update' | 'status_change' | 'delete';
  previousValues?: Record<string, unknown>;
  newValues?: Record<string, unknown>;
  comment?: string;
}

// -----------------------------------------------------------------------------
// Semantic / AI Metadata
// -----------------------------------------------------------------------------

export interface SemanticMetadata {
  entityId: string;
  entityType: string;
  tags?: string[];
  embedding?: number[];
  summary?: string;
  keywords?: string[];
  marketSegments?: string[];
  competitivePosition?: string;
  customerIntent?: string[];
  lastEnriched?: string;
}

// -----------------------------------------------------------------------------
// MCP Agent Types
// -----------------------------------------------------------------------------

export interface MCPValidationRequest {
  bundleId: string;
  offeringIds: string[];
}

export interface MCPValidationResult {
  valid: boolean;
  errors: string[];
  warnings: string[];
  suggestions: string[];
}

export interface MCPSearchRequest {
  query: string;
  filters?: Record<string, unknown>;
  limit?: number;
}

export interface MCPSearchResult {
  offerings: ProductOffering[];
  relevanceScores: number[];
  explanation: string;
}

export interface MCPPriceSimulationRequest {
  offeringIds: string[];
  quantities?: Record<string, number>;
  context?: Record<string, unknown>;
}
