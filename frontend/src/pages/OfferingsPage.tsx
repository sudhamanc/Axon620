import React, { useEffect, useState, useMemo } from 'react';
import {
  Box,
  Typography,
  Button,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Chip,
  MenuItem,
  FormControlLabel,
  Checkbox,
  FormControl,
  InputLabel,
  Select,
  OutlinedInput,
} from '@mui/material';
import { Add, ViewInAr } from '@mui/icons-material';
import { useForm, Controller } from 'react-hook-form';
import EntityTable, { Column } from '../components/EntityTable';
import { useAppDispatch, useAppSelector } from '../store/store';
import { fetchOfferings, fetchCategories } from '../store/catalogSlice';
import { offeringService } from '../services/catalogService';
import type { ProductOffering, LifecycleStatus } from '../types/tmf620';
import { LIFECYCLE_COLORS, LifecycleStatus as LifecycleStatusEnum } from '../types/tmf620';

interface OfferingFormData {
  name: string;
  description: string;
  isBundle: boolean;
  isSellable: boolean;
  categoryIds: string[];
}

const OfferingsPage: React.FC = () => {
  const dispatch = useAppDispatch();
  const { offerings, categories, loading } = useAppSelector((s) => s.catalog);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [statusFilter, setStatusFilter] = useState<string>('all');

  const { control, handleSubmit, reset } = useForm<OfferingFormData>({
    defaultValues: {
      name: '',
      description: '',
      isBundle: false,
      isSellable: true,
      categoryIds: [],
    },
  });

  useEffect(() => {
    dispatch(fetchOfferings());
    dispatch(fetchCategories());
  }, [dispatch]);

  const handleCreate = async (data: OfferingFormData) => {
    await offeringService.create({
      name: data.name,
      description: data.description,
      isBundle: data.isBundle,
      isSellable: data.isSellable,
      category: data.categoryIds.map((id) => ({
        id,
        name: categories.find((c) => c.id === id)?.name,
      })),
    } as Omit<ProductOffering, 'id'>);
    setDialogOpen(false);
    reset();
    dispatch(fetchOfferings());
  };

  const filteredOfferings = useMemo(() => {
    if (statusFilter === 'all') return offerings;
    return offerings.filter((o) => o.lifecycleStatus === statusFilter);
  }, [offerings, statusFilter]);

  const columns: Column<ProductOffering>[] = [
    {
      id: 'name',
      label: 'Name',
      accessor: (row) => row.name,
      sortAccessor: (row) => row.name,
    },
    {
      id: 'bundle',
      label: 'Bundle',
      align: 'center',
      accessor: (row) =>
        row.isBundle ? (
          <Chip icon={<ViewInAr />} label="Bundle" size="small" color="info" variant="outlined" />
        ) : (
          '-'
        ),
    },
    {
      id: 'sellable',
      label: 'Sellable',
      align: 'center',
      accessor: (row) => (row.isSellable ? 'Yes' : 'No'),
    },
    {
      id: 'categories',
      label: 'Categories',
      accessor: (row) =>
        row.category && row.category.length > 0 ? (
          <Box sx={{ display: 'flex', gap: 0.5, flexWrap: 'wrap' }}>
            {row.category.map((cat) => (
              <Chip key={cat.id} label={cat.name || cat.id} size="small" variant="outlined" />
            ))}
          </Box>
        ) : (
          '-'
        ),
    },
    {
      id: 'lifecycleStatus',
      label: 'Status',
      accessor: (row) =>
        row.lifecycleStatus ? (
          <Chip
            label={row.lifecycleStatus}
            size="small"
            sx={{
              backgroundColor: LIFECYCLE_COLORS[row.lifecycleStatus as LifecycleStatus] + '20',
              color: LIFECYCLE_COLORS[row.lifecycleStatus as LifecycleStatus],
              fontWeight: 600,
              fontSize: 11,
            }}
          />
        ) : (
          '-'
        ),
      sortAccessor: (row) => row.lifecycleStatus || '',
    },
    {
      id: 'lastUpdate',
      label: 'Last Updated',
      accessor: (row) =>
        row.lastUpdate ? new Date(row.lastUpdate).toLocaleDateString() : '-',
      sortAccessor: (row) => row.lastUpdate || '',
    },
  ];

  return (
    <Box>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 3, gap: 2 }}>
        <Typography variant="h5" fontWeight={700} sx={{ flex: 1 }}>
          Product Offerings
        </Typography>
        <TextField
          select
          size="small"
          label="Status Filter"
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          sx={{ minWidth: 160 }}
          data-testid="status-filter"
        >
          <MenuItem value="all">All Statuses</MenuItem>
          {Object.values(LifecycleStatusEnum).map((s) => (
            <MenuItem key={s} value={s}>
              {s}
            </MenuItem>
          ))}
        </TextField>
        <Button variant="contained" startIcon={<Add />} onClick={() => setDialogOpen(true)}>
          Create Offering
        </Button>
      </Box>

      <EntityTable
        title="Product Offerings"
        columns={columns}
        data={filteredOfferings}
        loading={loading['offerings']}
        getRowId={(row) => row.id}
        onRefresh={() => dispatch(fetchOfferings())}
      />

      {/* Create Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <form onSubmit={handleSubmit(handleCreate)}>
          <DialogTitle>Create Product Offering</DialogTitle>
          <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: 2 }}>
            <Controller
              name="name"
              control={control}
              rules={{ required: 'Name is required' }}
              render={({ field, fieldState }) => (
                <TextField
                  {...field}
                  label="Name"
                  fullWidth
                  error={!!fieldState.error}
                  helperText={fieldState.error?.message}
                  margin="dense"
                />
              )}
            />
            <Controller
              name="description"
              control={control}
              render={({ field }) => (
                <TextField
                  {...field}
                  label="Description"
                  fullWidth
                  multiline
                  rows={3}
                  margin="dense"
                />
              )}
            />
            <Controller
              name="isBundle"
              control={control}
              render={({ field }) => (
                <FormControlLabel
                  control={<Checkbox checked={field.value} onChange={field.onChange} />}
                  label="Is Bundle"
                />
              )}
            />
            <Controller
              name="isSellable"
              control={control}
              render={({ field }) => (
                <FormControlLabel
                  control={<Checkbox checked={field.value} onChange={field.onChange} />}
                  label="Is Sellable"
                />
              )}
            />
            <Controller
              name="categoryIds"
              control={control}
              render={({ field }) => (
                <FormControl fullWidth margin="dense">
                  <InputLabel>Categories</InputLabel>
                  <Select
                    {...field}
                    multiple
                    input={<OutlinedInput label="Categories" />}
                    renderValue={(selected) => (
                      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                        {(selected as string[]).map((id) => (
                          <Chip
                            key={id}
                            label={categories.find((c) => c.id === id)?.name || id}
                            size="small"
                          />
                        ))}
                      </Box>
                    )}
                  >
                    {categories.map((cat) => (
                      <MenuItem key={cat.id} value={cat.id}>
                        {cat.name}
                      </MenuItem>
                    ))}
                  </Select>
                </FormControl>
              )}
            />
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
            <Button type="submit" variant="contained">
              Create
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
};

export default OfferingsPage;
