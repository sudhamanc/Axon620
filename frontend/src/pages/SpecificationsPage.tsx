import React, { useEffect, useState } from 'react';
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
} from '@mui/material';
import { Add } from '@mui/icons-material';
import { useForm, Controller } from 'react-hook-form';
import EntityTable, { Column } from '../components/EntityTable';
import { useAppDispatch, useAppSelector } from '../store/store';
import { fetchSpecifications } from '../store/catalogSlice';
import { specificationService } from '../services/catalogService';
import type { ProductSpecification, LifecycleStatus } from '../types/tmf620';
import { LIFECYCLE_COLORS } from '../types/tmf620';

interface SpecFormData {
  name: string;
  description: string;
  brand: string;
  productNumber: string;
}

const SpecificationsPage: React.FC = () => {
  const dispatch = useAppDispatch();
  const { specifications, loading } = useAppSelector((s) => s.catalog);
  const [dialogOpen, setDialogOpen] = useState(false);

  const {
    control,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<SpecFormData>({
    defaultValues: { name: '', description: '', brand: '', productNumber: '' },
  });

  useEffect(() => {
    dispatch(fetchSpecifications());
  }, [dispatch]);

  const handleCreate = async (data: SpecFormData) => {
    await specificationService.create({
      name: data.name,
      description: data.description,
      brand: data.brand || undefined,
      productNumber: data.productNumber || undefined,
    } as Omit<ProductSpecification, 'id'>);
    setDialogOpen(false);
    reset();
    dispatch(fetchSpecifications());
  };

  const columns: Column<ProductSpecification>[] = [
    {
      id: 'name',
      label: 'Name',
      accessor: (row) => row.name,
      sortAccessor: (row) => row.name,
    },
    {
      id: 'brand',
      label: 'Brand',
      accessor: (row) => row.brand || '-',
      sortAccessor: (row) => row.brand || '',
    },
    {
      id: 'productNumber',
      label: 'Product Number',
      accessor: (row) => row.productNumber || '-',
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
      id: 'version',
      label: 'Version',
      accessor: (row) => row.version || '-',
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
          Product Specifications
        </Typography>
        <Button variant="contained" startIcon={<Add />} onClick={() => setDialogOpen(true)}>
          Create Specification
        </Button>
      </Box>

      <EntityTable
        title="Product Specifications"
        columns={columns}
        data={specifications}
        loading={loading['specifications']}
        getRowId={(row) => row.id}
        onRefresh={() => dispatch(fetchSpecifications())}
      />

      {/* Create Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <form onSubmit={handleSubmit(handleCreate)}>
          <DialogTitle>Create Product Specification</DialogTitle>
          <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: 2 }}>
            <Controller
              name="name"
              control={control}
              rules={{ required: 'Name is required' }}
              render={({ field }) => (
                <TextField
                  {...field}
                  label="Name"
                  fullWidth
                  error={!!errors.name}
                  helperText={errors.name?.message}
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
              name="brand"
              control={control}
              render={({ field }) => (
                <TextField {...field} label="Brand" fullWidth margin="dense" />
              )}
            />
            <Controller
              name="productNumber"
              control={control}
              render={({ field }) => (
                <TextField {...field} label="Product Number" fullWidth margin="dense" />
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

export default SpecificationsPage;
