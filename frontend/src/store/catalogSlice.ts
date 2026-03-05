import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit';
import type {
  ProductCatalog,
  Category,
  ProductOffering,
  ProductSpecification,
  ProductOfferingPrice,
  Promotion,
  CatalogRule,
} from '../types/tmf620';
import {
  catalogService,
  categoryService,
  offeringService,
  specificationService,
  priceService,
  promotionService,
  ruleService,
} from '../services/catalogService';

interface CatalogState {
  catalogs: ProductCatalog[];
  categories: Category[];
  offerings: ProductOffering[];
  specifications: ProductSpecification[];
  prices: ProductOfferingPrice[];
  promotions: Promotion[];
  rules: CatalogRule[];
  loading: Record<string, boolean>;
  error: string | null;
  selectedCatalogId: string | null;
  selectedOfferingId: string | null;
}

const initialState: CatalogState = {
  catalogs: [],
  categories: [],
  offerings: [],
  specifications: [],
  prices: [],
  promotions: [],
  rules: [],
  loading: {},
  error: null,
  selectedCatalogId: null,
  selectedOfferingId: null,
};

// Async thunks
export const fetchCatalogs = createAsyncThunk('catalog/fetchCatalogs', () => catalogService.list());
export const fetchCategories = createAsyncThunk('catalog/fetchCategories', () => categoryService.list());
export const fetchOfferings = createAsyncThunk('catalog/fetchOfferings', () => offeringService.list());
export const fetchSpecifications = createAsyncThunk('catalog/fetchSpecifications', () =>
  specificationService.list()
);
export const fetchPrices = createAsyncThunk('catalog/fetchPrices', () => priceService.list());
export const fetchPromotions = createAsyncThunk('catalog/fetchPromotions', () => promotionService.list());
export const fetchRules = createAsyncThunk('catalog/fetchRules', () => ruleService.list());

const catalogSlice = createSlice({
  name: 'catalog',
  initialState,
  reducers: {
    setSelectedCatalog(state, action: PayloadAction<string | null>) {
      state.selectedCatalogId = action.payload;
    },
    setSelectedOffering(state, action: PayloadAction<string | null>) {
      state.selectedOfferingId = action.payload;
    },
    clearError(state) {
      state.error = null;
    },
    updateOfferingInStore(state, action: PayloadAction<ProductOffering>) {
      const idx = state.offerings.findIndex((o) => o.id === action.payload.id);
      if (idx >= 0) state.offerings[idx] = action.payload;
    },
    updateSpecificationInStore(state, action: PayloadAction<ProductSpecification>) {
      const idx = state.specifications.findIndex((s) => s.id === action.payload.id);
      if (idx >= 0) state.specifications[idx] = action.payload;
    },
    updatePriceInStore(state, action: PayloadAction<ProductOfferingPrice>) {
      const idx = state.prices.findIndex((p) => p.id === action.payload.id);
      if (idx >= 0) state.prices[idx] = action.payload;
    },
  },
  extraReducers: (builder) => {
    // Catalogs
    builder
      .addCase(fetchCatalogs.pending, (state) => {
        state.loading['catalogs'] = true;
      })
      .addCase(fetchCatalogs.fulfilled, (state, action) => {
        state.catalogs = action.payload;
        state.loading['catalogs'] = false;
      })
      .addCase(fetchCatalogs.rejected, (state, action) => {
        state.loading['catalogs'] = false;
        state.error = action.error.message || 'Failed to fetch catalogs';
      });
    // Categories
    builder
      .addCase(fetchCategories.pending, (state) => {
        state.loading['categories'] = true;
      })
      .addCase(fetchCategories.fulfilled, (state, action) => {
        state.categories = action.payload;
        state.loading['categories'] = false;
      })
      .addCase(fetchCategories.rejected, (state, action) => {
        state.loading['categories'] = false;
        state.error = action.error.message || 'Failed to fetch categories';
      });
    // Offerings
    builder
      .addCase(fetchOfferings.pending, (state) => {
        state.loading['offerings'] = true;
      })
      .addCase(fetchOfferings.fulfilled, (state, action) => {
        state.offerings = action.payload;
        state.loading['offerings'] = false;
      })
      .addCase(fetchOfferings.rejected, (state, action) => {
        state.loading['offerings'] = false;
        state.error = action.error.message || 'Failed to fetch offerings';
      });
    // Specifications
    builder
      .addCase(fetchSpecifications.pending, (state) => {
        state.loading['specifications'] = true;
      })
      .addCase(fetchSpecifications.fulfilled, (state, action) => {
        state.specifications = action.payload;
        state.loading['specifications'] = false;
      })
      .addCase(fetchSpecifications.rejected, (state, action) => {
        state.loading['specifications'] = false;
        state.error = action.error.message || 'Failed to fetch specifications';
      });
    // Prices
    builder
      .addCase(fetchPrices.pending, (state) => {
        state.loading['prices'] = true;
      })
      .addCase(fetchPrices.fulfilled, (state, action) => {
        state.prices = action.payload;
        state.loading['prices'] = false;
      })
      .addCase(fetchPrices.rejected, (state, action) => {
        state.loading['prices'] = false;
        state.error = action.error.message || 'Failed to fetch prices';
      });
    // Promotions
    builder
      .addCase(fetchPromotions.pending, (state) => {
        state.loading['promotions'] = true;
      })
      .addCase(fetchPromotions.fulfilled, (state, action) => {
        state.promotions = action.payload;
        state.loading['promotions'] = false;
      })
      .addCase(fetchPromotions.rejected, (state, action) => {
        state.loading['promotions'] = false;
        state.error = action.error.message || 'Failed to fetch promotions';
      });
    // Rules
    builder
      .addCase(fetchRules.pending, (state) => {
        state.loading['rules'] = true;
      })
      .addCase(fetchRules.fulfilled, (state, action) => {
        state.rules = action.payload;
        state.loading['rules'] = false;
      })
      .addCase(fetchRules.rejected, (state, action) => {
        state.loading['rules'] = false;
        state.error = action.error.message || 'Failed to fetch rules';
      });
  },
});

export const {
  setSelectedCatalog,
  setSelectedOffering,
  clearError,
  updateOfferingInStore,
  updateSpecificationInStore,
  updatePriceInStore,
} = catalogSlice.actions;

export default catalogSlice.reducer;
