import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import {
  Drawer,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Divider,
  Box,
  Typography,
  Collapse,
  useTheme,
} from '@mui/material';
import {
  Dashboard as DashboardIcon,
  MenuBook as CatalogIcon,
  Category as CategoryIcon,
  Inventory as OfferingIcon,
  Description as SpecIcon,
  AttachMoney as PriceIcon,
  LocalOffer as PromoIcon,
  AccountTree as RelationshipIcon,
  Rule as RuleIcon,
  Calculate as SimulatorIcon,
  SmartToy as AIIcon,
  Timeline as LifecycleIcon,
  ExpandLess,
  ExpandMore,
} from '@mui/icons-material';
import { useAppSelector } from '../store/store';

const DRAWER_WIDTH = 280;

interface NavItem {
  label: string;
  icon: React.ReactNode;
  path: string;
  section?: string;
}

const navItems: NavItem[] = [
  { label: 'Dashboard', icon: <DashboardIcon />, path: '/dashboard' },
  { label: 'Catalogs', icon: <CatalogIcon />, path: '/catalogs', section: 'Catalog Management' },
  { label: 'Categories', icon: <CategoryIcon />, path: '/categories', section: 'Catalog Management' },
  { label: 'Offerings', icon: <OfferingIcon />, path: '/offerings', section: 'Product Management' },
  { label: 'Specifications', icon: <SpecIcon />, path: '/specifications', section: 'Product Management' },
  { label: 'Pricing', icon: <PriceIcon />, path: '/pricing', section: 'Commercial' },
  { label: 'Promotions', icon: <PromoIcon />, path: '/promotions', section: 'Commercial' },
  { label: 'Relationships', icon: <RelationshipIcon />, path: '/relationships', section: 'Design Tools' },
  { label: 'Rules', icon: <RuleIcon />, path: '/rules', section: 'Design Tools' },
  { label: 'Simulator', icon: <SimulatorIcon />, path: '/simulator', section: 'Design Tools' },
  { label: 'Lifecycle', icon: <LifecycleIcon />, path: '/lifecycle', section: 'Operations' },
  { label: 'AI Studio', icon: <AIIcon />, path: '/ai-studio', section: 'Intelligence' },
];

const Sidebar: React.FC = () => {
  const theme = useTheme();
  const navigate = useNavigate();
  const location = useLocation();
  const sidebarOpen = useAppSelector((s) => s.ui.sidebarOpen);
  const [expandedSections, setExpandedSections] = React.useState<Record<string, boolean>>({
    'Catalog Management': true,
    'Product Management': true,
    Commercial: true,
    'Design Tools': true,
    Operations: true,
    Intelligence: true,
  });

  const toggleSection = (section: string) => {
    setExpandedSections((prev) => ({ ...prev, [section]: !prev[section] }));
  };

  // Group items by section
  const sections = navItems.reduce<Record<string, NavItem[]>>((acc, item) => {
    const key = item.section || '_top';
    if (!acc[key]) acc[key] = [];
    acc[key].push(item);
    return acc;
  }, {});

  return (
    <Drawer
      variant="persistent"
      anchor="left"
      open={sidebarOpen}
      sx={{
        width: sidebarOpen ? DRAWER_WIDTH : 0,
        flexShrink: 0,
        '& .MuiDrawer-paper': {
          width: DRAWER_WIDTH,
          boxSizing: 'border-box',
          borderRight: `1px solid ${theme.palette.divider}`,
          backgroundColor: theme.palette.background.paper,
          top: 64,
        },
      }}
    >
      {/* Brand */}
      <Box sx={{ p: 2, pb: 1 }}>
        <Typography variant="caption" color="text.secondary" fontWeight={700} letterSpacing={1}>
          PRODUCT STUDIO
        </Typography>
      </Box>

      {/* Top-level items (Dashboard) */}
      {sections['_top'] && (
        <List dense>
          {sections['_top'].map((item) => (
            <ListItemButton
              key={item.path}
              selected={location.pathname === item.path}
              onClick={() => navigate(item.path)}
              sx={{
                mx: 1,
                borderRadius: 1,
                mb: 0.5,
                '&.Mui-selected': {
                  backgroundColor: theme.palette.primary.main + '14',
                  color: theme.palette.primary.main,
                  '& .MuiListItemIcon-root': { color: theme.palette.primary.main },
                },
              }}
            >
              <ListItemIcon sx={{ minWidth: 40 }}>{item.icon}</ListItemIcon>
              <ListItemText primary={item.label} primaryTypographyProps={{ fontWeight: 500, fontSize: 14 }} />
            </ListItemButton>
          ))}
        </List>
      )}

      <Divider sx={{ mx: 2 }} />

      {/* Grouped sections */}
      {Object.entries(sections)
        .filter(([key]) => key !== '_top')
        .map(([section, items]) => (
          <React.Fragment key={section}>
            <ListItemButton onClick={() => toggleSection(section)} sx={{ px: 3, py: 0.5 }}>
              <Typography variant="caption" color="text.secondary" fontWeight={700} letterSpacing={0.5} sx={{ flex: 1 }}>
                {section.toUpperCase()}
              </Typography>
              {expandedSections[section] ? <ExpandLess fontSize="small" /> : <ExpandMore fontSize="small" />}
            </ListItemButton>
            <Collapse in={expandedSections[section]} timeout="auto">
              <List dense disablePadding>
                {items.map((item) => (
                  <ListItemButton
                    key={item.path}
                    selected={location.pathname.startsWith(item.path)}
                    onClick={() => navigate(item.path)}
                    sx={{
                      mx: 1,
                      borderRadius: 1,
                      mb: 0.5,
                      pl: 3,
                      '&.Mui-selected': {
                        backgroundColor: theme.palette.primary.main + '14',
                        color: theme.palette.primary.main,
                        '& .MuiListItemIcon-root': { color: theme.palette.primary.main },
                      },
                    }}
                  >
                    <ListItemIcon sx={{ minWidth: 36 }}>{item.icon}</ListItemIcon>
                    <ListItemText
                      primary={item.label}
                      primaryTypographyProps={{ fontWeight: 500, fontSize: 13 }}
                    />
                  </ListItemButton>
                ))}
              </List>
            </Collapse>
          </React.Fragment>
        ))}
    </Drawer>
  );
};

export default Sidebar;
