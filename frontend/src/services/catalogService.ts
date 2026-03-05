import api from './api';
import type {
  ProductCatalog,
  Category,
  ProductOffering,
  ProductSpecification,
  ProductOfferingPrice,
  Promotion,
  CatalogRule,
  VersionRecord,
} from '../types/tmf620';

// -----------------------------------------------------------------------------
// Generic CRUD helpers
// -----------------------------------------------------------------------------

function crudService<T extends { id: string }>(basePath: string) {
  return {
    list: async (params?: Record<string, unknown>): Promise<T[]> => {
      const { data } = await api.get<T[]>(basePath, { params });
      return data;
    },
    get: async (id: string): Promise<T> => {
      const { data } = await api.get<T>(`${basePath}/${id}`);
      return data;
    },
    create: async (entity: Omit<T, 'id'>): Promise<T> => {
      const { data } = await api.post<T>(basePath, entity);
      return data;
    },
    update: async (id: string, patch: Partial<T>): Promise<T> => {
      const { data } = await api.patch<T>(`${basePath}/${id}`, patch);
      return data;
    },
    delete: async (id: string): Promise<void> => {
      await api.delete(`${basePath}/${id}`);
    },
  };
}

// -----------------------------------------------------------------------------
// TMF 620 Entity Services
// -----------------------------------------------------------------------------

export const catalogService = crudService<ProductCatalog>('/tmf-api/productCatalogManagement/v4/catalog');

export const categoryService = crudService<Category>('/tmf-api/productCatalogManagement/v4/category');

export const offeringService = crudService<ProductOffering>('/tmf-api/productCatalogManagement/v4/productOffering');

export const specificationService = crudService<ProductSpecification>(
  '/tmf-api/productCatalogManagement/v4/productSpecification'
);

export const priceService = crudService<ProductOfferingPrice>(
  '/tmf-api/productCatalogManagement/v4/productOfferingPrice'
);

export const promotionService = crudService<Promotion>('/tmf-api/productCatalogManagement/v4/promotion');

export const ruleService = crudService<CatalogRule>('/tmf-api/productCatalogManagement/v4/rule');

// -----------------------------------------------------------------------------
// Version / Audit Service
// -----------------------------------------------------------------------------

export const versionService = {
  getHistory: async (entityType: string, entityId: string): Promise<VersionRecord[]> => {
    const { data } = await api.get<VersionRecord[]>(`/tmf-api/productCatalogManagement/v4/version`, {
      params: { entityType, entityId },
    });
    return data;
  },
  getVersion: async (id: string): Promise<VersionRecord> => {
    const { data } = await api.get<VersionRecord>(`/tmf-api/productCatalogManagement/v4/version/${id}`);
    return data;
  },
};

// -----------------------------------------------------------------------------
// Lifecycle Transition
// -----------------------------------------------------------------------------

export const lifecycleService = {
  transition: async (
    entityType: string,
    entityId: string,
    targetStatus: string,
    reason?: string
  ): Promise<{ success: boolean; newStatus: string }> => {
    const { data } = await api.post(`/tmf-api/productCatalogManagement/v4/lifecycle/transition`, {
      entityType,
      entityId,
      targetStatus,
      reason,
    });
    return data;
  },
  getScheduled: async (): Promise<
    { entityType: string; entityId: string; scheduledStatus: string; scheduledDate: string }[]
  > => {
    const { data } = await api.get(`/tmf-api/productCatalogManagement/v4/lifecycle/scheduled`);
    return data;
  },
  schedule: async (
    entityType: string,
    entityId: string,
    targetStatus: string,
    scheduledDate: string
  ): Promise<void> => {
    await api.post(`/tmf-api/productCatalogManagement/v4/lifecycle/schedule`, {
      entityType,
      entityId,
      targetStatus,
      scheduledDate,
    });
  },
};
