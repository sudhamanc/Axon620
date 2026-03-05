import React, { Suspense, lazy } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { CircularProgress, Box } from '@mui/material';
import Layout from './components/Layout';

// Lazy-loaded pages
const Dashboard = lazy(() => import('./pages/Dashboard'));
const CatalogList = lazy(() => import('./pages/CatalogList'));
const CatalogDetail = lazy(() => import('./pages/CatalogDetail'));
const CategoryList = lazy(() => import('./pages/CategoryList'));
const CategoryDetail = lazy(() => import('./pages/CategoryDetail'));
const OfferingList = lazy(() => import('./pages/OfferingList'));
const OfferingDetail = lazy(() => import('./pages/OfferingDetail'));
const SpecificationList = lazy(() => import('./pages/SpecificationList'));
const SpecificationDetail = lazy(() => import('./pages/SpecificationDetail'));
const PricingList = lazy(() => import('./pages/PricingList'));
const PricingDetail = lazy(() => import('./pages/PricingDetail'));
const PromotionList = lazy(() => import('./pages/PromotionList'));
const PromotionDetail = lazy(() => import('./pages/PromotionDetail'));
const RelationshipCanvas = lazy(() => import('./pages/RelationshipCanvas'));
const RuleManagement = lazy(() => import('./pages/RuleManagement'));
const PriceSimulatorPage = lazy(() => import('./pages/PriceSimulatorPage'));
const LifecycleDashboard = lazy(() => import('./pages/LifecycleDashboard'));
const AIStudio = lazy(() => import('./pages/AIStudio'));

const PageLoader: React.FC = () => (
  <Box display="flex" justifyContent="center" alignItems="center" minHeight="60vh">
    <CircularProgress size={48} />
  </Box>
);

const App: React.FC = () => {
  return (
    <Layout>
      <Suspense fallback={<PageLoader />}>
        <Routes>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<Dashboard />} />

          <Route path="/catalogs" element={<CatalogList />} />
          <Route path="/catalogs/:id" element={<CatalogDetail />} />

          <Route path="/categories" element={<CategoryList />} />
          <Route path="/categories/:id" element={<CategoryDetail />} />

          <Route path="/offerings" element={<OfferingList />} />
          <Route path="/offerings/:id" element={<OfferingDetail />} />

          <Route path="/specifications" element={<SpecificationList />} />
          <Route path="/specifications/:id" element={<SpecificationDetail />} />

          <Route path="/pricing" element={<PricingList />} />
          <Route path="/pricing/:id" element={<PricingDetail />} />

          <Route path="/promotions" element={<PromotionList />} />
          <Route path="/promotions/:id" element={<PromotionDetail />} />

          <Route path="/relationships" element={<RelationshipCanvas />} />
          <Route path="/rules" element={<RuleManagement />} />
          <Route path="/simulator" element={<PriceSimulatorPage />} />
          <Route path="/lifecycle" element={<LifecycleDashboard />} />
          <Route path="/ai-studio" element={<AIStudio />} />
        </Routes>
      </Suspense>
    </Layout>
  );
};

export default App;
