import React, { useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Chip,
  Skeleton,
} from '@mui/material';
import {
  MenuBook as CatalogIcon,
  Inventory as OfferingIcon,
  Description as SpecIcon,
  AttachMoney as PriceIcon,
} from '@mui/icons-material';
import { PieChart, Pie, Cell, ResponsiveContainer, Legend, Tooltip } from 'recharts';
import { useAppDispatch, useAppSelector } from '../store/store';
import {
  fetchCatalogs,
  fetchOfferings,
  fetchSpecifications,
  fetchPrices,
} from '../store/catalogSlice';
import { LifecycleStatus, LIFECYCLE_COLORS } from '../types/tmf620';

const DashboardPage: React.FC = () => {
  const dispatch = useAppDispatch();
  const { catalogs, offerings, specifications, prices, loading } = useAppSelector(
    (s) => s.catalog
  );

  useEffect(() => {
    dispatch(fetchCatalogs());
    dispatch(fetchOfferings());
    dispatch(fetchSpecifications());
    dispatch(fetchPrices());
  }, [dispatch]);

  const isLoading =
    loading['catalogs'] || loading['offerings'] || loading['specifications'] || loading['prices'];

  const summaryCards = [
    { label: 'Catalogs', count: catalogs.length, icon: <CatalogIcon />, color: '#1976d2' },
    { label: 'Offerings', count: offerings.length, icon: <OfferingIcon />, color: '#2e7d32' },
    { label: 'Specifications', count: specifications.length, icon: <SpecIcon />, color: '#ed6c02' },
    { label: 'Prices', count: prices.length, icon: <PriceIcon />, color: '#9c27b0' },
  ];

  // Lifecycle status distribution across all entities
  const allEntities = [...catalogs, ...offerings, ...specifications, ...prices];
  const statusCounts = Object.values(LifecycleStatus).reduce<Record<string, number>>(
    (acc, status) => {
      acc[status] = allEntities.filter((e) => e.lifecycleStatus === status).length;
      return acc;
    },
    {}
  );

  const pieData = Object.entries(statusCounts)
    .filter(([, count]) => count > 0)
    .map(([status, count]) => ({
      name: status,
      value: count,
      color: LIFECYCLE_COLORS[status as LifecycleStatus],
    }));

  // Recent activity: last modified entities
  const recentItems = [...catalogs, ...offerings, ...specifications, ...prices]
    .filter((e) => e.lastUpdate)
    .sort((a, b) => new Date(b.lastUpdate!).getTime() - new Date(a.lastUpdate!).getTime())
    .slice(0, 10);

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} gutterBottom>
        Dashboard
      </Typography>

      {/* Summary Cards */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        {summaryCards.map((card) => (
          <Grid item xs={12} sm={6} md={3} key={card.label}>
            <Card data-testid={`summary-card-${card.label.toLowerCase()}`}>
              <CardContent sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                <Box
                  sx={{
                    p: 1.5,
                    borderRadius: 2,
                    backgroundColor: card.color + '14',
                    color: card.color,
                    display: 'flex',
                  }}
                >
                  {card.icon}
                </Box>
                <Box>
                  <Typography variant="h4" fontWeight={700}>
                    {isLoading ? <Skeleton width={40} /> : card.count}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {card.label}
                  </Typography>
                </Box>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>

      <Grid container spacing={3}>
        {/* Lifecycle Status Distribution */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>
                Lifecycle Status Distribution
              </Typography>
              {pieData.length > 0 ? (
                <ResponsiveContainer width="100%" height={300}>
                  <PieChart>
                    <Pie
                      data={pieData}
                      cx="50%"
                      cy="50%"
                      outerRadius={100}
                      dataKey="value"
                      nameKey="name"
                      label={({ name, value }) => `${name}: ${value}`}
                    >
                      {pieData.map((entry) => (
                        <Cell key={entry.name} fill={entry.color} />
                      ))}
                    </Pie>
                    <Tooltip />
                    <Legend />
                  </PieChart>
                </ResponsiveContainer>
              ) : (
                <Typography color="text.secondary" sx={{ py: 4, textAlign: 'center' }}>
                  No data available
                </Typography>
              )}
            </CardContent>
          </Card>
        </Grid>

        {/* Recent Activity */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>
                Recent Activity
              </Typography>
              {recentItems.length > 0 ? (
                <List dense>
                  {recentItems.map((item) => (
                    <ListItem key={item.id} divider>
                      <ListItemIcon sx={{ minWidth: 36 }}>
                        {'catalogType' in item ? (
                          <CatalogIcon fontSize="small" />
                        ) : 'isBundle' in item && 'isSellable' in item ? (
                          <OfferingIcon fontSize="small" />
                        ) : 'brand' in item ? (
                          <SpecIcon fontSize="small" />
                        ) : (
                          <PriceIcon fontSize="small" />
                        )}
                      </ListItemIcon>
                      <ListItemText
                        primary={item.name}
                        secondary={
                          item.lastUpdate
                            ? new Date(item.lastUpdate).toLocaleDateString()
                            : undefined
                        }
                      />
                      {item.lifecycleStatus && (
                        <Chip
                          label={item.lifecycleStatus}
                          size="small"
                          sx={{
                            backgroundColor:
                              LIFECYCLE_COLORS[item.lifecycleStatus] + '20',
                            color: LIFECYCLE_COLORS[item.lifecycleStatus],
                            fontWeight: 600,
                            fontSize: 11,
                          }}
                        />
                      )}
                    </ListItem>
                  ))}
                </List>
              ) : (
                <Typography color="text.secondary" sx={{ py: 4, textAlign: 'center' }}>
                  No recent activity
                </Typography>
              )}
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
};

export default DashboardPage;
