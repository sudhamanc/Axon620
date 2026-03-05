import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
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
  IconButton,
  Tooltip,
} from '@mui/material';
import { Add, Delete } from '@mui/icons-material';
import { useForm, Controller } from 'react-hook-form';
import EntityTable, { Column } from '../components/EntityTable';
import { useAppDispatch, useAppSelector } from '../store/store';
import { fetchCatalogs } from '../store/catalogSlice';
import { catalogService } from '../services/catalogService';
import type { ProductCatalog, LifecycleStatus } from '../types/tmf620';
import { LIFECYCLE_COLORS } from '../types/tmf620';

interface CatalogFormData {
  name: string;
  description: string;
  catalogType: string;
}

const CatalogsPage: React.FC = () => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const { catalogs, loading } = useAppSelector((s) => s.catalog);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [deleteConfirmId, setDeleteConfirmId] = useState<string | null>(null);

  const {
    control,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<CatalogFormData>({
    defaultValues: { name: '', description: '', catalogType: '' },
  });

  useEffect(() => {
    dispatch(fetchCatalogs());
  }, [dispatch]);

  const handleCreate = async (data: CatalogFormData) => {
    await catalogService.create({
      name: data.name,
      description: data.description,
      catalogType: data.catalogType,
    } as Omit<ProductCatalog, 'id'>);
    setDialogOpen(false);
    reset();
    dispatch(fetchCatalogs());
  };

  const handleDelete = async (id: string) => {
    await catalogService.delete(id);
    setDeleteConfirmId(null);
    dispatch(fetchCatalogs());
  };

  const columns: Column<ProductCatalog>[] = [
    {
      id: 'name',
      label: 'Name',
      accessor: (row) => row.name,
      sortAccessor: (row) => row.name,
    },
    {
      id: 'catalogType',
      label: 'Type',
      accessor: (row) => row.catalogType || '-',
      sortAccessor: (row) => row.catalogType || '',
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
    {
      id: 'actions',
      label: 'Actions',
      align: 'right',
      accessor: (row) => (
        <Tooltip title="Delete">
          <IconButton
            size="small"
            color="error"
            onClick={(e) => {
              e.stopPropagation();
              setDeleteConfirmId(row.id);
            }}
          >
            <Delete fontSize="small" />
          </IconButton>
        </Tooltip>
      ),
    },
  ];

  return (
    <Box>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 3, gap: 2 }}>
        <Typography variant="h5" fontWeight={700} sx={{ flex: 1 }}>
          Product Catalogs
        </Typography>
        <Button
          variant="contained"
          startIcon={<Add />}
          onClick={() => setDialogOpen(true)}
          data-testid="create-catalog-btn"
        >
          Create Catalog
        </Button>
      </Box>

      <EntityTable
        title="Catalogs"
        columns={columns}
        data={catalogs}
        loading={loading['catalogs']}
        getRowId={(row) => row.id}
        onRowClick={(row) => navigate(`/catalogs/${row.id}`)}
        onRefresh={() => dispatch(fetchCatalogs())}
      />

      {/* Create Dialog */}
      <Dialog
        open={dialogOpen}
        onClose={() => setDialogOpen(false)}
        maxWidth="sm"
        fullWidth
        data-testid="create-catalog-dialog"
      >
        <form onSubmit={handleSubmit(handleCreate)}>
          <DialogTitle>Create Product Catalog</DialogTitle>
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
              name="catalogType"
              control={control}
              render={({ field }) => (
                <TextField {...field} label="Catalog Type" fullWidth margin="dense" />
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

      {/* Delete Confirmation */}
      <Dialog open={!!deleteConfirmId} onClose={() => setDeleteConfirmId(null)}>
        <DialogTitle>Confirm Delete</DialogTitle>
        <DialogContent>
          <Typography>
            Are you sure you want to delete this catalog? This action cannot be undone.
          </Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteConfirmId(null)}>Cancel</Button>
          <Button
            color="error"
            variant="contained"
            onClick={() => deleteConfirmId && handleDelete(deleteConfirmId)}
          >
            Delete
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default CatalogsPage;
